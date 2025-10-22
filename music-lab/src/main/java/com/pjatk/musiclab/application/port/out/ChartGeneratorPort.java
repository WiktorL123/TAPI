package com.pjatk.musiclab.application.port.out;

import java.util.List;

public interface ChartGeneratorPort {
    byte[] generateBarChart( List<String> customers, List<Number> totals);
    byte[] generateLineChart(List<String> xLabels, List<Number> totals);
}
