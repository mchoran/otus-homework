package ru.otus.java.pro.hw06.atm;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.otus.java.pro.hw06.cell.CassetteCell;
import ru.otus.java.pro.hw06.domain.CashBundle;
import ru.otus.java.pro.hw06.domain.Denomination;
import ru.otus.java.pro.hw06.exception.CannotDispenseException;
import ru.otus.java.pro.hw06.strategy.GreedyWithdrawalStrategy;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DefaultAtmTest {

    private Atm atm;

    @BeforeEach
    void setUp() {
        atm = AtmFactory.createDefault();
        atm.deposit(Denomination.FIVE_THOUSAND, 2);
        atm.deposit(Denomination.ONE_THOUSAND, 5);
        atm.deposit(Denomination.FIVE_HUNDRED, 4);
        atm.deposit(Denomination.TWO_HUNDRED, 3);
        atm.deposit(Denomination.ONE_HUNDRED, 10);
        atm.deposit(Denomination.FIFTY, 6);
    }

    @Test
    void getBalanceShouldSumAllCells() {
        assertEquals(2 * 5000 + 5 * 1000 + 4 * 500 + 3 * 200 + 10 * 100 + 6 * 50, atm.getBalance());
    }

    @Test
    void withdrawShouldReturnMinimalBanknoteSet() {
        CashBundle bundle = atm.withdraw(5800);

        assertEquals(5800, bundle.totalAmount());
        assertEquals(1, bundle.countOf(Denomination.FIVE_THOUSAND));
        assertEquals(1, bundle.countOf(Denomination.FIVE_HUNDRED));
        assertEquals(1, bundle.countOf(Denomination.TWO_HUNDRED));
        assertEquals(1, bundle.countOf(Denomination.ONE_HUNDRED));
        assertEquals(4, bundle.totalCount());
        assertEquals(13100, atm.getBalance());
    }

    @Test
    void withdrawShouldFailWhenAmountCannotBeDispensed() {
        long balanceBefore = atm.getBalance();

        assertThrows(CannotDispenseException.class, () -> atm.withdraw(30));
        assertEquals(balanceBefore, atm.getBalance());
    }

    @Test
    void withdrawShouldFailWhenAmountExceedsBalance() {
        assertThrows(CannotDispenseException.class, () -> atm.withdraw(1_000_000));
    }

    @Test
    void depositShouldIncreaseBalance() {
        long balanceBefore = atm.getBalance();

        atm.deposit(Denomination.TWO_HUNDRED, 3);

        assertEquals(balanceBefore + 600, atm.getBalance());
    }

    @Test
    void depositShouldRejectUnknownDenomination() {
        Atm limitedAtm = new DefaultAtm(
                List.of(new CassetteCell(Denomination.ONE_HUNDRED)),
                new GreedyWithdrawalStrategy()
        );

        assertThrows(IllegalArgumentException.class,
                () -> limitedAtm.deposit(Denomination.FIFTY, 1));
    }

    @Test
    void withdrawShouldRejectNonPositiveAmount() {
        assertThrows(IllegalArgumentException.class, () -> atm.withdraw(0));
        assertThrows(IllegalArgumentException.class, () -> atm.withdraw(-100));
    }
}
