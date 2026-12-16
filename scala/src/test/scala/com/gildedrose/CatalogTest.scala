package com.gildedrose

import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers
import org.scalatest.prop.TableDrivenPropertyChecks

import java.util.UUID

class CatalogTest extends AnyFlatSpec with Matchers with TableDrivenPropertyChecks {

  private val Normal        = Category.Linear(-1)
  private val AgedBrie      = Category.Linear(+1)
  private val Conjured      = Category.Linear(-2)
  private val Legendary     = Category.Legendary
  private val BackstagePass = Category.EventTicket

  "Catalog" should "categorize Aged Brie" in {
    forAll(Table("name",
      "Aged Brie",        // the legacy name
      "aged brie",        // the requirements also write it lower case
      "AGED BRIE",
      "  Aged Brie  ",    // surrounding whitespace is ignored
      "Aged Brie Deluxe", // keyword followed by more words, like the other categories
    )) { name =>
      Catalog.categorize(name) shouldBe AgedBrie
    }
  }

  it should "categorize Sulfuras" in {
    forAll(Table("name", "Sulfuras, Hand of Ragnaros", "sulfuras, hand of ragnaros", "Sulfuras")) { name =>
      Catalog.categorize(name) shouldBe Legendary
    }
  }

  it should "categorize Backstage passes" in {
    forAll(Table("name", "Backstage passes to a TAFKAL80ETC concert", "backstage passes to a Metallica concert")) { name =>
      Catalog.categorize(name) shouldBe BackstagePass
    }
  }

  it should "categorize Conjured items" in {
    forAll(Table("name", "Conjured Mana Cake", "conjured items", "Conjured Aged Brie")) { name =>
      Catalog.categorize(name) shouldBe Conjured
    }
  }

  it should "fall back to normal for an unknown name" in {
    val randomName = UUID.randomUUID().toString
    withClue(randomName) {
      Catalog.categorize(randomName) shouldBe Normal
    }
  }

  it should "treat everything else as normal" in {
    forAll(Table("name",
      "",
      "   ",
      "+5 Dexterity Vest",
      "Elixir of the Mongoose",
      "Not Sulfuras",           // keyword must come first
      "Cheap Backstage passes",
      "Unconjured Mana Cake",
      "Mana Cake (Conjured)",
      "Sulfurasx",              // keyword must be whole word(s)
      "Conjuredness",
      "Aged Briefcase",
      "Backstage pass",         // no guessing at spelling variants
    )) { name =>
      Catalog.categorize(name) shouldBe Normal
    }
  }

  it should "have the catch-all as last rule" in {
    Catalog.Rules.last shouldBe Catalog.Rule("", Normal)
  }

  it should "have mutually exclusive special keywords, so their order does not matter" in {
    val special = Catalog.Rules.filter(_.keyword.nonEmpty)
    for (a <- special; b <- special if a != b)
      withClue(s"\"${a.keyword}\" also matches keyword \"${b.keyword}\"") {
        b.matches(a.keyword) shouldBe false
      }
  }

  it should "match every keyword with itself" in {
    for (rule <- Catalog.Rules)
      withClue(rule.keyword) {
        rule.matches(rule.keyword) shouldBe true
      }
  }
}
