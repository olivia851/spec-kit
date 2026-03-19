package citic.famc.evaluation.service;

import citic.famc.evaluation.dto.IndicatorDTO;
import citic.famc.evaluation.entity.DimensionConfig;
import citic.famc.evaluation.entity.Indicator;
import citic.famc.evaluation.exception.BusinessException;
import citic.famc.evaluation.repository.DimensionConfigRepository;
import citic.famc.evaluation.repository.IndicatorRepository;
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

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IndicatorServiceTest {

    @Mock
    private IndicatorRepository indicatorRepository;

    @Mock
    private DimensionConfigRepository dimensionConfigRepository;

    @InjectMocks
    private IndicatorService indicatorService;

    private IndicatorDTO validDTO;
    private Indicator mockIndicator;
    private DimensionConfig mockDimensionConfig;

    @BeforeEach
    void setUp() {
        validDTO = new IndicatorDTO();
        validDTO.setCode("TEST-001");
        validDTO.setName("测试指标");
        validDTO.setDimension("SAFETY");
        validDTO.setWeight(new BigDecimal("0.5"));
        validDTO.setUnit("%");
        validDTO.setMinValue(new BigDecimal("0"));
        validDTO.setMaxValue(new BigDecimal("100"));
        validDTO.setDescription("测试描述");
        validDTO.setCalculationFormula("actual_value");

        mockIndicator = new Indicator();
        mockIndicator.setId(1L);
        mockIndicator.setCode("TEST-001");
        mockIndicator.setName("测试指标");

        mockDimensionConfig = new DimensionConfig();
        mockDimensionConfig.setId(1L);
        mockDimensionConfig.setDimensionCode("SAFETY");
        mockDimensionConfig.setDimensionName("安全性");
    }

    @Test
    void testCreateIndicator_WithValidData_ShouldSucceed() {
        // Arrange
        when(indicatorRepository.findByCode(anyString())).thenReturn(Optional.empty());
        when(dimensionConfigRepository.findByDimensionCode(anyString()))
                .thenReturn(Optional.of(mockDimensionConfig));
        when(indicatorRepository.save(any(Indicator.class))).thenReturn(mockIndicator);

        // Act
        Indicator result = indicatorService.createIndicator(validDTO);

        // Assert
        assertNotNull(result);
        verify(indicatorRepository, times(1)).save(any(Indicator.class));
    }

    @Test
    void testCreateIndicator_WithDuplicateCode_ShouldThrowException() {
        // Arrange
        when(indicatorRepository.findByCode(anyString())).thenReturn(Optional.of(mockIndicator));

        // Act & Assert
        BusinessException exception = assertThrows(BusinessException.class,
                () -> indicatorService.createIndicator(validDTO));
        assertTrue(exception.getMessage().contains("指标编码已存在"));
    }

    @Test
    void testCreateIndicator_WithInvalidDimension_ShouldThrowException() {
        // Arrange
        when(indicatorRepository.findByCode(anyString())).thenReturn(Optional.empty());
        when(dimensionConfigRepository.findByDimensionCode(anyString())).thenReturn(Optional.empty());

        // Act & Assert
        BusinessException exception = assertThrows(BusinessException.class,
                () -> indicatorService.createIndicator(validDTO));
        assertTrue(exception.getMessage().contains("维度不存在"));
    }

    @Test
    void testCreateIndicator_WithInvalidWeight_ShouldThrowException() {
        // Arrange
        validDTO.setWeight(new BigDecimal("1.5")); // 权重超过1

        // Act & Assert
        BusinessException exception = assertThrows(BusinessException.class,
                () -> indicatorService.createIndicator(validDTO));
        assertTrue(exception.getMessage().contains("权重必须在0-1之间"));
    }

    @Test
    void testUpdateWeights_WithValidSum_ShouldSucceed() {
        // Arrange
        IndicatorDTO.WeightUpdateDTO update1 = new IndicatorDTO.WeightUpdateDTO();
        update1.setId(1L);
        update1.setWeight(new BigDecimal("0.3"));

        IndicatorDTO.WeightUpdateDTO update2 = new IndicatorDTO.WeightUpdateDTO();
        update2.setId(2L);
        update2.setWeight(new BigDecimal("0.7"));

        List<IndicatorDTO.WeightUpdateDTO> updates = Arrays.asList(update1, update2);

        Indicator indicator1 = new Indicator();
        indicator1.setId(1L);
        when(indicatorRepository.findById(1L)).thenReturn(Optional.of(indicator1));

        Indicator indicator2 = new Indicator();
        indicator2.setId(2L);
        when(indicatorRepository.findById(2L)).thenReturn(Optional.of(indicator2));

        // Act
        indicatorService.updateWeights(updates);

        // Assert
        verify(indicatorRepository, times(2)).save(any(Indicator.class));
    }

    @Test
    void testUpdateWeights_WithInvalidSum_ShouldThrowException() {
        // Arrange
        IndicatorDTO.WeightUpdateDTO update1 = new IndicatorDTO.WeightUpdateDTO();
        update1.setId(1L);
        update1.setWeight(new BigDecimal("0.3"));

        IndicatorDTO.WeightUpdateDTO update2 = new IndicatorDTO.WeightUpdateDTO();
        update2.setId(2L);
        update2.setWeight(new BigDecimal("0.6")); // 总和为0.9，不是1

        List<IndicatorDTO.WeightUpdateDTO> updates = Arrays.asList(update1, update2);

        // Act & Assert
        BusinessException exception = assertThrows(BusinessException.class,
                () -> indicatorService.updateWeights(updates));
        assertTrue(exception.getMessage().contains("权重总和必须为1"));
    }

    @Test
    void testDeleteIndicator_WithAssociatedData_ShouldThrowException() {
        // Arrange
        Long indicatorId = 1L;
        when(indicatorRepository.findById(indicatorId)).thenReturn(Optional.of(mockIndicator));
        when(indicatorRepository.countIndicatorDataById(indicatorId)).thenReturn(5L);

        // Act & Assert
        BusinessException exception = assertThrows(BusinessException.class,
                () -> indicatorService.deleteIndicator(indicatorId));
        assertTrue(exception.getMessage().contains("该指标存在关联数据，无法删除"));
    }

    @Test
    void testGetIndicatorList_WithDimensionFilter_ShouldReturnFilteredResults() {
        // Arrange
        String dimension = "SAFETY";
        Pageable pageable = PageRequest.of(0, 10);
        Page<Indicator> mockPage = new PageImpl<>(Arrays.asList(mockIndicator));

        when(indicatorRepository.findByDimension(eq(dimension), any(Pageable.class)))
                .thenReturn(mockPage);

        // Act
        Page<Indicator> result = indicatorService.getIndicatorList(dimension, null, pageable);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        verify(indicatorRepository, times(1)).findByDimension(dimension, pageable);
    }
}
