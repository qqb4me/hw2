package championship.resolver;

import championship.Player;
import championship.Position;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PlayerResolverTest {

    @Test
    void getPlayersReturnsUnmodifiableCopy() {
        Player p1 = player("Alice", "Team A", Position.FORWARD, "Brazil", "Agency 1", 10_000_000L, 5, 1);
        PlayerResolver resolver = new PlayerResolver(List.of(p1));

        assertEquals(List.of(p1), resolver.getPlayers());
        assertThrows(UnsupportedOperationException.class, () -> resolver.getPlayers().add(p1));
    }

    @Test
    void getCountWithoutAgencyCountsPlayersWithMockedResponses() {
        Player noAgency = mock(Player.class);
        when(noAgency.hasAgency()).thenReturn(false);

        Player withAgency = mock(Player.class);
        when(withAgency.hasAgency()).thenReturn(true);

        PlayerResolver resolver = new PlayerResolver(List.of(noAgency, withAgency, noAgency));

        assertEquals(2, resolver.getCountWithoutAgency());
    }

    @Test
    void getMaxDefenderGoalsCountReturnsMaxOrZeroWhenNoDefenders() {
        Player def1 = player("D1", "T1", Position.DEFENDER, "Spain", "A1", 1_000_000L, 4, 0);
        Player def2 = player("D2", "T1", Position.DEFENDER, "Spain", "A1", 2_000_000L, 12, 0);
        Player fwd = player("F1", "T1", Position.FORWARD, "Spain", "A1", 3_000_000L, 30, 0);

        PlayerResolver resolver = new PlayerResolver(List.of(def1, def2, fwd));
        assertEquals(12, resolver.getMaxDefenderGoalsCount());

        PlayerResolver withoutDefenders = new PlayerResolver(List.of(fwd));
        assertEquals(0, withoutDefenders.getMaxDefenderGoalsCount());
    }

    @Test
    void getTheExpensiveGermanPlayerPositionFindsRussianPositionOrEmpty() {
        Player cheapGerman = player("G1", "T1", Position.GOALKEEPER, "germany", "A1", 5_000_000L, 0, 0);
        Player expensiveGerman = player("G2", "T1", Position.MIDFIELD, "Germany", "A1", 25_000_000L, 3, 0);
        Player expensiveBrazilian = player("B1", "T1", Position.FORWARD, "Brazil", "A1", 99_000_000L, 20, 0);

        PlayerResolver resolver = new PlayerResolver(List.of(cheapGerman, expensiveGerman, expensiveBrazilian));
        assertEquals("Полузащитник", resolver.getTheExpensiveGermanPlayerPosition());

        PlayerResolver noGermans = new PlayerResolver(List.of(expensiveBrazilian));
        assertEquals("", noGermans.getTheExpensiveGermanPlayerPosition());
    }

    @Test
    void getPlayersByPositionGroupsAndJoinsNames() {
        Player p1 = player("Ivan", "T1", Position.DEFENDER, "Russia", "A1", 1_000_000L, 1, 0);
        Player p2 = player("Petr", "T2", Position.DEFENDER, "Russia", "A1", 1_000_000L, 2, 0);
        Player p3 = player("Leo", "T1", Position.FORWARD, "Argentina", "A1", 5_000_000L, 10, 0);

        PlayerResolver resolver = new PlayerResolver(List.of(p1, p2, p3));
        Map<String, String> grouped = resolver.getPlayersByPosition();

        assertEquals(Map.of(
                "Защитник", "Ivan, Petr",
                "Нападающий", "Leo"
        ), grouped);
    }

    @Test
    void getTeamsReturnsSortedUniqueTeams() {
        Player p1 = player("P1", "Zenit", Position.FORWARD, "Russia", "A1", 1_000_000L, 1, 0);
        Player p2 = player("P2", "Arsenal", Position.DEFENDER, "England", "A1", 1_000_000L, 1, 0);
        Player p3 = player("P3", "Zenit", Position.MIDFIELD, "Russia", "A1", 1_000_000L, 1, 0);

        PlayerResolver resolver = new PlayerResolver(List.of(p1, p2, p3));
        Set<String> teams = resolver.getTeams();

        assertEquals(List.of("Arsenal", "Zenit"), List.copyOf(teams));
    }

    @Test
    void getTop5TeamsByGoalsCountSortsDescendingAndBreaksTiesByName() {
        List<Player> players = List.of(
                player("P1", "Alpha", Position.FORWARD, "BR", "A", 1L, 10, 0),
                player("P2", "Beta", Position.FORWARD, "BR", "A", 1L, 10, 0),
                player("P3", "Gamma", Position.FORWARD, "BR", "A", 1L, 20, 0),
                player("P4", "Delta", Position.FORWARD, "BR", "A", 1L, 15, 0),
                player("P5", "Epsilon", Position.FORWARD, "BR", "A", 1L, 12, 0),
                player("P6", "Zeta", Position.FORWARD, "BR", "A", 1L, 5, 0)
        );

        PlayerResolver resolver = new PlayerResolver(players);
        Map<String, Integer> top5 = resolver.getTop5TeamsByGoalsCount();

        assertEquals(
                List.of("Gamma", "Delta", "Epsilon", "Alpha", "Beta"),
                List.copyOf(top5.keySet())
        );
        assertEquals(20, top5.get("Gamma"));
        assertEquals(10, top5.get("Beta"));

        assertTrue(new PlayerResolver(List.of()).getTop5TeamsByGoalsCount().isEmpty());
    }

    @Test
    void getAgencyWithMinPlayersCountIgnoresBlankAndFindsMinTotalCost() {
        Player noAgency = player("P0", "T1", Position.FORWARD, "BR", "", 100L, 1, 0);
        Player a1p1 = player("P1", "T1", Position.FORWARD, "BR", "Agency B", 300L, 1, 0);
        Player a1p2 = player("P2", "T1", Position.FORWARD, "BR", "Agency B", 200L, 1, 0);
        Player a2 = player("P3", "T1", Position.FORWARD, "BR", "Agency A", 500L, 1, 0);
        Player a3 = player("P4", "T1", Position.FORWARD, "BR", "Agency C", 900L, 1, 0);

        PlayerResolver resolver = new PlayerResolver(List.of(noAgency, a1p1, a1p2, a2, a3));
        assertEquals("Agency A", resolver.getAgencyWithMinPlayersCount());

        PlayerResolver noAgencies = new PlayerResolver(List.of(noAgency));
        assertEquals("", noAgencies.getAgencyWithMinPlayersCount());
    }

    @Test
    void getTheRudestTeamFindsHighestAverageRedCardsAndBreaksTies() {
        Player t1p1 = player("P1", "Team B", Position.DEFENDER, "BR", "A", 1L, 0, 4);
        Player t1p2 = player("P2", "Team B", Position.DEFENDER, "BR", "A", 1L, 0, 2);
        Player t2p1 = player("P3", "Team A", Position.DEFENDER, "BR", "A", 1L, 0, 3);
        Player t3p1 = player("P4", "Team C", Position.DEFENDER, "BR", "A", 1L, 0, 1);

        PlayerResolver resolver = new PlayerResolver(List.of(t1p1, t1p2, t2p1, t3p1));
        assertEquals("Team A", resolver.getTheRudestTeam());

        PlayerResolver empty = new PlayerResolver(List.of());
        assertEquals("", empty.getTheRudestTeam());
    }

    private static Player player(
            String name,
            String team,
            Position position,
            String nationality,
            String agency,
            long transferCost,
            int goals,
            int redCards
    ) {
        return new Player(name, team, "City", position, nationality, agency, transferCost, 10, goals, 0, 0, redCards);
    }
}
