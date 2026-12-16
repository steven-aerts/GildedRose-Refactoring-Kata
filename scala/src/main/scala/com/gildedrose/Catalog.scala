package com.gildedrose

/** Maps item names to their [[Category]].
  *
  * The requirements refer to categories by a keyword ("Aged Brie", "Sulfuras", "Backstage passes",
  * "Conjured"), written in any case, while actual names start with it ("Sulfuras, Hand of Ragnaros").
  * So a name belongs to a category when, ignoring case and surrounding whitespace, it starts with the
  * keyword as whole word(s). The keywords are mutually exclusive; the empty keyword is the catch-all
  * for normal items and must stay last.
  */
private[gildedrose] object Catalog {

  final case class Rule(keyword: String, category: Category) {

    /** `name` starts with the keyword, ignoring case, and the keyword ends on a word boundary. */
    def matches(name: String): Boolean = {
      val end = keyword.length
      name.regionMatches(true, 0, keyword, 0, end) &&
      (end == 0 || end == name.length || !name.charAt(end).isLetterOrDigit)
    }
  }

  val Rules: List[Rule] = List(
    Rule("Sulfuras", Category.Legendary),
    Rule("Backstage passes", Category.EventTicket),
    Rule("Aged Brie", Category.Linear(+1)),
    Rule("Conjured", Category.Linear(-2)),
    Rule("", Category.Linear(-1))
  )

  def categorize(name: String): Category = {
    val normalized = name.strip
    Rules.find(_.matches(normalized)).get.category
  }
}
