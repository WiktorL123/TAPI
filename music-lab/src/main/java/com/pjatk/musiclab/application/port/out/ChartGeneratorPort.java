package com.pjatk.musiclab.application.port.out;

import java.util.List;
import java.util.Map;

public interface ChartGeneratorPort {
    byte[] generateBarChart( List<String> customers, List<Number> totals);
    byte[] generateLineChart(List<String> xLabels, List<Number> totals);

    byte[] generatePieChart(Map<String, Number> chartData);
}
