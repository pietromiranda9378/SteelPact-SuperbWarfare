package com.atsuishio.superbwarfare.compat.patchouli

import com.atsuishio.superbwarfare.Mod
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.item.ItemStack
import net.minecraftforge.event.entity.player.AdvancementEvent
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.ModList
import net.minecraftforge.fml.common.Mod as FmlMod
import net.minecraftforge.registries.ForgeRegistries

@FmlMod.EventBusSubscriber(modid = Mod.MODID)
object PatchouliManual {

    const val PATCHOULI = "patchouli"
    const val GUIDE_BOOK = "patchouli:guide_book"
    const val BOOK_TAG = "patchouli:book"
    const val BOOK_ID = "superbwarfare:superb_warfare_manual"
    const val ROOT_ADVANCEMENT = "superbwarfare:main/root"

    @Volatile
    private var toldAbsent = false

    @SubscribeEvent
    fun earned(event: AdvancementEvent.AdvancementEarnEvent) {
        if (event.advancement.id.toString() != ROOT_ADVANCEMENT) return
        if (!ModList.get().isLoaded(PATCHOULI)) {
            if (!toldAbsent) {
                toldAbsent = true
                Mod.LOGGER.info("Patchouli is not installed: the Superb Warfare manual (a Patchouli book) is not given")
            }
            return
        }

        val id = ResourceLocation(GUIDE_BOOK)
        val item = ForgeRegistries.ITEMS.getValue(id)
        check(ForgeRegistries.ITEMS.containsKey(id) && item != null) {
            "Patchouli is loaded but patchouli:guide_book is not a registered item; the Superb Warfare manual cannot be given"
        }

        val book = ItemStack(item)
        book.orCreateTag.putString(BOOK_TAG, BOOK_ID)
        val player = event.entity
        if (!player.inventory.add(book) || !book.isEmpty) {
            player.drop(book, false)?.let {
                it.setNoPickUpDelay()
                it.setTarget(player.uuid)
            }
        }
        player.containerMenu.broadcastChanges()
    }
}
