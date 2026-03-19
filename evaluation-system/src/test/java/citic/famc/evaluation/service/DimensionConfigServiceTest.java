package citic.famc.evaluation.service;

import citic.famc.evaluation.dto.DimensionConfigDTO;
import citic.famc.evaluation.entity.DimensionConfig;
import citic.famc.evaluation.repository.DimensionConfigRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import jakarta.persistence.EntityNotFoundException;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 维度配置服务单元测试
 */
@ExtendWith(MockitoExtension.class)
class DimensionConfigServiceTest {

    @Mock
    private DimensionConfigRepository dimensionConfigRepository;

    @InjectMocks
    private DimensionConfigService dimensionConfigService;

    private DimensionConfig testDimension;
    private DimensionConfigDTO testDTO;

    @BeforeEach
    void setUp() {
        testDimension = new DimensionConfig();
        testDimension.setId(1L);
        testDimension.setDimensionCode("SAFETY");
        testDimension.setDimensionName("安全");
        testDimension.setWeight(new BigDecimal("0.2"));
        testDimension.setStatus(DimensionConfig.Status.ACTIVE);
        testDimension.setTenantId(1L);

        testDTO = new DimensionConfigDTO();
        testDTO.setDimensionCode("SAFETY");
        testDTO.setDimensionName("安全");
        testDTO.setWeight(new BigDecimal("0.2"));
        testDTO.setStatus("ACTIVE");
        testDTO.setTenantId(1L);
    }

    @Test
    void getDimensionList_ShouldReturnPage() {
        // 准备数据
        Pageable pageable = PageRequest.of(0, 10);
        Page<DimensionConfig> expectedPage = new PageImpl<>(Arrays.asList(testDimension), pageable, 1);

        when(dimensionConfigRepository.findByStatus("ACTIVE", pageable)).thenReturn(expectedPage);

        // 执行测试
        Page<DimensionConfig> result = dimensionConfigService.getDimensionList("ACTIVE", pageable);

        // 验证结果
        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getDimensionCode()).isEqualTo("SAFETY");

