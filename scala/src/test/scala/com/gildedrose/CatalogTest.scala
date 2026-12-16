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
    Catalog.categorize("Aged Brie") shouldBe AgedBrie
  }

  it should "categorize Sulfuras" in {
    Catalog.categorize("Sulfuras, Hand of Ragnaros") shouldBe Legendary
  }

  it should "categorize Backstage passes" in {
    Catalog.categorize("Backstage passes to a TAFKAL80ETC concert") shouldBe BackstagePass
  }

  it should "categorize Conjured items" in {
    Catalog.categorize("Conjured Mana Cake") shouldBe Conjured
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
      "+5 Dexterity Vest",
      "Elixir of the Mongoose",
      "aged brie",  // like the original code: exact, case-sensitive full names
      "Sulfuras",
      "Backstage passes to a Metallica concert",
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
