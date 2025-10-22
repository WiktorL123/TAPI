package com.pjatk.musiclab.application;
import com.pjatk.musiclab.application.port.out.ChartGeneratorPort;
import org.knowm.xchart.*;
import org.knowm.xchart.style.XYStyler;
import org.springframework.stereotype.Component;

import javax.imageio.ImageIO;
import java.io.ByteArrayOutputStream;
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

        List<Number> xIndexes = IntStream.range(0, xLabels.size())
                .mapToObj(i -> (Number) i)
                .toList();

        chart.addSeries("Sales", xIndexes, totals);

        chart.setCustomXAxisTickLabelsFormatter(x -> {
            int index = x.intValue();
            return (index >= 0 && index < xLabels.size()) ? xLabels.get(index) : "";
        });


        XYStyler style = chart.getStyler();
        style.setMarkerSize(8);
        style.setLegendVisible(true);
        style.setChartTitleVisible(true);
        style.setXAxisTickMarkSpacingHint(100);

        var image = BitmapEncoder.getBufferedImage(chart);
        try (var baos = new java.io.ByteArrayOutputStream()) {
            ImageIO.write(image, "png", baos);
            return baos.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Failed to encode chart", e);
        }
    }

    @Override
    public byte[] generatePieChart(Map<String, Number> chartData) {
        PieChart chart = new PieChartBuilder()
                .width(3000)
                .height(1000)
                .title("Sales Per Country")
                .build();
        var style = chart.getStyler();

        style.setLegendVisible(true);
        chart.getStyler().setPlotContentSize(.9);
        chart.getStyler().setStartAngleInDegrees(90);

        chartData.forEach(chart::addSeries);
        try(ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            BitmapEncoder.saveBitmap(chart, baos, BitmapEncoder.BitmapFormat.PNG);
            return baos.toByteArray();
        }
        catch (Exception e){
            throw new RuntimeException("Failed to encode chart", e);
        }
    }
}
