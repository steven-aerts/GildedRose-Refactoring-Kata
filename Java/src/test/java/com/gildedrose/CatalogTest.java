package com.gildedrose;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CatalogTest {

    private static final Category NORMAL = new Category.Linear(-1);
    private static final Category AGED_BRIE = new Category.Linear(+1);
    private static final Category CONJURED = new Category.Linear(-2);
    private static final Category LEGENDARY = new Category.Legendary();
    private static final Category BACKSTAGE_PASS = new Category.EventTicket();

    @Test
    void agedBrie() {
        assertEquals(AGED_BRIE, Catalog.categorize("Aged Brie"));
    }

    @Test
    void sulfuras() {
        assertEquals(LEGENDARY, Catalog.categorize("Sulfuras, Hand of Ragnaros"));
    }

    @Test
    void backstagePasses() {
        assertEquals(BACKSTAGE_PASS, Catalog.categorize("Backstage passes to a TAFKAL80ETC concert"));
    }

    @Test
    void conjured() {
        assertEquals(CONJURED, Catalog.categorize("Conjured Mana Cake"));
    }

    @Test
    void unknownNameFallsBackToNormal() {
        String randomName = UUID.randomUUID().toString();
        assertEquals(NORMAL, Catalog.categorize(randomName), randomName);
    }

    @ParameterizedTest(name = "\"{0}\" is normal")
    @ValueSource(strings = {
        "",
        "+5 Dexterity Vest",
        "Elixir of the Mongoose",
        "aged brie",                // like the original code: exact, case-sensitive full names
        "Sulfuras",
        "Backstage passes to a Metallica concert",
    })
    void everythingElseIsNormal(String name) {
        assertEquals(NORMAL, Catalog.categorize(name));
    }

    @Test
    void catchAllIsTheLastRule() {
        List<Catalog.Rule> rules = Catalog.RULES;
        assertEquals("", rules.getLast().keyword());
        assertEquals(NORMAL, rules.getLast().category());
    }

    @Test
    void specialKeywordsAreMutuallyExclusiveSoTheirOrderDoesNotMatter() {
        List<Catalog.Rule> special = Catalog.RULES.stream().filter(rule -> !rule.keyword().isEmpty()).toList();
        assertAll(special.stream().flatMap(a -> special.stream().filter(b -> a != b).map(b ->
            () -> assertFalse(b.matches(a.keyword()), "\"" + a.keyword() + "\" also matches keyword \"" + b.keyword() + "\""))));
    }

    @Test
    void everyKeywordMatchesItself() {
        assertAll(Catalog.RULES.stream().map(rule ->
            () -> assertTrue(rule.matches(rule.keyword()), rule.keyword())));
    }
}
