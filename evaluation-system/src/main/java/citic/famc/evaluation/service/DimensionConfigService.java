package citic.famc.evaluation.service;

import citic.famc.evaluation.dto.DimensionConfigDTO;
import citic.famc.evaluation.entity.DimensionConfig;
import citic.famc.evaluation.repository.DimensionConfigRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 维度配置服务
 * 提供维度CRUD、权重配置、缓存管理
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DimensionConfigService {

    private final DimensionConfigRepository dimensionConfigRepository;

    /**
     * 获取维度列表（分页）
     */
    public Page<DimensionConfig> getDimensionList(String status, Pageable pageable) {
        if (status != null) {
            return dimensionConfigRepository.findByStatus(status, pageable);
        }
        return dimensionConfigRepository.findAll(pageable);
    }

    /**
     * 获取所有维度（不分页，带缓存）
     * 用于前端下拉框、雷达图等需要全部维度的场景
     */
    @Cacheable(value = "dimensions", key = "#status != null ? #status : 'all'")
    public List<DimensionConfig> getAllDimensions(String status) {
        log.info("[从数据库加载维度配置] status={}", status);
        if (status != null) {
            return dimensionConfigRepository.findByStatus(status);
        }
        return dimensionConfigRepository.findAll();
    }

    /**
     * 获取维度详情
     */
    public DimensionConfig getDimension(Long id) {
        return dimensionConfigRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("维度不存在: " + id));
    }

    /**
     * 创建维度
     */
    @Transactional
    @CacheEvict(value = "dimensions", allEntries = true)
    public DimensionConfig createDimension(DimensionConfigDTO dto) {
        log.info("[创建维度] dimensionCode={}, dimensionName={}", dto.getDimensionCode(), dto.getDimensionName());

        // 验证维度编码唯一性
        if (dimensionConfigRepository.findByDimensionCode(dto.getDimensionCode()).isPresent()) {
            throw new IllegalArgumentException("维度编码已存在: " + dto.getDimensionCode());
        }

        DimensionConfig config = new DimensionConfig();
        config.setDimensionCode(dto.getDimensionCode());
        config.setDimensionName(dto.getDimensionName());
        config.setDescription(dto.getDescription());
        config.setWeight(dto.getWeight());
        config.setSortOrder(dto.getSortOrder());
        config.setStatus(dto.getStatus());
        config.setTenantId(dto.getTenantId());

        DimensionConfig saved = dimensionConfigRepository.save(config);
        log.info("[创建维度成功] id={}, dimensionCode={}", saved.getId(), saved.getDimensionCode());
        return saved;
    }

    /**
     * 更新维度
     */
    @Transactional
    @CacheEvict(value = "dimensions", allEntries = true)
    public DimensionConfig updateDimension(Long id, DimensionConfigDTO dto) {
        log.info("[更新维度] id={}", id);

        DimensionConfig config = getDimension(id);

        // 如果修改了dimensionCode，验证新编码唯一性
        if (!config.getDimensionCode().equals(dto.getDimensionCode())) {
            if (dimensionConfigRepository.findByDimensionCode(dto.getDimensionCode()).isPresent()) {
                throw new IllegalArgumentException("维度编码已存在: " + dto.getDimensionCode());
            }
            config.setDimensionCode(dto.getDimensionCode());
        }

        config.setDimensionName(dto.getDimensionName());
        config.setDescription(dto.getDescription());
        config.setWeight(dto.getWeight());
        config.setSortOrder(dto.getSortOrder());
        config.setStatus(dto.getStatus());

        DimensionConfig updated = dimensionConfigRepository.save(config);
        log.info("[更新维度成功] id={}, dimensionCode={}", updated.getId(), updated.getDimensionCode());
        return updated;
    }

    /**
     * 删除维度
     */
    @Transactional
    @CacheEvict(value = "dimensions", allEntries = true)
    public void deleteDimension(Long id) {
        log.info("[删除维度] id={}", id);

        DimensionConfig config = getDimension(id);

        // 检查是否有指标使用该维度
        long indicatorCount = dimensionConfigRepository.countIndicatorsByDimension(config.getDimensionCode());
        if (indicatorCount > 0) {
            throw new IllegalStateException("该维度下有" + indicatorCount + "个指标，无法删除");
        }

        dimensionConfigRepository.delete(config);
        log.info("[删除维度成功] id={}", id);
    }

    /**
     * 批量更新维度权重
     */
    @Transactional
    @CacheEvict(value = "dimensions", allEntries = true)
    public void updateDimensionWeights(List<DimensionConfigDTO.WeightUpdate> weightUpdates) {
        log.info("[批量更新维度权重] 更新数量={}", weightUpdates.size());

        // 验证权重总和不超过1
        BigDecimal totalWeight = weightUpdates.stream()
                .map(DimensionConfigDTO.WeightUpdate::getWeight)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (totalWeight.compareTo(new BigDecimal("1.0")) > 0) {
            throw new IllegalArgumentException("权重总和不能超过1.0，当前总和: " + totalWeight);
        }

        // 批量更新
        weightUpdates.forEach(update -> {
            DimensionConfig config = getDimension(update.getId());
            config.setWeight(update.getWeight());
            dimensionConfigRepository.save(config);
        });

        log.info("[批量更新维度权重成功] 更新数量={}", weightUpdates.size());
    }
}
