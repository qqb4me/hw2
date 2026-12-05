package championship.mapper;

import championship.IResolver;
import championship.Player;
import championship.Position;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;

import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Готовит наборы данных (datasets) для графиков из данных чемпионата.
 */
public final class ChartDataMapper {

    /**
     * Вариант 1. Доля игроков каждой позиции.
     */
    public DefaultPieDataset<String> mapPositionsPieDataset(IResolver resolver) {
        Map<Position, Long> counts = resolver.getPlayers().stream()
                .collect(Collectors.groupingBy(
                        Player::getPosition,
                        () -> new EnumMap<>(Position.class),
                        Collectors.counting()
                ));

        DefaultPieDataset<String> dataset = new DefaultPieDataset<>();
        for (Position position : Position.values()) {
            long count = counts.getOrDefault(position, 0L);
            if (count > 0) {
                dataset.setValue(position.getRussianName(), count);
            }
        }
        return dataset;
    }

    /**
     * Вариант 2. Топ-10 команд по суммарной трансферной стоимости (в млн).
     */
    public DefaultCategoryDataset mapTop10TeamsCostDataset(IResolver resolver) {
        Map<String, Long> costByTeam = resolver.getPlayers().stream()
                .collect(Collectors.groupingBy(
                        Player::getTeam,
                        Collectors.summingLong(Player::getTransferCost)
                ));

        List<Map.Entry<String, Long>> top10 = costByTeam.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed()
                        .thenComparing(Map.Entry.comparingByKey()))
                .limit(10)
                .toList();

        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        for (Map.Entry<String, Long> entry : top10) {
            dataset.addValue(entry.getValue() / 1_000_000.0, "Стоимость", entry.getKey());
        }
        return dataset;
    }

    /**
     * Вариант 3. Зависимость голов от трансферной стоимости (в млн) для нападающих.
     */
    public XYSeriesCollection mapForwardsGoalsVsCostDataset(IResolver resolver) {
        XYSeries series = new XYSeries("Нападающие");

        resolver.getPlayers().stream()
                .filter(player -> player.getPosition() == Position.FORWARD)
                .sorted(Comparator.comparingLong(Player::getTransferCost))
                .forEach(player -> series.add(
                        player.getTransferCost() / 1_000_000.0,
                        player.getGoals()
                ));

        return new XYSeriesCollection(series);
    }

    /**
     * Вариант 4. Доля игроков из разных стран.
     */
    public DefaultPieDataset<String> mapNationalitiesPieDataset(IResolver resolver) {
        Map<String, Long> countByNationality = resolver.getPlayers().stream()
                .collect(Collectors.groupingBy(
                        Player::getNationality,
                        Collectors.counting()
                ));

        DefaultPieDataset<String> dataset = new DefaultPieDataset<>();
        countByNationality.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed()
                        .thenComparing(Map.Entry.comparingByKey()))
                .forEach(entry -> dataset.setValue(entry.getKey(), entry.getValue()));
        return dataset;
    }
}