        verify(dimensionConfigRepository, times(1)).findByStatus("ACTIVE", pageable);
    }

    @Test
    void getAllDimensions_ShouldReturnList() {
        // 准备数据
        when(dimensionConfigRepository.findByStatus("ACTIVE")).thenReturn(Arrays.asList(testDimension));

        // 执行测试
        List<DimensionConfig> result = dimensionConfigService.getAllDimensions("ACTIVE");

        // 验证结果
        assertThat(result).isNotNull();
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getDimensionCode()).isEqualTo("SAFETY");

        verify(dimensionConfigRepository, times(1)).findByStatus("ACTIVE");
    }

    @Test
    void getDimension_ShouldReturnDimension() {
        // 准备数据
        when(dimensionConfigRepository.findById(1L)).thenReturn(Optional.of(testDimension));

        // 执行测试
        DimensionConfig result = dimensionConfigService.getDimension(1L);

        // 验证结果
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getDimensionCode()).isEqualTo("SAFETY");

        verify(dimensionConfigRepository, times(1)).findById(1L);
    }

    @Test
    void getDimension_ShouldThrowException_WhenNotFound() {
        // 准备数据
        when(dimensionConfigRepository.findById(999L)).thenReturn(Optional.empty());

        // 执行测试并验证异常
        assertThatThrownBy(() -> dimensionConfigService.getDimension(999L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("维度不存在");

        verify(dimensionConfigRepository, times(1)).findById(999L);
    }

    @Test
    void createDimension_ShouldCreateAndReturnDimension() {
        // 准备数据
        when(dimensionConfigRepository.findByDimensionCode("SAFETY")).thenReturn(Optional.empty());
        when(dimensionConfigRepository.save(any(DimensionConfig.class))).thenReturn(testDimension);

        // 执行测试
        DimensionConfig result = dimensionConfigService.createDimension(testDTO);

        // 验证结果
        assertThat(result).isNotNull();
        assertThat(result.getDimensionCode()).isEqualTo("SAFETY");
        assertThat(result.getDimensionName()).isEqualTo("安全");

        verify(dimensionConfigRepository, times(1)).findByDimensionCode("SAFETY");
        verify(dimensionConfigRepository, times(1)).save(any(DimensionConfig.class));
    }

    @Test
    void createDimension_ShouldThrowException_WhenCodeExists() {
        // 准备数据
        when(dimensionConfigRepository.findByDimensionCode("SAFETY")).thenReturn(Optional.of(testDimension));

        // 执行测试并验证异常
        assertThatThrownBy(() -> dimensionConfigService.createDimension(testDTO))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("维度编码已存在");

        verify(dimensionConfigRepository, times(1)).findByDimensionCode("SAFETY");
        verify(dimensionConfigRepository, never()).save(any());
    }

    @Test
    void updateDimension_ShouldUpdateAndReturnDimension() {
        // 准备数据
        DimensionConfig existingDimension = new DimensionConfig();
        existingDimension.setId(1L);
        existingDimension.setDimensionCode("SAFETY");
        existingDimension.setDimensionName("旧名称");

        when(dimensionConfigRepository.findById(1L)).thenReturn(Optional.of(existingDimension));
        when(dimensionConfigRepository.save(any(DimensionConfig.class))).thenReturn(testDimension);

        testDTO.setDimensionName("新名称");

        // 执行测试
        DimensionConfig result = dimensionConfigService.updateDimension(1L, testDTO);

        // 验证结果
        assertThat(result).isNotNull();
        assertThat(result.getDimensionName()).isEqualTo("安全");

        verify(dimensionConfigRepository, times(1)).findById(1L);
        verify(dimensionConfigRepository, times(1)).save(any(DimensionConfig.class));
    }

    @Test
    void deleteDimension_ShouldDeleteDimension() {
        // 准备数据
        when(dimensionConfigRepository.findById(1L)).thenReturn(Optional.of(testDimension));
        when(dimensionConfigRepository.countIndicatorsByDimension("SAFETY")).thenReturn(0L);

        // 执行测试
        dimensionConfigService.deleteDimension(1L);

        // 验证结果
        verify(dimensionConfigRepository, times(1)).findById(1L);
        verify(dimensionConfigRepository, times(1)).countIndicatorsByDimension("SAFETY");
        verify(dimensionConfigRepository, times(1)).delete(testDimension);
    }

    @Test
    void deleteDimension_ShouldThrowException_WhenHasIndicators() {
        // 准备数据
        when(dimensionConfigRepository.findById(1L)).thenReturn(Optional.of(testDimension));
        when(dimensionConfigRepository.countIndicatorsByDimension("SAFETY")).thenReturn(3L);

        // 执行测试并验证异常
        assertThatThrownBy(() -> dimensionConfigService.deleteDimension(1L))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("该维度下有3个指标");

        verify(dimensionConfigRepository, times(1)).findById(1L);
        verify(dimensionConfigRepository, times(1)).countIndicatorsByDimension("SAFETY");
        verify(dimensionConfigRepository, never()).delete(any());
    }

    @Test
    void updateDimensionWeights_ShouldUpdateAllWeights() {
        // 准备数据
        DimensionConfig dimension1 = new DimensionConfig();
        dimension1.setId(1L);
        dimension1.setWeight(new BigDecimal("0.1"));

        DimensionConfig dimension2 = new DimensionConfig();
        dimension2.setId(2L);
        dimension2.setWeight(new BigDecimal("0.2"));

        DimensionConfigDTO.WeightUpdate update1 = new DimensionConfigDTO.WeightUpdate();
        update1.setId(1L);
        update1.setWeight(new BigDecimal("0.15"));

        DimensionConfigDTO.WeightUpdate update2 = new DimensionConfigDTO.WeightUpdate();
        update2.setId(2L);
        update2.setWeight(new BigDecimal("0.25"));

        List<DimensionConfigDTO.WeightUpdate> weightUpdates = Arrays.asList(update1, update2);

        when(dimensionConfigRepository.findById(1L)).thenReturn(Optional.of(dimension1));
        when(dimensionConfigRepository.findById(2L)).thenReturn(Optional.of(dimension2));

        // 执行测试
        dimensionConfigService.updateDimensionWeights(weightUpdates);

        // 验证结果
        verify(dimensionConfigRepository, times(1)).findById(1L);
        verify(dimensionConfigRepository, times(1)).findById(2L);
        verify(dimensionConfigRepository, times(2)).save(any(DimensionConfig.class));
    }

    @Test
    void updateDimensionWeights_ShouldThrowException_WhenTotalWeightExceedsOne() {
        // 准备数据
        DimensionConfigDTO.WeightUpdate update1 = new DimensionConfigDTO.WeightUpdate();
        update1.setId(1L);
        update1.setWeight(new BigDecimal("0.6"));

        DimensionConfigDTO.WeightUpdate update2 = new DimensionConfigDTO.WeightUpdate();
        update2.setId(2L);
        update2.setWeight(new BigDecimal("0.5"));

        List<DimensionConfigDTO.WeightUpdate> weightUpdates = Arrays.asList(update1, update2);

        // 执行测试并验证异常
        assertThatThrownBy(() -> dimensionConfigService.updateDimensionWeights(weightUpdates))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("权重总和不能超过1.0");

        verify(dimensionConfigRepository, never()).findById(any());
        verify(dimensionConfigRepository, never()).save(any());
    }
}
