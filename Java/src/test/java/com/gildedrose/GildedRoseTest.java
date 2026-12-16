package com.gildedrose;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class GildedRoseTest {

    private static final String BRIE = "Aged Brie";
    private static final String SULFURAS = "Sulfuras, Hand of Ragnaros";
    private static final String BACKSTAGE = "Backstage passes to a TAFKAL80ETC concert";

    private static Item updated(String name, int sellIn, int quality) {
        Item item = new Item(name, sellIn, quality);
        new GildedRose(new Item[] { item }).updateQuality();
        return item;
    }

    private static void assertAged(String name, int sellIn, int quality, int expectedSellIn, int expectedQuality) {
        Item item = updated(name, sellIn, quality);
        assertAll(
            () -> assertEquals(name, item.name, "name"),
            () -> assertEquals(expectedSellIn, item.sellIn, "sellIn"),
            () -> assertEquals(expectedQuality, item.quality, "quality"));
    }

    @Nested
    @DisplayName("normal items")
    class Normal {
        @ParameterizedTest(name = "({0}, {1}) -> ({2}, {3})")
        @CsvSource({
            "10, 20,  9, 19", // degrades by 1
            " 1, 20,  0, 19", // last day before the sell-by date
            " 0, 20, -1, 18", // sell-by passed: degrades twice as fast
            "-5, 20, -6, 18",
            " 5,  0,  4,  0", // never negative
            " 0,  1, -1,  0", // never negative, even when degrading by 2
            " 5, 60,  4, 59", // legacy: quality above 50 is not clamped, just degrades
            " 5, -3,  4, -3", // legacy: invalid negative quality is left alone
        })
        void degrade(int sellIn, int quality, int expectedSellIn, int expectedQuality) {
            assertAged("+5 Dexterity Vest", sellIn, quality, expectedSellIn, expectedQuality);
        }
    }

    @Nested
    @DisplayName("Aged Brie")
    class AgedBrie {
        @ParameterizedTest(name = "({0}, {1}) -> ({2}, {3})")
        @CsvSource({
            " 2,  0,  1,  1", // improves by 1
            " 0, 10, -1, 12", // improves twice as fast after the sell-by date
            " 0, 49, -1, 50", // never above 50
            " 5, 50,  4, 50",
            " 5, 55,  4, 55", // legacy: already above 50 stays put
        })
        void improves(int sellIn, int quality, int expectedSellIn, int expectedQuality) {
            assertAged(BRIE, sellIn, quality, expectedSellIn, expectedQuality);
        }
    }

    @Nested
    @DisplayName("Sulfuras")
    class Sulfuras {
        @ParameterizedTest(name = "({0}, {1}) never changes")
        @CsvSource({ "0, 80", "-1, 80", "10, 80" })
        void neverChanges(int sellIn, int quality) {
            assertAged(SULFURAS, sellIn, quality, sellIn, quality);
        }
    }

    @Nested
    @DisplayName("Backstage passes")
    class BackstagePasses {
        @ParameterizedTest(name = "({0}, {1}) -> ({2}, {3})")
        @CsvSource({
            "15, 20, 14, 21", // more than 10 days: +1
            "11, 20, 10, 21",
            "10, 20,  9, 22", // 10 days or less: +2
            " 6, 20,  5, 22",
            " 5, 20,  4, 23", // 5 days or less: +3
            " 1, 20,  0, 23",
            " 0, 20, -1,  0", // after the concert: worthless
            "-1, 20, -2,  0",
            "10, 49,  9, 50", // never above 50
            " 5, 48,  4, 50",
            " 5, 55,  4, 55", // legacy: already above 50 stays put
        })
        void appreciateUntilTheConcert(int sellIn, int quality, int expectedSellIn, int expectedQuality) {
            assertAged(BACKSTAGE, sellIn, quality, expectedSellIn, expectedQuality);
        }
    }

    @Nested
    @DisplayName("Conjured items")
    class Conjured {
        @ParameterizedTest(name = "({0}, {1}) -> ({2}, {3})")
        @CsvSource({
            " 3, 6,  2, 4", // degrade twice as fast as normal items
            " 0, 6, -1, 2", // ... and twice as fast again once expired
            " 0, 3, -1, 0", // never negative
            " 5, 1,  4, 0",
        })
        void degradeTwiceAsFast(int sellIn, int quality, int expectedSellIn, int expectedQuality) {
            assertAged("Conjured Mana Cake", sellIn, quality, expectedSellIn, expectedQuality);
        }
    }

    @Test
    void updatesTheGoblinsItemsInPlace() {
        Item vest = new Item("+5 Dexterity Vest", 10, 20);
        Item brie = new Item(BRIE, 2, 0);
        Item[] items = { vest, brie };
        GildedRose app = new GildedRose(items);

        app.updateQuality();

        assertSame(items, app.items);
        assertSame(vest, app.items[0]);
        assertEquals("+5 Dexterity Vest, 9, 19", vest.toString());
        assertEquals("Aged Brie, 1, 1", brie.toString());
    }

    @Test
    void handlesAnEmptyInventory() {
        GildedRose app = new GildedRose(new Item[0]);
        app.updateQuality();
        assertEquals(0, app.items.length);
    }
}
