package citic.famc.evaluation.service;

import citic.famc.evaluation.dto.CalculationResultDTO;
import citic.famc.evaluation.dto.IndicatorDTO;
import citic.famc.evaluation.entity.Indicator;
import citic.famc.evaluation.exception.BusinessException;
import citic.famc.evaluation.exception.ErrorCode;
import citic.famc.evaluation.repository.CalculationResultRepository;
import citic.famc.evaluation.repository.DimensionConfigRepository;
import citic.famc.evaluation.repository.IndicatorRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityNotFoundException;
import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@Slf4j
@Service
@RequiredArgsConstructor
public class IndicatorService {

    private final IndicatorRepository indicatorRepository;
    private final DimensionConfigRepository dimensionConfigRepository;
    private final CalculationService calculationService;
    private final CalculationResultRepository calculationResultRepository;

    /**
     * 获取指标列表（分页）
     */
    public Page<Indicator> getIndicatorList(String dimension, String status, Pageable pageable) {
        if (dimension != null) {
            return indicatorRepository.findByDimension(dimension, pageable);
        }
        if (status != null) {
            return indicatorRepository.findByStatus(Indicator.Status.valueOf(status), pageable);
        }
        return indicatorRepository.findAll(pageable);
    }

    /**
     * 获取所有指标（带缓存）
     */
    @Cacheable(value = "indicators", key = "#status != null ? #status : 'all'")
    public List<Indicator> getAllIndicators(String status) {
        log.info("[从数据库加载指标配置] status={}", status);
        if (status != null) {
            return indicatorRepository.findByStatus(Indicator.Status.valueOf(status));
        }
        return indicatorRepository.findAll();
    }

