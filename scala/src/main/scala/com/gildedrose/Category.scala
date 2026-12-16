package com.gildedrose

/** The kind of goods an item is: immutable data, each case carrying the parameters of its
  * aging rule, together with how one day passes for it.
  */
private[gildedrose] enum Category {

  /** Quality changes by `dailyChange` per day (negative degrades), twice as fast once expired. */
  case Linear(dailyChange: Int)

  /** Never has to be sold and never changes. */
  case Legendary

  /** Gains value as the event approaches and becomes worthless once it is over. */
  case EventTicket

  def age(today: Stock): Stock = {
    val tomorrow = today.nextDay
    this match {
      case Legendary           => today
      case Linear(dailyChange) => tomorrow.changedBy(dailyChange)
      case EventTicket         =>
        tomorrow.sellInDays match {
          case days if days < 0  => tomorrow.worthless // the concert is over
          case days if days < 5  => tomorrow.changedBy(3)
          case days if days < 10 => tomorrow.changedBy(2)
          case _                 => tomorrow.changedBy(1)
        }
    }
  }
}
