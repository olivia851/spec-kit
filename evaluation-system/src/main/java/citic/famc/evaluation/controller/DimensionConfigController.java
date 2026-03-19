package citic.famc.evaluation.controller;

import citic.famc.evaluation.common.ResponseResult;
import citic.famc.evaluation.dto.DimensionConfigDTO;
import citic.famc.evaluation.entity.DimensionConfig;
import citic.famc.evaluation.service.DimensionConfigService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

/**
 * 维度配置控制器
 * 提供维度CRUD和权重配置API
 */
@Slf4j
@RestController
@RequestMapping("/api/dimensions")
@RequiredArgsConstructor
public class DimensionConfigController {

    private final DimensionConfigService dimensionConfigService;

    /**
     * 获取维度列表（分页）
     */
    @GetMapping
    public ResponseResult<Page<DimensionConfig>> getDimensionList(
            @RequestParam(required = false) String status,
            Pageable pageable) {
        log.info("[获取维度列表] status={}, pageable={}", status, pageable);
        Page<DimensionConfig> result = dimensionConfigService.getDimensionList(status, pageable);
        return ResponseResult.success(result);
    }

    /**
     * 获取所有可用维度（不分页）
     * 用于前端下拉框、雷达图等需要全部维度的场景
     */
    @GetMapping("/all")
    public ResponseResult<List<DimensionConfig>> getAllDimensions(
            @RequestParam(required = false) String status) {
        log.info("[获取所有维度] status={}", status);
        List<DimensionConfig> result = dimensionConfigService.getAllDimensions(status);
        return ResponseResult.success(result);
    }

    /**
     * 获取维度详情
     */
    @GetMapping("/{id}")
    public ResponseResult<DimensionConfig> getDimension(@PathVariable Long id) {
        log.info("[获取维度详情] id={}", id);
        DimensionConfig result = dimensionConfigService.getDimension(id);
        return ResponseResult.success(result);
    }

    /**
     * 创建维度
     */
    @PostMapping
    public ResponseResult<DimensionConfig> createDimension(@Valid @RequestBody DimensionConfigDTO dto) {
        log.info("[创建维度] dto={}", dto);
        DimensionConfig result = dimensionConfigService.createDimension(dto);
        return ResponseResult.success(result);
    }

    /**
     * 更新维度
     */
    @PutMapping("/{id}")
    public ResponseResult<DimensionConfig> updateDimension(
            @PathVariable Long id,
            @Valid @RequestBody DimensionConfigDTO dto) {
        log.info("[更新维度] id={}, dto={}", id, dto);
        DimensionConfig result = dimensionConfigService.updateDimension(id, dto);
        return ResponseResult.success(result);
    }

    /**
     * 删除维度
     */
    @DeleteMapping("/{id}")
    public ResponseResult<Void> deleteDimension(@PathVariable Long id) {
        log.info("[删除维度] id={}", id);
        dimensionConfigService.deleteDimension(id);
        return ResponseResult.success();
    }

    /**
     * 批量更新维度权重
     */
    @PutMapping("/weights")
    public ResponseResult<Void> updateDimensionWeights(@Valid @RequestBody List<DimensionConfigDTO.WeightUpdate> weightUpdates) {
        log.info("[批量更新维度权重] weightUpdates.size={}", weightUpdates.size());
        dimensionConfigService.updateDimensionWeights(weightUpdates);
        return ResponseResult.success();
    }
}
