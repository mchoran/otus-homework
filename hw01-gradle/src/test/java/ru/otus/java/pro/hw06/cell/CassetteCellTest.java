package ru.otus.java.pro.hw06.cell;

import org.junit.jupiter.api.Test;
import ru.otus.java.pro.hw06.domain.Denomination;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CassetteCellTest {

    @Test
    void putAndTakeShouldUpdateCountAndBalance() {
        BanknoteCell cell = new CassetteCell(Denomination.ONE_HUNDRED);

        cell.put(5);
        assertEquals(5, cell.count());
        assertEquals(500, cell.balance());

        cell.take(2);
        assertEquals(3, cell.count());
        assertEquals(300, cell.balance());
    }

    @Test
    void takeShouldFailWhenNotEnoughBanknotes() {
        BanknoteCell cell = new CassetteCell(Denomination.FIFTY);
        cell.put(1);

        assertThrows(IllegalStateException.class, () -> cell.take(2));
        assertEquals(1, cell.count());
    }

    @Test
    void putShouldRejectNonPositiveCount() {
        BanknoteCell cell = new CassetteCell(Denomination.TEN);

        assertThrows(IllegalArgumentException.class, () -> cell.put(0));
        assertThrows(IllegalArgumentException.class, () -> cell.put(-1));
    }
}
