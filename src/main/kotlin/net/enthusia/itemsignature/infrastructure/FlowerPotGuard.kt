package net.enthusia.itemsignature.infrastructure

import io.papermc.paper.event.player.PlayerFlowerPotManipulateEvent
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener

/** Vanilla remembers only the plant type. A later drop cannot reconstruct a signed stack. */
internal class FlowerPotGuard(private val warn: (Player) -> Unit) : Listener {
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    fun onPot(event: PlayerFlowerPotManipulateEvent) {
        if (!event.isPlacing || !event.item.hasItemMeta()) return
        val meta = event.item.itemMeta ?: return
        if (!ItemData.hasSignatureData(meta)) return

        // Cancel before messaging. Paper keeps the original stack in the correct hand.
        event.isCancelled = true
        warn(event.player)
    }
}
