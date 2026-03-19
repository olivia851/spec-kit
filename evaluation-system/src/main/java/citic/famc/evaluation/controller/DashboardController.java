package citic.famc.evaluation.controller;

import citic.famc.evaluation.common.ResponseResult;
import citic.famc.evaluation.entity.DimensionConfig;
import citic.famc.evaluation.service.CalculationService;
import citic.famc.evaluation.service.DimensionConfigService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.*;

@Slf4j
@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final CalculationService calculationService;
    private final DimensionConfigService dimensionConfigService;

    /**
     * 获取仪表板数据
     * GET /api/dashboard?systemId=1&period=2024-03
     */
    @GetMapping
    public ResponseResult<Map<String, Object>> getDashboardData(
            @RequestParam Long systemId,
            @RequestParam String period) {

        log.info("[获取仪表板数据] systemId={}, period={}", systemId, period);

        // 计算系统得分
        Map<String, Object> systemScore = calculationService.calculateSystemScore(systemId, period);

        // 构建响应数据
        Map<String, Object> dashboardData = new HashMap<>();
        dashboardData.put("systemId", systemId);
        dashboardData.put("period", period);
        dashboardData.put("calculationTime", LocalDateTime.now());

        // 维度得分
        List<Map<String, Object>> dimensionScores = (List<Map<String, Object>>) systemScore.get("dimensionScores");
        dashboardData.put("dimensionScores", dimensionScores);

        // 雷达图数据（ECharts格式）
        Map<String, Object> radarData = new HashMap<>();
        radarData.put("indicator", dimensionScores.stream()
                .map(ds -> Map.of(
                        "name", ds.get("dimension"),
                        "max", 100
                ))
                .collect(Collectors.toList()));

        radarData.put("data", List.of(Map.of(
                "value", dimensionScores.stream()
                        .map(ds -> (BigDecimal) ds.get("score"))
                        .collect(Collectors.toList()),
                "name", "系统得分"
        )));

        dashboardData.put("radarData", radarData);
        dashboardData.put("totalScore", systemScore.get("totalScore"));

        return ResponseResult.success(dashboardData);
    }

    /**
     * 获取维度配置（用于雷达图维度显示）
     * GET /api/dashboard/dimensions
     */
    @GetMapping("/dimensions")
    public ResponseResult<List<Map<String, Object>>> getDimensions(
            @RequestParam(required = false) String status) {

        log.info("[获取维度配置] status={}", status);

        List<DimensionConfig> dimensions = dimensionConfigService.getAllDimensions(status);

        List<Map<String, Object>> dimensionList = dimensions.stream()
                .map(dim -> Map.of(
                        "code", dim.getDimensionCode(),
                        "name", dim.getDimensionName(),
                        "weight", dim.getWeight(),
                        "icon", dim.getIconClass()
                ))
                .collect(Collectors.toList());

        return ResponseResult.success(dimensionList);
    }
}
