package pt.upt.studymatch.studymatchbackend.service;

import java.util.*;
import org.springframework.stereotype.Service;

@Service
public class GroupMatcher {
    public record Candidate(Long studentId, Map<Long, Integer> levels) {
        public Candidate {
            Objects.requireNonNull(studentId);
            Objects.requireNonNull(levels);
            levels = Map.copyOf(levels);
        }
    }

    public List<List<Long>> generate(List<Candidate> candidates) {
        validateCandidates(candidates);
        List<Integer> sizes = GroupSizePolicy.forStudentCount(candidates.size());
        Set<Long> competencyIds = new TreeSet<>();
        for (Candidate candidate : candidates) {
            competencyIds.addAll(candidate.levels().keySet());
        }

        List<List<Candidate>> groups = new ArrayList<>();
        sizes.forEach(ignored -> groups.add(new ArrayList<>()));
        for (Candidate candidate : orderedCandidates(candidates, competencyIds)) {
            groups.get(selectGroup(groups, sizes, candidate, competencyIds)).add(candidate);
        }
        return groups.stream()
            .map(group -> group.stream().map(Candidate::studentId).toList())
            .toList();
    }

    private void validateCandidates(List<Candidate> candidates) {
        if (candidates == null || candidates.size() < 4) {
            throw new IllegalArgumentException(
                "São necessários pelo menos 4 estudantes"
            );
        }

        long uniqueStudents = candidates.stream()
            .map(Candidate::studentId)
            .distinct()
            .count();

        if (uniqueStudents != candidates.size()) {
            throw new IllegalArgumentException("Estudantes repetidos");
        }

    }

    private List<Candidate> orderedCandidates(List<Candidate> candidates, Set<Long> competencyIds) {
        List<Candidate> ordered = new ArrayList<>(candidates);
        ordered.sort(
            Comparator.comparingDouble(
                (Candidate candidate) ->
                    average(candidate, competencyIds)
            ).reversed().thenComparing(Candidate::studentId)
        );

        return ordered;
    }

    private int selectGroup(List<List<Candidate>> groups, List<Integer> sizes,
            Candidate candidate, Set<Long> competencyIds) {
        int chosen = -1;
        double best = Double.NEGATIVE_INFINITY;
        for (int i = 0; i < groups.size(); i++) {
            List<Candidate> group = groups.get(i);
            if (group.size() >= sizes.get(i)) {
                continue;
            }
            double score = score(group, candidate, competencyIds, i);
            // Strict comparison preserves the first group's deterministic tie-break.
            if (score > best) {
                best = score;
                chosen = i;
            }
        }
        return chosen;
    }

    private double score(List<Candidate> group, Candidate candidate,
            Set<Long> competencyIds, int groupIndex) {
        return group.isEmpty() ? 1_000_000 - groupIndex
            : 10 * complementarity(group, candidate, competencyIds) - groupStrength(group, competencyIds);
    }

    private double average(
            Candidate candidate,
            Set<Long> competencyIds) {
        if (competencyIds.isEmpty()) {
            return 3;
        }

        return competencyIds.stream()
            .mapToInt(id -> candidate.levels().getOrDefault(id, 3))
            .average()
            .orElse(3);
    }

    private double groupStrength(
            List<Candidate> group,
            Set<Long> competencyIds) {
        return group.stream()
            .mapToDouble(c -> average(c, competencyIds))
            .sum();
    }

    private double complementarity(
            List<Candidate> group,
            Candidate candidate,
            Set<Long> competencyIds) {
        double gain = 0;
        for (Long id : competencyIds) {
            int previousBest = group.stream()
                .mapToInt(c -> c.levels().getOrDefault(id, 3))
                .max()
                .orElse(3);
            int candidateLevel =
                candidate.levels().getOrDefault(id, 3);
            gain += Math.max(0, candidateLevel - previousBest);
        }
        return gain;
    }
}
