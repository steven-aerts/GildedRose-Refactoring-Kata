package com.gildedrose;

import java.util.List;

/**
 * Maps item names to their {@link Category}.
 *
 * <p>Like the original code, a name belongs to a category only when it equals the full item name.
 * The empty keyword is the catch-all for normal items and must stay last.
 */
final class Catalog {

    record Rule(String keyword, Category category) {

        /** The catch-all matches every name, the others only their exact item name. */
        boolean matches(String name) {
            return keyword.isEmpty() || keyword.equals(name);
        }
    }

    static final List<Rule> RULES = List.of(
        new Rule("Sulfuras, Hand of Ragnaros", new Category.Legendary()),
        new Rule("Backstage passes to a TAFKAL80ETC concert", new Category.EventTicket()),
        new Rule("Aged Brie", new Category.Linear(+1)),
        new Rule("Conjured Mana Cake", new Category.Linear(-2)),
        new Rule("", new Category.Linear(-1)));

    private Catalog() {}

    static Category categorize(String name) {
        return RULES.stream()
            .filter(rule -> rule.matches(name))
            .map(Rule::category)
            .findFirst()
            .orElseThrow();
    }
}
