package com.gildedrose;

/**
 * The kind of goods an item is: immutable data, each variant carrying the parameters of its
 * aging rule, together with how one day passes for it.
 */
sealed interface Category {

    /** Quality changes by {@code dailyChange} per day (negative degrades), twice as fast once expired. */
    record Linear(int dailyChange) implements Category {}

    /** Never has to be sold and never changes. */
    record Legendary() implements Category {}

    /** Gains value as the event approaches and becomes worthless once it is over. */
    record EventTicket() implements Category {}

    default Stock age(Stock today) {
        Stock tomorrow = today.nextDay();
        return switch (this) {
            case Legendary()                                   -> today;
            case Linear(int dailyChange)                       -> tomorrow.changedBy(dailyChange);
            case EventTicket() when tomorrow.expired()         -> tomorrow.worthless(); // the concert is over
            case EventTicket() when tomorrow.sellInDays() < 5  -> tomorrow.changedBy(3);
            case EventTicket() when tomorrow.sellInDays() < 10 -> tomorrow.changedBy(2);
            case EventTicket()                                 -> tomorrow.changedBy(1);
        };
    }
}
