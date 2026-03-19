package citic.famc.evaluation.config;

import citic.famc.evaluation.service.CalculationService;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicLong;

@Configuration
public class MetricsConfig {

    private final AtomicLong systemCount = new AtomicLong(0);
    private final AtomicLong indicatorCount = new AtomicLong(0);
    private final AtomicLong dataRecordCount = new AtomicLong(0);

    public MetricsConfig(MeterRegistry registry, 
                        citic.famc.evaluation.repository.SystemRepository systemRepository,
                        citic.famc.evaluation.repository.IndicatorRepository indicatorRepository,
                        citic.famc.evaluation.repository.IndicatorDataRepository dataRepository) {
        
        Gauge.builder("evaluation.systems.total", systemCount, AtomicLong::get)
                .description("Total number of evaluation systems")
                .register(registry);
        
        Gauge.builder("evaluation.indicators.total", indicatorCount, AtomicLong::get)
                .description("Total number of indicators")
                .register(registry);
        
        Gauge.builder("evaluation.data.records.total", dataRecordCount, AtomicLong::get)
                .description("Total number of data records")
                .register(registry);
        
        systemCount.set(systemRepository.count());
        indicatorCount.set(indicatorRepository.count());
        dataRecordCount.set(dataRepository.count());
    }

    @Bean
    public Counter calculationCounter(MeterRegistry registry) {
        return Counter.builder("evaluation.calculations.total")
                .description("Total number of calculations performed")
                .register(registry);
    }

    @Bean
    public Timer calculationTimer(MeterRegistry registry) {
        return Timer.builder("evaluation.calculations.duration")
                .description("Calculation execution time")
                .publishPercentiles(0.5, 0.95, 0.99)
                .sla(Duration.ofMillis(100), Duration.ofMillis(500), Duration.ofMillis(1000))
                .register(registry);
    }

    @Bean
    public Counter excelImportCounter(MeterRegistry registry) {
        return Counter.builder("evaluation.excel.imports.total")
                .description("Total number of Excel imports")
                .register(registry);
    }

    @Bean
    public Timer excelImportTimer(MeterRegistry registry) {
        return Timer.builder("evaluation.excel.imports.duration")
                .description("Excel import execution time")
                .publishPercentiles(0.5, 0.95, 0.99)
                .register(registry);
    }

    @Bean
    public Counter excelExportCounter(MeterRegistry registry) {
        return Counter.builder("evaluation.excel.exports.total")
                .description("Total number of Excel exports")
                .register(registry);
    }
}