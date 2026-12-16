package com.gildedrose

class GildedRose(val items: Array[Item]) {

  /** Computes tomorrow's state as immutable data, then writes it back into the goblin's items
    * (in place, so anyone holding a reference to an item sees the update).
    */
  def updateQuality(): Unit =
    items.foreach { item =>
      val today = Stock.of(item)
      today.category.age(today).applyTo(item)
    }
}
