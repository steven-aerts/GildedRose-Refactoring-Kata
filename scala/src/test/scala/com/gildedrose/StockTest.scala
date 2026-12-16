package com.gildedrose

import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers
import org.scalatest.prop.TableDrivenPropertyChecks

class StockTest extends AnyFlatSpec with Matchers with TableDrivenPropertyChecks {

  private def stock(sellInDays: Int, quality: Int) = Stock(sellInDays, quality, Category.Linear(-1))

  "Stock" should "snapshot an item with its category" in {
    Stock.of(Item("Aged Brie", 2, 0)) shouldBe Stock(2, 0, Category.Linear(+1))
  }

  it should "apply back onto the item" in {
    val item = Item("thing", 3, 9)
    Stock.of(item).nextDay.changedBy(-2).applyTo(item)
    item shouldBe Item("thing", 2, 7)
  }

  it should "only move sellInDays on nextDay" in {
    stock(0, 7).nextDay shouldBe stock(-1, 7)
  }

  it should "keep the category when changed" in {
    val category = Category.Linear(-2)
    Stock(3, 6, category).nextDay.changedBy(-5) shouldBe Stock(2, 1, category)
  }

  it should "be expired once sellInDays is negative" in {
    stock(0, 10).expired shouldBe false
    stock(-1, 10).expired shouldBe true
  }

  it should "stay within bounds when changed" in {
    forAll(Table(("quality", "delta", "expected"),
      (10, +3, 13),
      (49, +3, 50), // capped at 50
      (50, +1, 50),
      (10, -3,  7),
      ( 1, -4,  0), // floored at 0
      ( 0, -1,  0),
      (55, +1, 55), // already above the cap: not pushed further out
      (60, -1, 59), // ... but may move back towards the bounds
      (-3, -1, -3), // already below the floor: not pushed further out
      (-3, +1, -2),
    )) { (quality, delta, expected) =>
      stock(5, quality).changedBy(delta) shouldBe stock(5, expected)
    }
  }

  it should "change twice as fast once expired" in {
    forAll(Table(("sellInDays", "quality", "delta", "expected"),
      ( 0, 10, -1,  9), // last day: normal speed
      (-1, 10, -1,  8), // expired: twice as fast
      (-1, 10, +1, 12),
      (-1,  1, -1,  0), // doubled, still floored at 0
      (-1, 49, +1, 50), // doubled, still capped at 50
    )) { (sellInDays, quality, delta, expected) =>
      stock(sellInDays, quality).changedBy(delta) shouldBe stock(sellInDays, expected)
    }
  }

  it should "keep sellInDays when worthless" in {
    stock(-1, 42).worthless shouldBe stock(-1, 0)
  }
}
