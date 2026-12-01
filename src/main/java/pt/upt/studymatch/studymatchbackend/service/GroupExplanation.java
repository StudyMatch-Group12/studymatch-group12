package pt.upt.studymatch.studymatchbackend.service;

import java.util.*;

/** Indicators calculated with the same neutral level used by GroupMatcher. */
public final class GroupExplanation {
    private GroupExplanation() {}

    public record Indicator(double mean, double spread, List<Long> complementaryCompetencyIds) {}

    public static Indicator calculate(List<GroupMatcher.Candidate> members, Set<Long> competencyIds) {
        if (members == null || members.isEmpty()) {
            throw new IllegalArgumentException("O grupo não pode estar vazio");
        }
        Set<Long> ids = new TreeSet<>(competencyIds);
        double[] means = members.stream().mapToDouble(member -> ids.isEmpty() ? 3.0 :
                ids.stream().mapToInt(id -> member.levels().getOrDefault(id, 3)).average().orElse(3.0)).toArray();
        double mean = Arrays.stream(means).average().orElse(3.0);
        double spread = Arrays.stream(means).max().orElse(3.0) - Arrays.stream(means).min().orElse(3.0);
        List<Long> complementary = ids.stream().filter(id -> {
            int min = members.stream().mapToInt(m -> m.levels().getOrDefault(id, 3)).min().orElse(3);
            int max = members.stream().mapToInt(m -> m.levels().getOrDefault(id, 3)).max().orElse(3);
            return max >= 4 && max - min >= 2;
        }).toList();
        return new Indicator(mean, spread, complementary);
    }
}
