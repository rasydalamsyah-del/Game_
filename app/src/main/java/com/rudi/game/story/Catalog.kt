package com.rudi.game.story

/** Items and shops of the town. Filled in by the shops part; kept apart from Content so parts don't collide. */
object Catalog {
    val items: List<Item> = emptyList()
    val shops: List<Shop> = emptyList()
    fun item(id: String): Item? = items.firstOrNull { it.id == id }
    fun shop(id: String): Shop? = shops.firstOrNull { it.id == id }
}
