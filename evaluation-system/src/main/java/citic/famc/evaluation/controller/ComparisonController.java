package citic.famc.evaluation.controller;

import citic.famc.evaluation.common.ResponseResult;
import citic.famc.evaluation.exception.BusinessException;
import citic.famc.evaluation.exception.ErrorCode;
import citic.famc.evaluation.service.CalculationService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/compare")
@RequiredArgsConstructor
public class ComparisonController {

    private final CalculationService calculationService;

    @PostMapping("/systems")
    public ResponseResult<CalculationService.ComparisonResult> compareSystems(
            @RequestBody CompareRequest request) {
        try {
            CalculationService.ComparisonResult result = calculationService.compareSystems(
                    request.getSystemIds(), request.getPeriod());
            return ResponseResult.success(result);
        } catch (BusinessException e) {
            log.error("对比分析失败: {}", e.getMessage());
            return ResponseResult.error(e.getErrorCode().getCode(), e.getMessage());
        } catch (Exception e) {
            log.error("对比分析异常", e);
            return ResponseResult.error(ErrorCode.INTERNAL_ERROR.getCode(), "对比分析失败");
        }
    }

    @GetMapping("/history")
    public ResponseResult<CalculationService.DashboardData> getHistoricalComparison(
            @RequestParam Long systemId,
            @RequestParam String startPeriod,
            @RequestParam String endPeriod) {
        try {
            // 获取历史对比数据逻辑
            CalculationService.DashboardData data = calculationService.getDashboardData(systemId, endPeriod);
            return ResponseResult.success(data);
        } catch (Exception e) {
            log.error("获取历史对比数据异常", e);
            return ResponseResult.error(ErrorCode.INTERNAL_ERROR.getCode(), "获取历史对比数据失败");
        }
    }

    @GetMapping("/dimensions")
    public ResponseResult<?> getDimensionComparison(
            @RequestParam Long systemId,
            @RequestParam String period) {
        try {
            CalculationService.DashboardData data = calculationService.getDashboardData(systemId, period);
            return ResponseResult.success(data.getDimensionScores());
        } catch (Exception e) {
            log.error("获取维度对比数据异常", e);
            return ResponseResult.error(ErrorCode.INTERNAL_ERROR.getCode(), "获取维度对比数据失败");
        }
    }

    @Data
    public static class CompareRequest {
        private List<Long> systemIds;
        private String period;
    }
}