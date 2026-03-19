package citic.famc.evaluation.dto;

import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
public class RadarDataDTO {
    private List<String> dimensions;
    private List<SeriesItem> series;

    @Data
    public static class SeriesItem {
        private String name;
        private List<Double> data;
        private String systemCode;
    }
}
