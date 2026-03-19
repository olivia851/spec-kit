package citic.famc.evaluation.service;

import citic.famc.evaluation.dto.DataEntryDTO;
import citic.famc.evaluation.entity.Indicator;
import citic.famc.evaluation.entity.IndicatorData;
import citic.famc.evaluation.entity.System;
import citic.famc.evaluation.exception.BusinessException;
import citic.famc.evaluation.exception.ErrorCode;
import citic.famc.evaluation.repository.IndicatorDataRepository;
import citic.famc.evaluation.repository.IndicatorRepository;
import citic.famc.evaluation.repository.SystemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.criteria.Predicate;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DataService {

    private final IndicatorDataRepository dataRepository;
    private final SystemRepository systemRepository;
    private final IndicatorRepository indicatorRepository;
    private final CalculationService calculationService;

    public DataEntryDTO getData(Long id) {
        IndicatorData data = dataRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "数据不存在"));
        return convertToDTO(data);
    }

    public Page<DataEntryDTO> listData(Long systemId, Long indicatorId, String period, Pageable pageable) {
        Specification<IndicatorData> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (systemId != null) {
                predicates.add(cb.equal(root.get("systemId"), systemId));
            }
            if (indicatorId != null) {
                predicates.add(cb.equal(root.get("indicatorId"), indicatorId));
            }
            if (period != null && !period.isEmpty()) {
                predicates.add(cb.equal(root.get("period"), period));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return dataRepository.findAll(spec, pageable).map(this::convertToDTO);
    }

    @Transactional
    public DataEntryDTO createData(DataEntryDTO dto) {
        validateData(dto);
        
        IndicatorData data = convertToEntity(dto);
        data.setCreatedAt(LocalDateTime.now());
        data.setUpdatedAt(LocalDateTime.now());
        data.setCreatedBy("system");
        data.setUpdatedBy("system");
        data.setTenantId(1L);
        
        IndicatorData saved = dataRepository.save(data);
        
        calculationService.calculateSystemScore(dto.getSystemId(), dto.getPeriod());
        
        return convertToDTO(saved);
    }

    @Transactional
    public DataEntryDTO updateData(Long id, DataEntryDTO dto) {
        IndicatorData existingData = dataRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "数据不存在"));
        
        validateData(dto);
        
        existingData.setSystemId(dto.getSystemId());
        existingData.setIndicatorId(dto.getIndicatorId());
        existingData.setPeriod(dto.getPeriod());
        existingData.setActualValue(dto.getActualValue());
        existingData.setRemarks(dto.getRemarks());
        existingData.setDataSource(dto.getDataSource());
        existingData.setAuditStatus(dto.getAuditStatus());
        existingData.setUpdatedAt(LocalDateTime.now());
        existingData.setUpdatedBy("system");
        
        IndicatorData updated = dataRepository.save(existingData);
        
        calculationService.calculateSystemScore(dto.getSystemId(), dto.getPeriod());
        
        return convertToDTO(updated);
    }

    @Transactional
    public void deleteData(Long id) {
        IndicatorData data = dataRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "数据不存在"));
        
        dataRepository.deleteById(id);
        
        calculationService.calculateSystemScore(data.getSystemId(), data.getPeriod());
    }

    @Transactional
    public List<DataEntryDTO> batchCreateData(List<DataEntryDTO> dtos) {
        if (dtos == null || dtos.isEmpty()) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "数据列表不能为空");
        }
        
        if (dtos.size() > 1000) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "批量插入数据量不能超过1000条");
        }
        
        List<IndicatorData> entities = dtos.stream()
                .map(dto -> {
                    validateData(dto);
                    IndicatorData data = convertToEntity(dto);
                    data.setCreatedAt(LocalDateTime.now());
                    data.setUpdatedAt(LocalDateTime.now());
                    data.setCreatedBy("system");
                    data.setUpdatedBy("system");
                    data.setTenantId(1L);
                    return data;
                })
                .collect(Collectors.toList());
        
        List<IndicatorData> savedEntities = dataRepository.saveAll(entities);
        
        dtos.stream()
                .map(dto -> calculationService.calculateSystemScore(dto.getSystemId(), dto.getPeriod()))
                .collect(Collectors.toList());
        
        return savedEntities.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    private void validateData(DataEntryDTO dto) {
        if (dto.getSystemId() == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "系统ID不能为空");
        }
        if (dto.getIndicatorId() == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "指标ID不能为空");
        }
        if (dto.getPeriod() == null || !dto.getPeriod().matches("^\\d{4}-\\d{2}$")) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "周期格式必须为YYYY-MM");
        }
        if (dto.getActualValue() == null || dto.getActualValue().compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "实际值不能为空且必须大于等于0");
        }
        
        System system = systemRepository.findById(dto.getSystemId())
                .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "系统不存在"));
        
        Indicator indicator = indicatorRepository.findById(dto.getIndicatorId())
                .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "指标不存在"));
        
        boolean exists = dataRepository.existsBySystemIdAndIndicatorIdAndPeriod(
                dto.getSystemId(), dto.getIndicatorId(), dto.getPeriod());
        
        if (exists) {
            throw new BusinessException(ErrorCode.DATA_ALREADY_EXISTS, 
                    "该系统在当前周期下已存在该指标数据");
        }
    }

    private DataEntryDTO convertToDTO(IndicatorData data) {
        DataEntryDTO dto = new DataEntryDTO();
        dto.setId(data.getId());
        dto.setSystemId(data.getSystemId());
        dto.setIndicatorId(data.getIndicatorId());
        dto.setPeriod(data.getPeriod());
        dto.setActualValue(data.getActualValue());
        dto.setRemarks(data.getRemarks());
        dto.setDataSource(data.getDataSource());
        dto.setAuditStatus(data.getAuditStatus());
        dto.setNormalizedScore(data.getNormalizedScore());
        dto.setWeightedScore(data.getWeightedScore());
        dto.setCreatedAt(data.getCreatedAt());
        dto.setUpdatedAt(data.getUpdatedAt());
        dto.setCreatedBy(data.getCreatedBy());
        dto.setUpdatedBy(data.getUpdatedBy());
        return dto;
    }

    private IndicatorData convertToEntity(DataEntryDTO dto) {
        IndicatorData data = new IndicatorData();
        data.setId(dto.getId());
        data.setSystemId(dto.getSystemId());
        data.setIndicatorId(dto.getIndicatorId());
        data.setPeriod(dto.getPeriod());
        data.setActualValue(dto.getActualValue());
        data.setRemarks(dto.getRemarks());
        data.setDataSource(dto.getDataSource());
        data.setAuditStatus(dto.getAuditStatus());
        data.setNormalizedScore(dto.getNormalizedScore());
        data.setWeightedScore(dto.getWeightedScore());
        return data;
    }
}