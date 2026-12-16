package com.gildedrose;

class GildedRose {
    Item[] items;

    public GildedRose(Item[] items) {
        this.items = items;
    }

    /**
     * Computes tomorrow's state as immutable data, then writes it back into the goblin's items
     * (in place, so anyone holding a reference to an item sees the update).
     */
    public void updateQuality() {
        for (Item item : items) {
            Stock today = Stock.of(item);
            today.category().age(today).applyTo(item);
        }
    }
}

