package citic.famc.evaluation.controller;

import citic.famc.evaluation.common.ResponseResult;
import citic.famc.evaluation.dto.TrendAnalysisResult;
import citic.famc.evaluation.exception.BusinessException;
import citic.famc.evaluation.exception.ErrorCode;
import citic.famc.evaluation.service.TrendAnalysisService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.constraints.NotNull;

@Slf4j
@RestController
@RequestMapping("/api/trend")
@RequiredArgsConstructor
public class TrendAnalysisController {

    private final TrendAnalysisService trendAnalysisService;

    @GetMapping("/analyze")
    public ResponseResult<TrendAnalysisResult> analyzeTrend(
            @RequestParam @NotNull(message = "系统ID不能为空") Long systemId,
            @RequestParam @NotNull(message = "开始周期不能为空") String startPeriod,
            @RequestParam @NotNull(message = "结束周期不能为空") String endPeriod) {
        try {
            TrendAnalysisResult result = trendAnalysisService.analyzeTrend(systemId, startPeriod, endPeriod);
            return ResponseResult.success(result);
        } catch (BusinessException e) {
            log.error("趋势分析失败: {}", e.getMessage());
            return ResponseResult.error(e.getErrorCode().getCode(), e.getMessage());
        } catch (Exception e) {
            log.error("趋势分析异常", e);
            return ResponseResult.error(ErrorCode.INTERNAL_ERROR.getCode(), "趋势分析失败");
        }
    }
}