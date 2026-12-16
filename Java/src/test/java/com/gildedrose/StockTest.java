package com.gildedrose;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StockTest {

    private static Stock stock(int sellInDays, int quality) {
        return new Stock(sellInDays, quality, new Category.Linear(-1));
    }

    @Test
    void snapshotsAnItemWithItsCategory() {
        assertEquals(new Stock(2, 0, new Category.Linear(+1)), Stock.of(new Item("Aged Brie", 2, 0)));
    }

    @Test
    void appliesBackOntoTheItem() {
        Item item = new Item("thing", 3, 9);
        Stock.of(item).nextDay().changedBy(-2).applyTo(item);
        assertEquals("thing, 2, 7", item.toString());
    }

    @Test
    void requiresACategory() {
        assertThrows(NullPointerException.class, () -> new Stock(1, 1, null));
    }

    @Test
    void nextDayOnlyMovesSellInDays() {
        assertEquals(stock(-1, 7), stock(0, 7).nextDay());
    }

    @Test
    void withersKeepTheCategory() {
        Category category = new Category.Linear(-2);
        assertEquals(new Stock(2, 1, category), new Stock(3, 6, category).nextDay().changedBy(-5));
    }

    @Test
    void expiredOnceSellInDaysIsNegative() {
        assertFalse(stock(0, 10).expired());
        assertTrue(stock(-1, 10).expired());
    }

    @ParameterizedTest(name = "{0} {1} -> {2}")
    @CsvSource({
        "10, +3, 13",
        "49, +3, 50", // capped at 50
        "50, +1, 50",
        "10, -3,  7",
        " 1, -4,  0", // floored at 0
        " 0, -1,  0",
        "55, +1, 55", // already above the cap: not pushed further out
        "60, -1, 59", // ... but may move back towards the bounds
        "-3, -1, -3", // already below the floor: not pushed further out
        "-3, +1, -2",
    })
    void changedByStaysWithinBounds(int quality, int delta, int expected) {
        assertEquals(stock(5, expected), stock(5, quality).changedBy(delta));
    }

    @ParameterizedTest(name = "sellInDays {0}: {1} {2} -> {3}")
    @CsvSource({
        " 0, 10, -1,  9", // last day: normal speed
        "-1, 10, -1,  8", // expired: twice as fast
        "-1, 10, +1, 12",
        "-1,  1, -1,  0", // doubled, still floored at 0
        "-1, 49, +1, 50", // doubled, still capped at 50
    })
    void changedByDoublesOnceExpired(int sellInDays, int quality, int delta, int expected) {
        assertEquals(stock(sellInDays, expected), stock(sellInDays, quality).changedBy(delta));
    }

    @Test
    void worthlessKeepsSellInDays() {
        assertEquals(stock(-1, 0), stock(-1, 42).worthless());
    }
}
