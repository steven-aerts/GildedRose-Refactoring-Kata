package com.gildedrose;

import java.util.Objects;

/**
 * An immutable snapshot of an {@link Item} together with its {@link Category}.
 * {@link Item} belongs to the goblin and must not change, so this is the value we compute.
 */
record Stock(int sellInDays, int quality, Category category) {

    static final int MIN_QUALITY = 0;
    static final int MAX_QUALITY = 50;

    Stock {
        Objects.requireNonNull(category, "category");
    }

    static Stock of(Item item) {
        return new Stock(item.sellIn, item.quality, Catalog.categorize(item.name));
    }

    /** Writes this snapshot back into the goblin's (mutable) item. */
    void applyTo(Item item) {
        item.sellIn = sellInDays;
        item.quality = quality;
    }

    boolean expired() {
        return sellInDays < 0;
    }

    Stock withSellInDays(int sellInDays) {
        return new Stock(sellInDays, quality, category);
    }

    Stock withQuality(int quality) {
        return new Stock(sellInDays, quality, category);
    }

    /** One day closer to (or further past) the sell-by date. */
    Stock nextDay() {
        return withSellInDays(sellInDays - 1);
    }

    /**
     * Moves quality by {@code delta} (negative degrades, positive improves), twice as fast once past
     * the sell-by date, staying within {@code [MIN_QUALITY, MAX_QUALITY]}.
     * A quality already out of bounds is never pushed further out.
     */
    Stock changedBy(int delta) {
        int change = expired() ? 2 * delta : delta;
        return withQuality(Math.clamp(quality + change,
            Math.min(quality, MIN_QUALITY),
            Math.max(quality, MAX_QUALITY)));
    }

    Stock worthless() {
        return withQuality(MIN_QUALITY);
    }
}

