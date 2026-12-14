package ru.otus.java.pro.hw06.strategy;

import org.junit.jupiter.api.Test;
import ru.otus.java.pro.hw06.domain.Denomination;

import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GreedyWithdrawalStrategyTest {

    private final WithdrawalStrategy strategy = new GreedyWithdrawalStrategy();

    @Test
    void shouldPreferLargerDenominations() {
        Map<Denomination, Integer> available = Map.of(
                Denomination.FIVE_HUNDRED, 2,
                Denomination.ONE_HUNDRED, 10,
                Denomination.FIFTY, 10
        );

        Map<Denomination, Integer> plan = strategy.plan(650, available).orElseThrow();

        assertEquals(1, plan.get(Denomination.FIVE_HUNDRED));
        assertEquals(1, plan.get(Denomination.ONE_HUNDRED));
        assertEquals(1, plan.get(Denomination.FIFTY));
    }

    @Test
    void shouldReturnEmptyWhenRemainderCannotBeDispensed() {
        Map<Denomination, Integer> available = Map.of(
                Denomination.ONE_HUNDRED, 1,
                Denomination.FIFTY, 1
        );

        Optional<Map<Denomination, Integer>> plan = strategy.plan(30, available);

        assertTrue(plan.isEmpty());
    }

    @Test
    void shouldRespectAvailableCount() {
        Map<Denomination, Integer> available = Map.of(
                Denomination.ONE_THOUSAND, 1,
                Denomination.FIVE_HUNDRED, 3
        );

        Map<Denomination, Integer> plan = strategy.plan(1500, available).orElseThrow();

        assertEquals(1, plan.get(Denomination.ONE_THOUSAND));
        assertEquals(1, plan.get(Denomination.FIVE_HUNDRED));
    }
}
