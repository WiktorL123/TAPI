package com.pjatk.musiclab.application.port.in;

import java.util.List;

public interface ChartGeneratorPort {
    byte[] generateBarChart( List<String> customers, List<Number> totals);
}
