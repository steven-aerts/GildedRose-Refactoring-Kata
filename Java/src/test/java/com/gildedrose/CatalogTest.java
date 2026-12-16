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

    @ParameterizedTest(name = "\"{0}\"")
    @ValueSource(strings = {
        "Aged Brie",                // the legacy name
        "aged brie",                // the requirements also write it lower case
        "AGED BRIE",
        "  Aged Brie  ",            // surrounding whitespace is ignored
        "Aged Brie Deluxe",         // keyword followed by more words, like the other categories
    })
    void agedBrie(String name) {
        assertEquals(AGED_BRIE, Catalog.categorize(name));
    }

    @ParameterizedTest(name = "\"{0}\"")
    @ValueSource(strings = { "Sulfuras, Hand of Ragnaros", "sulfuras, hand of ragnaros", "Sulfuras" })
    void sulfuras(String name) {
        assertEquals(LEGENDARY, Catalog.categorize(name));
    }

    @ParameterizedTest(name = "\"{0}\"")
    @ValueSource(strings = { "Backstage passes to a TAFKAL80ETC concert", "backstage passes to a Metallica concert" })
    void backstagePasses(String name) {
        assertEquals(BACKSTAGE_PASS, Catalog.categorize(name));
    }

    @ParameterizedTest(name = "\"{0}\"")
    @ValueSource(strings = { "Conjured Mana Cake", "conjured items", "Conjured Aged Brie" })
    void conjured(String name) {
        assertEquals(CONJURED, Catalog.categorize(name));
    }

    @Test
    void unknownNameFallsBackToNormal() {
        String randomName = UUID.randomUUID().toString();
        assertEquals(NORMAL, Catalog.categorize(randomName), randomName);
    }

    @ParameterizedTest(name = "\"{0}\" is normal")
    @ValueSource(strings = {
        "",
        "   ",
        "+5 Dexterity Vest",
        "Elixir of the Mongoose",
        "Not Sulfuras",             // keyword must come first
        "Cheap Backstage passes",
        "Unconjured Mana Cake",
        "Mana Cake (Conjured)",
        "Sulfurasx",                // keyword must be whole word(s)
        "Conjuredness",
        "Aged Briefcase",
        "Backstage pass",           // no guessing at spelling variants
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
