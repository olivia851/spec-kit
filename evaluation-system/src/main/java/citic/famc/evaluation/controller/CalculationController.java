package citic.famc.evaluation.controller;

import citic.famc.evaluation.common.ResponseResult;
import citic.famc.evaluation.service.CalculationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

@Slf4j
@RestController
@RequestMapping("/api/calculation")
@RequiredArgsConstructor
public class CalculationController {

    private final CalculationService calculationService;

    /**
     * 计算单个系统的得分
     * POST /api/calculation/system
     */
    @PostMapping("/system")
    public ResponseResult<Void> calculateSystem(@RequestParam Long systemId, @RequestParam String period) {
        log.info("[计算系统得分] systemId={}, period={}", systemId, period);

        CompletableFuture<Void> future = calculationService.calculateSystemScore(systemId, period);

        return ResponseResult.success();
    }

    /**
     * 重新计算所有系统的得分
     * POST /api/calculation/recalculate
     */
    @PostMapping("/recalculate")
    public ResponseResult<Void> recalculateAll() {
        log.info("[重新计算所有系统得分]");

        CompletableFuture<Void> future = calculationService.recalculateAllScores();

        return ResponseResult.success();
    }

    /**
     * 查询系统得分结果
     * GET /api/calculation/results
     */
    @GetMapping("/results")
    public ResponseResult<Map<String, Object>> getResults(@RequestParam Long systemId, @RequestParam String period) {
        log.info("[查询计算结果] systemId={}, period={}", systemId, period);

        Map<String, Object> results = calculationService.calculateSystemScore(systemId, period);

        return ResponseResult.success(results);
    }

    /**
     * 查询维度得分
     * GET /api/calculation/dimension-score
     */
    @GetMapping("/dimension-score")
    public ResponseResult< Map<String, Object>> getDimensionScore(@RequestParam String dimensionCode, @RequestParam String period) {
        log.info("[查询维度得分] dimensionCode={}, period={}", dimensionCode, period);

        Map<String, Object> result = Map.of(
                "dimensionCode", dimensionCode,
                "period", period,
                "score", calculationService.calculateDimensionScore(dimensionCode, period)
        );

        return ResponseResult.success(result);
    }
}
