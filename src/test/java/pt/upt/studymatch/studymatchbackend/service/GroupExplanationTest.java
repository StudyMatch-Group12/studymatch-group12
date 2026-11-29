package pt.upt.studymatch.studymatchbackend.service;

import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GroupExplanationTest {
    @Test void complementaryAndBalancedScores() {
        var result = GroupExplanation.calculate(List.of(
            new GroupMatcher.Candidate(1L, Map.of(7L, 5, 8L, 1)),
            new GroupMatcher.Candidate(2L, Map.of(7L, 1, 8L, 5))), Set.of(7L, 8L));
        assertEquals(3.0, result.mean());
        assertEquals(0.0, result.spread());
        assertEquals(List.of(7L, 8L), result.complementaryCompetencyIds());
    }

    @Test void coldStartUsesNeutralLevel() {
        var result = GroupExplanation.calculate(List.of(
            new GroupMatcher.Candidate(1L, Map.of()),
            new GroupMatcher.Candidate(2L, Map.of(7L, 5))), Set.of(7L));
        assertEquals(4.0, result.mean());
        assertEquals(2.0, result.spread());
        assertEquals(List.of(7L), result.complementaryCompetencyIds());
    }

    @Test void emptyCatalogAndInvalidGroup() {
        var candidate = new GroupMatcher.Candidate(1L, Map.of());
        assertEquals(3.0, GroupExplanation.calculate(List.of(candidate), Set.of()).mean());
        assertThrows(IllegalArgumentException.class, () -> GroupExplanation.calculate(List.of(), Set.of()));
    }
}
