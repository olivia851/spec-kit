package citic.famc.evaluation.controller;

import citic.famc.evaluation.common.ResponseResult;
import citic.famc.evaluation.dto.IndicatorDTO;
import citic.famc.evaluation.entity.Indicator;
import citic.famc.evaluation.service.IndicatorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/indicators")
@RequiredArgsConstructor
public class IndicatorController {

    private final IndicatorService indicatorService;

    /**
     * 获取指标列表（分页）
     */
    @GetMapping
    public ResponseResult<Page<Indicator>> list(
            @RequestParam(required = false) String dimension,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize) {

        log.info("[查询指标列表] dimension={}, status={}, page={}, pageSize={}",
                dimension, status, page, pageSize);

        Pageable pageable = PageRequest.of(page - 1, pageSize,
                Sort.by(Sort.Direction.DESC, "createdAt"));

        Page<Indicator> result = indicatorService.getIndicatorList(dimension, status, pageable);

        return ResponseResult.success(result);
    }

    /**
     * 获取指标详情
     */
    @GetMapping("/{id}")
    public ResponseResult<Indicator> get(@PathVariable Long id) {
        log.info("[查询指标详情] id={}", id);

        Indicator indicator = indicatorService.getIndicator(id);
        return ResponseResult.success(indicator);
    }

    /**
     * 创建指标
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseResult<Indicator> create(@Valid @RequestBody IndicatorDTO dto) {
        log.info("[创建指标] code={}", dto.getCode());

        Indicator indicator = indicatorService.createIndicator(dto);
        return ResponseResult.success(indicator);
    }

    /**
     * 更新指标
     */
    @PutMapping("/{id}")
    public ResponseResult<Indicator> update(@PathVariable Long id,
                                           @Valid @RequestBody IndicatorDTO dto) {
        log.info("[更新指标] id={}", id);

        Indicator indicator = indicatorService.updateIndicator(id, dto);
        return ResponseResult.success(indicator);
    }

    /**
     * 删除指标
     */
    @DeleteMapping("/{id}")
    public ResponseResult<Void> delete(@PathVariable Long id) {
        log.info("[删除指标] id={}", id);

        indicatorService.deleteIndicator(id);
        return ResponseResult.success();
    }

    /**
     * 批量更新权重
     */
    @PutMapping("/weights")
    public ResponseResult<Void> updateWeights(@Valid @RequestBody List<IndicatorDTO.WeightUpdateDTO> weightUpdates) {
        log.info("[批量更新权重] 更新数量={}", weightUpdates.size());

        indicatorService.updateWeights(weightUpdates);
        return ResponseResult.success();
    }

    /**
     * 获取所有指标（不分页）
     */
    @GetMapping("/all")
    public ResponseResult<List<Indicator>> getAll(@RequestParam(required = false) String status) {
        log.info("[获取所有指标] status={}", status);

        List<Indicator> indicators = indicatorService.getAllIndicators(status);
        return ResponseResult.success(indicators);
    }
}