    /**
     * 获取指标详情
     */
    public Indicator getIndicator(Long id) {
        return indicatorRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("指标不存在: " + id));
    }

    /**
     * 创建指标
     */
    @Transactional
    @CacheEvict(value = "indicators", allEntries = true)
    public Indicator createIndicator(IndicatorDTO dto) {
        log.info("[创建指标] code={}, name={}", dto.getCode(), dto.getName());

        // 验证编码唯一性
        if (indicatorRepository.findByCode(dto.getCode()).isPresent()) {
            throw new BusinessException(ErrorCode.DUPLICATE_CODE, "指标编码已存在: " + dto.getCode());
        }

        // 验证维度存在
        if (!dimensionConfigRepository.findByDimensionCode(dto.getDimension()).isPresent()) {
            throw new BusinessException(ErrorCode.DATA_NOT_FOUND, "维度不存在: " + dto.getDimension());
        }

        // 验证权重范围
        validateWeight(dto.getWeight());

        Indicator indicator = new Indicator();
        indicator.setCode(dto.getCode());
        indicator.setName(dto.getName());
        indicator.setDimension(dto.getDimension());
        indicator.setWeight(dto.getWeight());
        indicator.setUnit(dto.getUnit());
        indicator.setMinValue(dto.getMinValue());
        indicator.setMaxValue(dto.getMaxValue());
        indicator.setDescription(dto.getDescription());
        indicator.setCalculationFormula(dto.getCalculationFormula());
        indicator.setDataSource(dto.getDataSource());
        indicator.setResponsibleDept(dto.getResponsibleDept());
        indicator.setStatus(Indicator.Status.ACTIVE);

        return indicatorRepository.save(indicator);
    }

    /**
     * 更新指标
     */
    @Transactional
    @CacheEvict(value = "indicators", allEntries = true)
    public Indicator updateIndicator(Long id, IndicatorDTO dto) {
        log.info("[更新指标] id={}", id);

        Indicator indicator = getIndicator(id);

        // 如果修改了编码，验证新编码唯一性
        if (!indicator.getCode().equals(dto.getCode()) &&
                indicatorRepository.findByCode(dto.getCode()).isPresent()) {
            throw new BusinessException(ErrorCode.DUPLICATE_CODE, "指标编码已存在: " + dto.getCode());
        }

        // 验证权重
        validateWeight(dto.getWeight());

        indicator.setCode(dto.getCode());
        indicator.setName(dto.getName());
        indicator.setDimension(dto.getDimension());
        indicator.setWeight(dto.getWeight());
        indicator.setUnit(dto.getUnit());
        indicator.setMinValue(dto.getMinValue());
        indicator.setMaxValue(dto.getMaxValue());
        indicator.setDescription(dto.getDescription());
        indicator.setCalculationFormula(dto.getCalculationFormula());
        indicator.setDataSource(dto.getDataSource());
        indicator.setResponsibleDept(dto.getResponsibleDept());

        return indicatorRepository.save(indicator);
    }

    /**
     * 批量更新权重
     * 权重变更后触发历史数据重算
     */
    @Transactional
    @CacheEvict(value = "indicators", allEntries = true)
    public void updateWeights(List<IndicatorDTO.WeightUpdateDTO> weightUpdates) {
        log.info("[批量更新权重] 更新数量={}", weightUpdates.size());

        // 验证权重总和为1
        BigDecimal totalWeight = weightUpdates.stream()
                .map(IndicatorDTO.WeightUpdateDTO::getWeight)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (totalWeight.compareTo(BigDecimal.ONE) != 0) {
            throw new BusinessException(ErrorCode.WEIGHT_SUM_ERROR,
                    "权重总和必须为1，当前: " + totalWeight);
        }

        // 批量更新权重
        for (IndicatorDTO.WeightUpdateDTO update : weightUpdates) {
            Indicator indicator = getIndicator(update.getId());
            indicator.setWeight(update.getWeight());
            indicatorRepository.save(indicator);
        }

        log.info("[权重更新完成] 共更新{}个指标", weightUpdates.size());

        // 触发历史数据重算（异步）
        log.info("[触发历史数据重算] 权重变更后重新计算所有系统得分");
        CompletableFuture.runAsync(() -> {
            try {
                recalculateAllSystemScores();
            } catch (Exception e) {
                log.error("[历史数据重算失败]", e);
            }
        });
    }

    /**
     * 重新计算所有系统的所有历史得分
     * 在权重变更后调用，确保数据一致性
     */
    @Transactional
    public void recalculateAllSystemScores() {
        log.info("[开始重算所有系统历史得分]");

        // 获取所有有计算结果的系统ID和周期
        List<Object[]> systemPeriods = calculationResultRepository.findAllSystemIdsAndPeriods();
        log.info("[需要重算的记录数] {}条", systemPeriods.size());

        int successCount = 0;
        int failureCount = 0;

        for (Object[] sp : systemPeriods) {
            try {
                Long systemId = (Long) sp[0];
                String period = (String) sp[1];

                // 重新计算
                CompletableFuture<CalculationResultDTO> future = calculationService.calculateSystemScore(systemId, period);
                CalculationResultDTO result = future.get();

                if (result != null) {
                    successCount++;
                    log.debug("[重算成功] systemId={}, period={}", systemId, period);
                } else {
                    failureCount++;
                    log.warn("[重算失败] systemId={}, period={}", systemId, period);
                }
            } catch (Exception e) {
                failureCount++;
                log.error("[重算异常]", e);
            }
        }

        log.info("[重算完成] 成功:{}, 失败:{}", successCount, failureCount);
    }

    /**
     * 删除指标
     */
    @Transactional
    @CacheEvict(value = "indicators", allEntries = true)
    public void deleteIndicator(Long id) {
        log.info("[删除指标] id={}", id);

        Indicator indicator = getIndicator(id);

        // 检查是否有关联数据
        long dataCount = indicatorRepository.countIndicatorDataById(id);
        if (dataCount > 0) {
            throw new BusinessException(ErrorCode.DATA_NOT_FOUND,
                    "该指标存在关联数据，无法删除");
        }

        indicatorRepository.delete(indicator);
    }

    /**
     * 验证权重范围
     */
    private void validateWeight(BigDecimal weight) {
        if (weight == null || weight.compareTo(BigDecimal.ZERO) < 0 ||
                weight.compareTo(BigDecimal.ONE) > 0) {
            throw new BusinessException(ErrorCode.INVALID_WEIGHT,
                    "权重必须在0-1之间: " + weight);
        }
    }
}
