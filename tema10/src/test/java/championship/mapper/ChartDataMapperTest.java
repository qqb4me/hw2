package championship.mapper;

import championship.IResolver;
import championship.Player;
import championship.Position;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ChartDataMapperTest {

    @Mock
    private IResolver resolver;

    private final ChartDataMapper mapper = new ChartDataMapper();

    @Test
    void mapPositionsPieDatasetCountsPresentPositionsInEnumOrder() {
        when(resolver.getPlayers()).thenReturn(List.of(
                player("P1", "T1", Position.DEFENDER, "BR", 1_000_000L, 1),
                player("P2", "T1", Position.DEFENDER, "BR", 2_000_000L, 2),
                player("P3", "T1", Position.FORWARD, "DE", 3_000_000L, 5)
        ));

        DefaultPieDataset<String> dataset = mapper.mapPositionsPieDataset(resolver);

        assertEquals(2, dataset.getItemCount());
        assertEquals(2.0, dataset.getValue("Защитник").doubleValue());
        assertEquals(1.0, dataset.getValue("Нападающий").doubleValue());
        assertNull(dataset.getIndex("Вратарь") >= 0 ? dataset.getValue("Вратарь") : null);
        verify(resolver).getPlayers();
    }

    @Test
    void mapTop10TeamsCostDatasetLimitsToTop10AndConvertsToMillions() {
        List<Player> players = List.of(
                player("P1", "Team 01", Position.FORWARD, "BR", 10_000_000L, 1),
                player("P2", "Team 02", Position.FORWARD, "BR", 10_000_000L, 1),
                player("P3", "Team 03", Position.FORWARD, "BR", 20_000_000L, 1),
                player("P4", "Team 04", Position.FORWARD, "BR", 30_000_000L, 1),
                player("P5", "Team 05", Position.FORWARD, "BR", 40_000_000L, 1),
                player("P6", "Team 06", Position.FORWARD, "BR", 50_000_000L, 1),
                player("P7", "Team 07", Position.FORWARD, "BR", 60_000_000L, 1),
                player("P8", "Team 08", Position.FORWARD, "BR", 70_000_000L, 1),
                player("P9", "Team 09", Position.FORWARD, "BR", 80_000_000L, 1),
                player("P10", "Team 10", Position.FORWARD, "BR", 90_000_000L, 1),
                player("P11", "Team 11", Position.FORWARD, "BR", 5_000_000L, 1)
        );
        when(resolver.getPlayers()).thenReturn(players);

        DefaultCategoryDataset dataset = mapper.mapTop10TeamsCostDataset(resolver);

        assertEquals(10, dataset.getColumnCount());
        assertEquals("Team 10", dataset.getColumnKey(0));
        assertEquals(90.0, dataset.getValue("Стоимость", "Team 10").doubleValue(), 0.0001);
        assertEquals("Team 01", dataset.getColumnKey(8));
        assertEquals("Team 02", dataset.getColumnKey(9));
        verify(resolver).getPlayers();
    }

    @Test
    void mapForwardsGoalsVsCostDatasetFiltersForwardsAndSortsByCost() {
        when(resolver.getPlayers()).thenReturn(List.of(
                player("F2", "T1", Position.FORWARD, "BR", 20_000_000L, 18),
                player("D1", "T1", Position.DEFENDER, "BR", 15_000_000L, 2),
                player("F1", "T1", Position.FORWARD, "DE", 5_000_000L, 7)
        ));

        XYSeriesCollection dataset = mapper.mapForwardsGoalsVsCostDataset(resolver);

        assertEquals(1, dataset.getSeriesCount());
        XYSeries series = dataset.getSeries(0);
        assertEquals(2, series.getItemCount());
        assertEquals(5.0, series.getX(0).doubleValue(), 0.0001);
        assertEquals(7.0, series.getY(0).doubleValue(), 0.0001);
        assertEquals(20.0, series.getX(1).doubleValue(), 0.0001);
        assertEquals(18.0, series.getY(1).doubleValue(), 0.0001);
        verify(resolver).getPlayers();
    }

    @Test
    void mapNationalitiesPieDatasetSortsByCountDescendingThenName() {
        when(resolver.getPlayers()).thenReturn(List.of(
                player("P1", "T1", Position.FORWARD, "Germany", 1_000_000L, 1),
                player("P2", "T1", Position.FORWARD, "Brazil", 1_000_000L, 1),
                player("P3", "T1", Position.FORWARD, "Qatar", 1_000_000L, 1),
                player("P4", "T1", Position.FORWARD, "Qatar", 1_000_000L, 1)
        ));

        DefaultPieDataset<String> dataset = mapper.mapNationalitiesPieDataset(resolver);

        assertEquals(3, dataset.getItemCount());
        assertEquals("Qatar", dataset.getKey(0));
        assertEquals(2.0, dataset.getValue(0).doubleValue());
        assertEquals("Brazil", dataset.getKey(1));
        assertEquals("Germany", dataset.getKey(2));
        verify(resolver).getPlayers();
    }

    private static Player player(
            String name,
            String team,
            Position position,
            String nationality,
            long transferCost,
            int goals
    ) {
        return new Player(name, team, "City", position, nationality, "Agency", transferCost, 10, goals, 0, 0, 0);
    }
}
