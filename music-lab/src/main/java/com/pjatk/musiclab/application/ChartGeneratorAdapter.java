package com.pjatk.musiclab.application;
import com.pjatk.musiclab.application.port.in.ChartGeneratorPort;
import org.knowm.xchart.CategoryChartBuilder;
import org.knowm.xchart.SwingWrapper;
import org.springframework.stereotype.Component;

import java.util.List;
@Component
public class ChartGeneratorAdapter implements ChartGeneratorPort {
    @Override
    public byte[] generateBarChart(List<String> customers, List<Number> totals) {
            var chart = new CategoryChartBuilder()
                    .width(3000)
                    .height(1000)
                    .xAxisTitle("email")
                    .yAxisTitle("total")
                    .build();

            var styler = chart.getStyler();
            styler.setAvailableSpaceFill(0.9);
            styler.setOverlapped(false);
            styler.setLegendVisible(false);
            styler.setPlotGridVerticalLinesVisible(false);

            chart.addSeries("Sales",customers, totals );
            var image = org.knowm.xchart.BitmapEncoder.getBufferedImage(chart);
            try (var baos = new java.io.ByteArrayOutputStream()){
                javax.imageio.ImageIO.write(image, "png", baos);
                return baos.toByteArray();
            }
            catch (Exception e){
                throw new RuntimeException("Failed to encode chart", e);
            }

    }
}
