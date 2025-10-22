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
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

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
    public byte[] generateLineChart(List<String> xLabels, List<Number> totals) {
        XYChart chart = new XYChartBuilder()
                .width(3000)
                .height(1000)
                .title("Sales by Month")
                .xAxisTitle("Month")
                .yAxisTitle("Total")
                .build();

        // 🔹 zamiana etykiet (String) na indeksy numeryczne
        List<Number> xIndexes = IntStream.range(0, xLabels.size())
                .mapToObj(i -> (Number) i)
                .toList();

        // 🔹 dodaj serię danych
        chart.addSeries("Sales", xIndexes, totals);

        // 🔹 funkcja formatująca etykiety osi X
        chart.setCustomXAxisTickLabelsFormatter(x -> {
            int index = x.intValue();
            return (index >= 0 && index < xLabels.size()) ? xLabels.get(index) : "";
        });

        // 🔹 styl
        XYStyler style = chart.getStyler();
        style.setMarkerSize(8);
        style.setLegendVisible(true);
        style.setChartTitleVisible(true);
        style.setXAxisTickMarkSpacingHint(100); // trochę luzu między etykietami

        // 🔹 renderuj do PNG
        var image = BitmapEncoder.getBufferedImage(chart);
        try (var baos = new java.io.ByteArrayOutputStream()) {
            ImageIO.write(image, "png", baos);
            return baos.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Failed to encode chart", e);
        }
    }


}
