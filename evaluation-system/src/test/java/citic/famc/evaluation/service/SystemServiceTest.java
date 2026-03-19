package citic.famc.evaluation.service;

import citic.famc.evaluation.dto.SystemDTO;
import citic.famc.evaluation.entity.System;
import citic.famc.evaluation.exception.BusinessException;
import citic.famc.evaluation.exception.ErrorCode;
import citic.famc.evaluation.repository.SystemRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SystemServiceTest {

    @Mock
    private SystemRepository systemRepository;

    @InjectMocks
    private SystemService systemService;

    private System testSystem;
    private SystemDTO testSystemDTO;

    @BeforeEach
    void setUp() {
        testSystem = new System();
        testSystem.setId(1L);
        testSystem.setSystemName("测试系统");
        testSystem.setSystemCode("TEST_SYS");
        testSystem.setSystemDesc("测试系统描述");
        testSystem.setOwner("张三");
        testSystem.setOwnerEmail("zhangsan@example.com");
        testSystem.setStatus("ACTIVE");
        testSystem.setCreatedAt(LocalDateTime.now());
        testSystem.setUpdatedAt(LocalDateTime.now());
        testSystem.setTenantId(1L);

        testSystemDTO = new SystemDTO();
        testSystemDTO.setSystemName("测试系统");
        testSystemDTO.setSystemCode("TEST_SYS");
        testSystemDTO.setSystemDesc("测试系统描述");
        testSystemDTO.setOwner("张三");
        testSystemDTO.setOwnerEmail("zhangsan@example.com");
    }

    @Test
    void createSystem_ShouldSuccess() {
        when(systemRepository.existsBySystemCode(anyString())).thenReturn(false);
        when(systemRepository.save(any(System.class))).thenReturn(testSystem);

        SystemDTO result = systemService.createSystem(testSystemDTO);

        assertThat(result).isNotNull();
        assertThat(result.getSystemName()).isEqualTo("测试系统");
        assertThat(result.getSystemCode()).isEqualTo("TEST_SYS");
        
        ArgumentCaptor<System> systemCaptor = ArgumentCaptor.forClass(System.class);
        verify(systemRepository).save(systemCaptor.capture());
        
        System savedSystem = systemCaptor.getValue();
        assertThat(savedSystem.getSystemName()).isEqualTo("测试系统");
        assertThat(savedSystem.getStatus()).isEqualTo("ACTIVE");
    }

    @Test
    void createSystem_WithDuplicateCode_ShouldThrowException() {
        when(systemRepository.existsBySystemCode(anyString())).thenReturn(true);

        assertThatThrownBy(() -> systemService.createSystem(testSystemDTO))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("errorCode", ErrorCode.DATA_ALREADY_EXISTS);

        verify(systemRepository, never()).save(any(System.class));
    }

    @Test
    void getSystem_ShouldSuccess() {
        when(systemRepository.findById(1L)).thenReturn(Optional.of(testSystem));

        SystemDTO result = systemService.getSystem(1L);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getSystemName()).isEqualTo("测试系统");
    }

    @Test
    void getSystem_NotFound_ShouldThrowException() {
        when(systemRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> systemService.getSystem(1L))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("errorCode", ErrorCode.RESOURCE_NOT_FOUND);
    }

    @Test
    void updateSystem_ShouldSuccess() {
        when(systemRepository.findById(1L)).thenReturn(Optional.of(testSystem));
        when(systemRepository.existsBySystemCodeAndIdNot(anyString(), anyLong())).thenReturn(false);
        when(systemRepository.save(any(System.class))).thenReturn(testSystem);

        testSystemDTO.setSystemName("更新后的系统");
        SystemDTO result = systemService.updateSystem(1L, testSystemDTO);

        assertThat(result).isNotNull();
        assertThat(result.getSystemName()).isEqualTo("更新后的系统");
        
        verify(systemRepository).save(any(System.class));
    }

    @Test
    void updateSystem_WithDuplicateCode_ShouldThrowException() {
        when(systemRepository.findById(1L)).thenReturn(Optional.of(testSystem));
        when(systemRepository.existsBySystemCodeAndIdNot(anyString(), anyLong())).thenReturn(true);

        testSystemDTO.setSystemCode("DUPLICATE_CODE");
        
        assertThatThrownBy(() -> systemService.updateSystem(1L, testSystemDTO))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("errorCode", ErrorCode.DATA_ALREADY_EXISTS);

        verify(systemRepository, never()).save(any(System.class));
    }

    @Test
    void deleteSystem_ShouldSuccess() {
        when(systemRepository.findById(1L)).thenReturn(Optional.of(testSystem));
        doNothing().when(systemRepository).deleteById(1L);

        systemService.deleteSystem(1L);

        verify(systemRepository).deleteById(1L);
    }

    @Test
    void listSystems_ShouldSuccess() {
        System system2 = new System();
        system2.setId(2L);
        system2.setSystemName("系统2");
        system2.setSystemCode("SYS_002");
        system2.setStatus("ACTIVE");
        system2.setTenantId(1L);

        List<System> systems = Arrays.asList(testSystem, system2);
        Page<System> page = new PageImpl<>(systems, PageRequest.of(0, 10), 2);

        when(systemRepository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(page);

        Page<SystemDTO> result = systemService.listSystems(null, 1, 10);

        assertThat(result).isNotNull();
        assertThat(result.getTotalElements()).isEqualTo(2);
        assertThat(result.getContent()).hasSize(2);
        assertThat(result.getContent().get(0).getSystemName()).isEqualTo("测试系统");
    }

    @Test
    void listSystems_WithNameFilter_ShouldSuccess() {
        Page<System> page = new PageImpl<>(Arrays.asList(testSystem), PageRequest.of(0, 10), 1);

        when(systemRepository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(page);

        Page<SystemDTO> result = systemService.listSystems("测试", 1, 10);

        assertThat(result).isNotNull();
        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent().get(0).getSystemName()).isEqualTo("测试系统");
        
        verify(systemRepository).findAll(any(Specification.class), any(Pageable.class));
    }

    @Test
    void validateSystemCode_WithValidCode_ShouldPass() {
        assertThat(systemService.validateSystemCode("VALID_CODE")).isTrue();
    }

    @Test
    void validateSystemCode_WithInvalidCode_ShouldReturnFalse() {
        when(systemRepository.existsBySystemCode(anyString())).thenReturn(true);
        
        assertThat(systemService.validateSystemCode("DUPLICATE_CODE")).isFalse();
    }
}