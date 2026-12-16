package com.gildedrose

/** An immutable snapshot of an [[Item]] together with its [[Category]].
  * [[Item]] belongs to the goblin and must not change, so this is the value we compute.
  */
private[gildedrose] final case class Stock(sellInDays: Int, quality: Int, category: Category) {
  import Stock.{MaxQuality, MinQuality}

  /** Writes this snapshot back into the goblin's (mutable) item. */
  def applyTo(item: Item): Unit = {
    item.sellIn = sellInDays
    item.quality = quality
  }

  def expired: Boolean = sellInDays < 0

  /** One day closer to (or further past) the sell-by date. */
  def nextDay: Stock = copy(sellInDays = sellInDays - 1)

  /** Moves quality by `delta` (negative degrades, positive improves), twice as fast once past
    * the sell-by date, staying within `[MinQuality, MaxQuality]`.
    * A quality already out of bounds is never pushed further out.
    */
  def changedBy(delta: Int): Stock = {
    val change = if (expired) 2 * delta else delta
    copy(quality = Math.clamp(quality + change, math.min(quality, MinQuality), math.max(quality, MaxQuality)))
  }

  def worthless: Stock = copy(quality = MinQuality)
}

private[gildedrose] object Stock {
  private final val MinQuality = 0
  private final val MaxQuality = 50

  def of(item: Item): Stock = Stock(item.sellIn, item.quality, Catalog.categorize(item.name))
}
