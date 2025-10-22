package com.pjatk.musiclab.application;
import com.pjatk.musiclab.application.port.out.ChartGeneratorPort;
import org.knowm.xchart.BitmapEncoder;
import org.knowm.xchart.CategoryChartBuilder;
import org.knowm.xchart.XYChart;
import org.knowm.xchart.XYChartBuilder;
import org.knowm.xchart.style.XYStyler;
import org.springframework.stereotype.Component;

import javax.imageio.ImageIO;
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
    public byte[] generateLineChart(List<String> xLabels, List<Number> totals){
        XYChart chart = new XYChartBuilder()
                .width(3000)
                .height(1000)
                .title("Sales by Month")
                .xAxisTitle("Month")
                .yAxisTitle("total")
                .build();

        XYStyler style = chart.getStyler();
        chart.addSeries("Sales", xLabels, totals);
        var image = BitmapEncoder.getBufferedImage(chart);

        try(var baos = new java.io.ByteArrayOutputStream()){
            ImageIO.write(image, "png", baos);
            return baos.toByteArray();
        }catch (Exception e){
            throw new RuntimeException("Failed to encode chart", e);
        }
    }
}
