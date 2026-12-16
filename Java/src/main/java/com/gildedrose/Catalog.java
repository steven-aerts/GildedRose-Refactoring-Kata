package com.gildedrose;

import java.util.List;

/**
 * Maps item names to their {@link Category}.
 *
 * <p>The requirements refer to categories by a keyword ("Aged Brie", "Sulfuras", "Backstage passes",
 * "Conjured"), written in any case, while actual names start with it ("Sulfuras, Hand of Ragnaros").
 * So a name belongs to a category when, ignoring case and surrounding whitespace, it starts with the
 * keyword as whole word(s). The keywords are mutually exclusive; the empty keyword is the catch-all
 * for normal items and must stay last.
 */
final class Catalog {

    record Rule(String keyword, Category category) {

        /** {@code name} starts with the keyword, ignoring case, and the keyword ends on a word boundary. */
        boolean matches(String name) {
            int end = keyword.length();
            return name.regionMatches(true, 0, keyword, 0, end)
                && (end == 0 || end == name.length() || !Character.isLetterOrDigit(name.charAt(end)));
        }
    }

    static final List<Rule> RULES = List.of(
        new Rule("Sulfuras", new Category.Legendary()),
        new Rule("Backstage passes", new Category.EventTicket()),
        new Rule("Aged Brie", new Category.Linear(+1)),
        new Rule("Conjured", new Category.Linear(-2)),
        new Rule("", new Category.Linear(-1)));

    private Catalog() {}

    static Category categorize(String name) {
        String normalized = name.strip();
        return RULES.stream()
            .filter(rule -> rule.matches(normalized))
            .map(Rule::category)
            .findFirst()
            .orElseThrow();
    }
}
