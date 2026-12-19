package net.enthusia.itemsignature

import io.papermc.paper.event.player.PlayerFlowerPotManipulateEvent
import net.enthusia.itemsignature.infrastructure.*
import net.kyori.adventure.text.Component
import org.bukkit.GameMode
import org.bukkit.Material
import org.bukkit.inventory.ItemStack
import org.junit.jupiter.api.*
import org.junit.jupiter.api.Assertions.*
import org.mockbukkit.mockbukkit.MockBukkit
import org.mockbukkit.mockbukkit.ServerMock
import org.mockbukkit.mockbukkit.entity.PlayerMock

class FlowerPotTest {
    private lateinit var server: ServerMock
    private lateinit var plugin: ItemSignaturePlugin
    private lateinit var player: PlayerMock

    @BeforeEach fun setup() {
        server = MockBukkit.mock()
        plugin = MockBukkit.load(ItemSignaturePlugin::class.java)
        player = server.addPlayer("Gardener")
    }

    @AfterEach fun close() { MockBukkit.unmock() }

    private fun signed(material: Material = Material.POPPY): ItemStack {
        val item = ItemStack(material)
        item.editMeta {
            it.displayName(Component.text("Keepsake"))
            it.lore(listOf(Component.text("From the winter garden")))
            it.persistentDataContainer.set(org.bukkit.NamespacedKey("garden", "origin"), org.bukkit.persistence.PersistentDataType.STRING, "keep")
        }
        plugin.service.sign(player, item, emptyList())
        return item
    }

    private fun attempt(item: ItemStack, placing: Boolean = true, cancelled: Boolean = false): Boolean {
        val pot = player.world.getBlockAt(1, 64, 1)
        pot.type = if (placing) Material.FLOWER_POT else Material.POTTED_POPPY
        val snapshot = item.clone()
        val event = PlayerFlowerPotManipulateEvent(player, pot, item, placing)
        event.isCancelled = cancelled
        server.pluginManager.callEvent(event)
        assertEquals(snapshot, item)
        assertEquals(if (placing) Material.FLOWER_POT else Material.POTTED_POPPY, pot.type)
        return event.isCancelled
    }

    @Test fun `signed plant is protected without consuming or duplicating it`() {
        val item = signed()
        player.inventory.setItemInOffHand(item.clone())
        assertTrue(attempt(item))
        assertEquals(item, player.inventory.itemInOffHand)
        assertTrue(player.inventory.itemInMainHand.type.isAir)
        assertTrue(player.nextMessage()!!.contains("signature"))
        assertNull(player.nextMessage())
    }

    @Test fun `unsigned items and removals still use vanilla handling`() {
        val plain = ItemStack(Material.POPPY)
        assertFalse(attempt(plain))
        plain.editMeta { it.lore(listOf(Component.text("Signed by Gardener"))) }
        assertFalse(attempt(plain))
        assertFalse(attempt(signed(), placing = false))
        assertNull(player.nextMessage())
    }

    @Test fun `existing protection denial remains silent`() {
        assertTrue(attempt(signed(), cancelled = true))
        assertNull(player.nextMessage())
    }

    @Test fun `do not discard partial or mistyped signature data`() {
        for (field in listOf("signer_uuid", "signer_name", "signed_at", "signature")) {
            val item = ItemStack(Material.BAMBOO, 2)
            item.editMeta { ItemData.set(it, field, "damaged") }
            assertTrue(attempt(item), field)
        }
    }

    @Test fun `not tied to specific materials modes or the held slot`() {
        player.gameMode = GameMode.CREATIVE
        assertTrue(attempt(signed(Material.OAK_SAPLING)))
        player.inventory.setItemInMainHand(signed())
        assertFalse(attempt(ItemStack(Material.CACTUS)))
    }
}
