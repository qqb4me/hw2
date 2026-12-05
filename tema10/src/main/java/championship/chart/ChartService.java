package championship.chart;

import championship.IResolver;
import championship.Player;
import championship.mapper.ChartDataMapper;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartUtils;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.CategoryAxis;
import org.jfree.chart.axis.CategoryLabelPositions;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.labels.StandardCategoryItemLabelGenerator;
import org.jfree.chart.labels.StandardPieSectionLabelGenerator;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PiePlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;
import org.jfree.data.xy.XYSeriesCollection;

import java.awt.Color;
import java.awt.Font;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

/**
 * Строит и сохраняет графики для четырёх вариантов задания 2.
 */
public final class ChartService {
    private static final int WIDTH = 1000;
    private static final int HEIGHT = 700;
    private static final Font TITLE_FONT = new Font("SansSerif", Font.BOLD, 18);
    private static final Font TEXT_FONT = new Font("SansSerif", Font.PLAIN, 12);

    private final ChartDataMapper dataMapper;

    public ChartService() {
        this(new ChartDataMapper());
    }

    public ChartService(ChartDataMapper dataMapper) {
        this.dataMapper = dataMapper;
    }

    public List<ChartInfo> createAndSaveAll(
            List<Player> players,
            IResolver resolver,
            Path outputDirectory
    ) throws IOException {
        return createAndSave(players, resolver, outputDirectory, 0);
    }

    /**
     * @param variant номер варианта от 1 до 4, либо 0 — построить все варианты
     */
    public List<ChartInfo> createAndSave(
            List<Player> players,
            IResolver resolver,
            Path outputDirectory,
            int variant
    ) throws IOException {
        if (variant < 0 || variant > 4) {
            throw new IllegalArgumentException("Номер варианта должен быть от 1 до 4");
        }

        Files.createDirectories(outputDirectory);

        List<Integer> variants = variant == 0
                ? List.of(1, 2, 3, 4)
                : List.of(variant);

        List<ChartInfo> result = new ArrayList<>();

        for (int currentVariant : variants) {
            JFreeChart chart = switch (currentVariant) {
                case 1 -> createPositionsPieChart(resolver);
                case 2 -> createTop10TeamsBarChart(resolver);
                case 3 -> createForwardsLineChart(resolver);
                case 4 -> createNationalitiesPieChart(resolver);
                default -> throw new IllegalArgumentException("Неизвестный вариант: " + currentVariant);
            };

            String fileName = switch (currentVariant) {
                case 1 -> "variant1-positions.png";
                case 2 -> "variant2-top10-teams-value.png";
                case 3 -> "variant3-forwards-goals-vs-cost.png";
                case 4 -> "variant4-nationalities.png";
                default -> throw new IllegalArgumentException("Неизвестный вариант: " + currentVariant);
            };

            Path file = outputDirectory.resolve(fileName);
            ChartUtils.saveChartAsPNG(file.toFile(), chart, WIDTH, HEIGHT);
            result.add(new ChartInfo(currentVariant, chart.getTitle().getText(), file, chart));
        }

        return result;
    }

    /**
     * Вариант 1. Доля игроков каждой позиции — круговая диаграмма.
     */
    private JFreeChart createPositionsPieChart(IResolver resolver) {
        DefaultPieDataset<String> dataset = dataMapper.mapPositionsPieDataset(resolver);

        JFreeChart chart = ChartFactory.createPieChart(
                "Доли позиций игроков",
                dataset,
                true,
                true,
                false
        );
        decorate(chart);

        PiePlot<?> plot = (PiePlot<?>) chart.getPlot();
        plot.setLabelFont(TEXT_FONT);
        plot.setLabelGenerator(new StandardPieSectionLabelGenerator("{0}: {1} ({2})"));
        plot.setBackgroundPaint(Color.WHITE);
        plot.setOutlineVisible(false);

        return chart;
    }

    /**
     * Вариант 2. Топ-10 команд по суммарной трансферной стоимости — столбчатая диаграмма.
     */
    private JFreeChart createTop10TeamsBarChart(IResolver resolver) {
        DefaultCategoryDataset dataset = dataMapper.mapTop10TeamsCostDataset(resolver);

        JFreeChart chart = ChartFactory.createBarChart(
                "Топ-10 команд по суммарной трансферной стоимости",
                "Команда",
                "Стоимость, млн",
                dataset,
                PlotOrientation.VERTICAL,
                false,
                true,
                false
        );
        decorate(chart);

        CategoryPlot plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setRangeGridlinePaint(new Color(220, 220, 220));

        CategoryAxis domainAxis = plot.getDomainAxis();
        domainAxis.setTickLabelFont(new Font("SansSerif", Font.PLAIN, 10));
        domainAxis.setCategoryLabelPositions(CategoryLabelPositions.UP_45);

        NumberAxis rangeAxis = (NumberAxis) plot.getRangeAxis();
        rangeAxis.setTickLabelFont(TEXT_FONT);

        BarRenderer renderer = (BarRenderer) plot.getRenderer();
        renderer.setDefaultItemLabelsVisible(true);
        renderer.setDefaultItemLabelFont(new Font("SansSerif", Font.PLAIN, 9));
        renderer.setDefaultItemLabelGenerator(
                new StandardCategoryItemLabelGenerator("{2}", new DecimalFormat("#,##0.0"))
        );
        renderer.setMaximumBarWidth(0.08);

        return chart;
    }

    /**
     * Вариант 3. Зависимость голов от трансферной стоимости для нападающих — линейный график.
     */
    private JFreeChart createForwardsLineChart(IResolver resolver) {
        XYSeriesCollection dataset = dataMapper.mapForwardsGoalsVsCostDataset(resolver);

        JFreeChart chart = ChartFactory.createXYLineChart(
                "Голы нападающих в зависимости от трансферной стоимости",
                "Трансферная стоимость, млн",
                "Голы",
                dataset,
                PlotOrientation.VERTICAL,
                false,
                true,
                false
        );
        decorate(chart);

        XYPlot plot = chart.getXYPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setDomainGridlinePaint(new Color(230, 230, 230));
        plot.setRangeGridlinePaint(new Color(230, 230, 230));
        plot.getDomainAxis().setTickLabelFont(TEXT_FONT);
        plot.getRangeAxis().setTickLabelFont(TEXT_FONT);

        return chart;
    }

    /**
     * Вариант 4. Доля игроков из разных стран — круговая диаграмма.
     */
    private JFreeChart createNationalitiesPieChart(IResolver resolver) {
        DefaultPieDataset<String> dataset = dataMapper.mapNationalitiesPieDataset(resolver);

        JFreeChart chart = ChartFactory.createPieChart(
                "Доли игроков из разных стран",
                dataset,
                true,
                true,
                false
        );
        decorate(chart);

        PiePlot<?> plot = (PiePlot<?>) chart.getPlot();
        plot.setLabelFont(TEXT_FONT);
        plot.setLabelGenerator(new StandardPieSectionLabelGenerator("{0}: {1} ({2})"));
        plot.setBackgroundPaint(Color.WHITE);
        plot.setOutlineVisible(false);

        return chart;
    }

    private static void decorate(JFreeChart chart) {
        chart.setBackgroundPaint(Color.WHITE);
        chart.getTitle().setFont(TITLE_FONT);

        if (chart.getLegend() != null) {
            chart.getLegend().setItemFont(TEXT_FONT);
            chart.getLegend().setBackgroundPaint(Color.WHITE);
        }
    }
}
