package pt.upt.studymatch.studymatchbackend.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Finds 5b + 4a = count, preferring the greatest possible number of groups of five. */
final class GroupSizePolicy {
    private GroupSizePolicy() {}

    static List<Integer> forStudentCount(int count) {
        for (int fives = count / 5; fives >= 0; fives--) {
            int remaining = count - 5 * fives;
            if (remaining % 4 == 0) {
                List<Integer> sizes = new ArrayList<>(Collections.nCopies(fives, 5));
                sizes.addAll(Collections.nCopies(remaining / 4, 4));
                return sizes;
            }
        }
        throw new IllegalArgumentException("Não é possível formar apenas grupos de 4 ou 5");
    }
}
