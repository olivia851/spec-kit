package citic.famc.evaluation.service;

import citic.famc.evaluation.dto.SystemDTO;
import citic.famc.evaluation.entity.System;
import citic.famc.evaluation.exception.BusinessException;
import citic.famc.evaluation.exception.ErrorCode;
import citic.famc.evaluation.repository.SystemRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityNotFoundException;

@Slf4j
@Service
@RequiredArgsConstructor
public class SystemService {

    private final SystemRepository systemRepository;

    public Page<System> getSystemList(int page, int pageSize, String name, String code, String status) {
        log.debug("查询系统列表，参数: page={}, pageSize={}, name={}, code={}, status={}",
                page, pageSize, name, code, status);

        Pageable pageable = PageRequest.of(page - 1, pageSize, Sort.by(Sort.Direction.DESC, "createdAt"));
        return systemRepository.searchSystems(name, code, status, pageable);
    }

    public System getSystemById(Long id) {
        log.debug("查询系统详情，ID: {}", id);
        return systemRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("系统不存在: " + id));
    }

    @Transactional
    public System createSystem(SystemDTO systemDTO) {
        log.info("创建新系统，名称: {}", systemDTO.getName());

        // 验证编码唯一性
        if (systemRepository.findByCode(systemDTO.getCode()) != null) {
            throw new BusinessException(ErrorCode.DUPLICATE_CODE, "系统编码已存在: " + systemDTO.getCode());
        }

        System system = new System();
        system.setCode(systemDTO.getCode());
        system.setName(systemDTO.getName());
        system.setDescription(systemDTO.getDescription());
        system.setStatus(systemDTO.getStatus());
        system.setTenantId(systemDTO.getTenantId());

        return systemRepository.save(system);
    }

    @Transactional
    public System updateSystem(Long id, SystemDTO systemDTO) {
        log.info("更新系统，ID: {}", id);

        System existingSystem = systemRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("系统不存在: " + id));

        // 如果修改了编码，验证新编码唯一性
        if (!existingSystem.getCode().equals(systemDTO.getCode()) &&
                systemRepository.findByCode(systemDTO.getCode()) != null) {
            throw new BusinessException(ErrorCode.DUPLICATE_CODE, "系统编码已存在: " + systemDTO.getCode());
        }

        existingSystem.setCode(systemDTO.getCode());
        existingSystem.setName(systemDTO.getName());
        existingSystem.setDescription(systemDTO.getDescription());
        existingSystem.setStatus(systemDTO.getStatus());
        existingSystem.setTenantId(systemDTO.getTenantId());

        return systemRepository.save(existingSystem);
    }

    @Transactional
    public void deleteSystem(Long id) {
        log.info("删除系统，ID: {}", id);

        System system = systemRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("系统不存在: " + id));

        // 检查是否有关联数据
        long dataCount = systemRepository.countIndicatorDataBySystemId(id);
        if (dataCount > 0) {
            throw new BusinessException(ErrorCode.DATA_EXISTS,
                    "该系统存在关联数据，无法删除");
        }

        systemRepository.delete(system);
    }
}