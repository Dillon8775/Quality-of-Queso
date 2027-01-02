package net.dillon.qualityofqueso.util.data;

import java.util.*;
import java.util.function.BiPredicate;

/**
 * Pairs the stacks of a saved inventory layout with the stacks the player currently has.
 */
public final class LayoutMatcher {

    /**
     * @param sources for each wanted stack, the slot which currently holds its match, or {@code -1} if it's missing.
     * @param matched how many wanted stacks have a match.
     * @param precise how many of those matches came from any tier other than the last (loosest) one.
     */
    public record Result(int[] sources, int matched, int precise) {
    }

    /**
     * Finds a match for each wanted stack, using every current stack at most once.
     * <p>Every tier is finished for all wanted stacks before moving on to the next, so that a loose match never takes a stack which another slot matches better.</p>
     *
     * @param wanted    mapped to slot -> stack that belongs there.
     * @param current   mapped to slot -> stack that is there right now (without empty stacks).
     * @param tiers     how stacks can match, from strictest to loosest.
     * @param sameCount if two stacks have the same count, only used to choose between equally good matches.
     */
    public static <T> Result match(Map<Integer, T> wanted, Map<Integer, T> current, List<BiPredicate<T, T>> tiers, BiPredicate<T, T> sameCount) {
        List<Map.Entry<Integer, T>> entries = List.copyOf(wanted.entrySet());
        int[] sources = new int[entries.size()];
        Arrays.fill(sources, -1);

        Set<Integer> used = new HashSet<>();
        int precise = 0;

        for (int tier = 0; tier < tiers.size(); tier++) {
            BiPredicate<T, T> matches = tiers.get(tier);

            // Stacks already in the right slot go first, then stacks with the same count, then anything else
            for (int preference = 0; preference < 3; preference++) {
                for (int i = 0; i < sources.length; i++) {
                    if (sources[i] != -1) {
                        continue;
                    }

                    int slot = entries.get(i).getKey();
                    T stack = entries.get(i).getValue();

                    for (Map.Entry<Integer, T> candidate : current.entrySet()) {
                        boolean preferred = switch (preference) {
                            case 0 -> candidate.getKey() == slot;
                            case 1 -> sameCount.test(stack, candidate.getValue());
                            default -> true;
                        };

                        if (preferred && !used.contains(candidate.getKey()) && matches.test(stack, candidate.getValue())) {
                            sources[i] = candidate.getKey();
                            used.add(candidate.getKey());
                            if (tier < tiers.size() - 1) {
                                precise++;
                            }
                            break;
                        }
                    }
                }
            }
        }

        return new Result(sources, used.size(), precise);
    }
}