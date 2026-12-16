package com.gildedrose

/** Maps item names to their [[Category]].
  *
  * Like the original code, a name belongs to a category only when it equals the full item name.
  * The empty keyword is the catch-all for normal items and must stay last.
  */
private[gildedrose] object Catalog {

  final case class Rule(keyword: String, category: Category) {

    /** The catch-all matches every name, the others only their exact item name. */
    def matches(name: String): Boolean = keyword.isEmpty || keyword == name
  }

  val Rules: List[Rule] = List(
    Rule("Sulfuras, Hand of Ragnaros", Category.Legendary),
    Rule("Backstage passes to a TAFKAL80ETC concert", Category.EventTicket),
    Rule("Aged Brie", Category.Linear(+1)),
    Rule("Conjured Mana Cake", Category.Linear(-2)),
    Rule("", Category.Linear(-1))
  )

  def categorize(name: String): Category = Rules.find(_.matches(name)).get.category
}
