package pt.upt.studymatch.studymatchbackend.service;

import java.util.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GroupMatcherTest {
    private final GroupMatcher matcher = new GroupMatcher();

    private List<GroupMatcher.Candidate> candidates(int count) {
        List<GroupMatcher.Candidate> result = new ArrayList<>();
        for (long id = 1; id <= count; id++) {
            result.add(new GroupMatcher.Candidate(
                id,
                Map.of(1L, (int) (id % 5) + 1)
            ));
        }
        return result;
    }

    @Test
    void distributesTwentyThreeAsFiveFiveFiveFourFour() {
        var groups = matcher.generate(candidates(23));
        assertEquals(List.of(5, 5, 5, 4, 4),
            groups.stream().map(List::size).toList());

        var allIds = groups.stream().flatMap(List::stream).toList();
        assertEquals(23, new HashSet<>(allIds).size());
    }

    @Test
    void acceptsFourFiveEightAndNineStudents() {
        for (int count : List.of(4, 5, 8, 9)) {
            var groups = matcher.generate(candidates(count));
            assertEquals(count,
                groups.stream().mapToInt(List::size).sum());
            assertTrue(groups.stream().allMatch(
                group -> group.size() == 4 || group.size() == 5
            ));
        }
    }

    @Test
    void rejectsImpossibleCounts() {
        assertThrows(IllegalArgumentException.class,
            () -> matcher.generate(candidates(6)));
        assertThrows(IllegalArgumentException.class,
            () -> matcher.generate(candidates(7)));
    }

    @Test
    void rejectsRepeatedStudent() {
        var input = candidates(4);
        input.set(3, input.get(0));
        assertThrows(IllegalArgumentException.class,
            () -> matcher.generate(input));
    }

    @Test
    void sameInputProducesSameGroups() {
        var input = candidates(13);
        assertEquals(matcher.generate(input), matcher.generate(input));
    }

    @Test
    void acceptsProvisionalAndMissingProfiles() {
        var input = List.of(
            new GroupMatcher.Candidate(1L, Map.of(1L, 5)),
            new GroupMatcher.Candidate(2L, Map.of(1L, 2)),
            new GroupMatcher.Candidate(3L, Map.of()),
            new GroupMatcher.Candidate(4L, Map.of(1L, 3))
        );
        assertEquals(4, matcher.generate(input).get(0).size());
    }

    @Test
    void rejectsNullEmptyAndTooFewCandidates() {
        assertThrows(IllegalArgumentException.class, () -> matcher.generate(null));
        for (int count = 0; count < 4; count++) {
            var input = candidates(count);
            assertThrows(IllegalArgumentException.class, () -> matcher.generate(input));
        }
    }

    @Test
    void coldStartTiesAreResolvedByIdRegardlessOfInputOrder() {
        var input = new ArrayList<GroupMatcher.Candidate>();
        for (long id = 9; id >= 1; id--) {
            input.add(new GroupMatcher.Candidate(id, Map.of()));
        }
        assertEquals(List.of(List.of(1L, 3L, 5L, 7L, 9L), List.of(2L, 4L, 6L, 8L)),
            matcher.generate(input));
    }

    @Test
    void complementarityAndStrengthPreserveKnownDistribution() {
        var input = List.of(
            new GroupMatcher.Candidate(1L, Map.of(1L, 5, 2L, 1)),
            new GroupMatcher.Candidate(2L, Map.of(1L, 1, 2L, 5)),
            new GroupMatcher.Candidate(3L, Map.of(1L, 4, 2L, 2)),
            new GroupMatcher.Candidate(4L, Map.of(1L, 2, 2L, 4)),
            new GroupMatcher.Candidate(5L, Map.of(1L, 3, 2L, 3)),
            new GroupMatcher.Candidate(6L, Map.of()),
            new GroupMatcher.Candidate(7L, Map.of(1L, 2)),
            new GroupMatcher.Candidate(8L, Map.of(2L, 2)));
        assertEquals(List.of(List.of(1L, 4L, 5L, 7L), List.of(2L, 3L, 6L, 8L)),
            matcher.generate(input));
        var reversed = new ArrayList<>(input);
        Collections.reverse(reversed);
        assertEquals(matcher.generate(input), matcher.generate(reversed));
    }

    @Test
    void allFeasibleCountsUpToOneHundredHaveNoMissingOrRepeatedStudents() {
        for (int count = 4; count <= 100; count++) {
            if (Set.of(6, 7, 11).contains(count)) continue;
            var groups = matcher.generate(candidates(count));
            var ids = groups.stream().flatMap(List::stream).toList();
            assertEquals(count, ids.size());
            assertEquals(count, new HashSet<>(ids).size());
            assertTrue(groups.stream().allMatch(group -> group.size() == 4 || group.size() == 5));
        }
        var impossible = candidates(11);
        assertThrows(IllegalArgumentException.class, () -> matcher.generate(impossible));
    }
}
