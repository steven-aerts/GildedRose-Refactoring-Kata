package com.gildedrose

import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers
import org.scalatest.prop.{TableDrivenPropertyChecks, TableFor4}

class GildedRoseTest extends AnyFlatSpec with Matchers with TableDrivenPropertyChecks {

  private val Brie      = "Aged Brie"
  private val Sulfuras  = "Sulfuras, Hand of Ragnaros"
  private val Backstage = "Backstage passes to a TAFKAL80ETC concert"

  private def updated(name: String, sellIn: Int, quality: Int): Item = {
    val item = Item(name, sellIn, quality)
    new GildedRose(Array(item)).updateQuality()
    item
  }

  private def agingOf(name: String, cases: TableFor4[Int, Int, Int, Int]): Unit =
    forAll(cases) { (sellIn, quality, expectedSellIn, expectedQuality) =>
      updated(name, sellIn, quality) shouldBe Item(name, expectedSellIn, expectedQuality)
    }

  private val header = ("sellIn", "quality", "expected sellIn", "expected quality")

  "A normal item" should "degrade by 1, twice as fast once expired, and never go negative" in {
    agingOf("+5 Dexterity Vest", Table(header,
      (10, 20,  9, 19), // degrades by 1
      ( 1, 20,  0, 19), // last day before the sell-by date
      ( 0, 20, -1, 18), // sell-by passed: degrades twice as fast
      (-5, 20, -6, 18),
      ( 5,  0,  4,  0), // never negative
      ( 0,  1, -1,  0), // never negative, even when degrading by 2
      ( 5, 60,  4, 59), // legacy: quality above 50 is not clamped, just degrades
      ( 5, -3,  4, -3), // legacy: invalid negative quality is left alone
    ))
  }

  "Aged Brie" should "improve by 1, twice as fast once expired, and never exceed 50" in {
    agingOf(Brie, Table(header,
      ( 2,  0,  1,  1), // improves by 1
      ( 0, 10, -1, 12), // improves twice as fast after the sell-by date
      ( 0, 49, -1, 50), // never above 50
      ( 5, 50,  4, 50),
      ( 5, 55,  4, 55), // legacy: already above 50 stays put
    ))
  }

  "Sulfuras" should "never change" in {
    agingOf(Sulfuras, Table(header,
      ( 0, 80,  0, 80),
      (-1, 80, -1, 80),
      (10, 80, 10, 80),
    ))
  }

  "Backstage passes" should "appreciate until the concert and be worthless afterwards" in {
    agingOf(Backstage, Table(header,
      (15, 20, 14, 21), // more than 10 days: +1
      (11, 20, 10, 21),
      (10, 20,  9, 22), // 10 days or less: +2
      ( 6, 20,  5, 22),
      ( 5, 20,  4, 23), // 5 days or less: +3
      ( 1, 20,  0, 23),
      ( 0, 20, -1,  0), // after the concert: worthless
      (-1, 20, -2,  0),
      (10, 49,  9, 50), // never above 50
      ( 5, 48,  4, 50),
      ( 5, 55,  4, 55), // legacy: already above 50 stays put
    ))
  }

  "A Conjured item" should "degrade twice as fast as a normal item" in {
    agingOf("Conjured Mana Cake", Table(header,
      ( 3, 6,  2, 4), // degrades by 2
      ( 0, 6, -1, 2), // ... and twice as fast again once expired
      ( 0, 3, -1, 0), // never negative
      ( 5, 1,  4, 0),
    ))
  }

  "GildedRose" should "update the goblin's items in place" in {
    val vest  = Item("+5 Dexterity Vest", 10, 20)
    val brie  = Item(Brie, 2, 0)
    val items = Array(vest, brie)
    val app   = new GildedRose(items)

    app.updateQuality()

    app.items should be theSameInstanceAs items
    app.items(0) should be theSameInstanceAs vest
    vest shouldBe Item("+5 Dexterity Vest", 9, 19)
    brie shouldBe Item(Brie, 1, 1)
  }

  it should "handle an empty inventory" in {
    val app = new GildedRose(Array.empty[Item])
    app.updateQuality()
    app.items shouldBe empty
  }
}
