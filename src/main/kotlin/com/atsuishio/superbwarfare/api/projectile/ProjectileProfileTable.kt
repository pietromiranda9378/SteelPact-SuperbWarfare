package com.atsuishio.superbwarfare.api.projectile

import com.atsuishio.superbwarfare.network.message.receive.ProjectileProfileTableMessage
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap
import it.unimi.dsi.fastutil.ints.IntOpenHashSet
import java.util.Collections
import java.util.HashMap
import java.util.WeakHashMap
import java.util.concurrent.atomic.AtomicInteger
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.Tag
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerPlayer
import net.minecraft.server.network.ServerGamePacketListenerImpl
import net.minecraft.world.entity.Entity
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.client.event.ClientPlayerNetworkEvent.LoggingOut
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber

object ProjectileProfileTable {
    private val handles: MutableMap<ResolvedProjectileProfile, Int> = Collections.synchronizedMap(WeakHashMap())
    private val byContent = HashMap<CompoundTag, Int>()
    private val snapshots = Int2ObjectOpenHashMap<CompoundTag>()
    private val nextHandle = AtomicInteger(1)
    private const val MAX_CONTENTS: Int = 65536
    private val sent: MutableMap<ServerGamePacketListenerImpl, IntOpenHashSet> = Collections.synchronizedMap(WeakHashMap())
    private val received = Int2ObjectOpenHashMap<ResolvedProjectileProfile>()

    @JvmStatic
    fun handleOf(profile: ResolvedProjectileProfile): Int {
        return handles.getOrPut(profile) {
            val snapshot = ProjectileProfiles.presentationSnapshot(profile)
            synchronized(byContent) {
                if (byContent.size >= MAX_CONTENTS) {
                    byContent.clear()
                    snapshots.clear()
                }
                byContent.getOrPut(snapshot) {
                    nextHandle.getAndIncrement().also { handle ->
                        snapshots.put(handle, snapshot)
                    }
                }
            }
        }
    }

    private fun snapshotOf(handle: Int): CompoundTag? {
        synchronized(byContent) {
            return snapshots.get(handle)
        }
    }

    @JvmStatic
    fun ensureSent(player: ServerPlayer, entity: Entity) {
        val profiled = entity as? ProfiledProjectile ?: return
        val profile = profiled.resolvedProjectileProfile ?: return
        val handle = handleOf(profile)
        val connectionSent = synchronized(sent) {
            sent.getOrPut(player.connection) { IntOpenHashSet() }
        }
        if (!connectionSent.add(handle)) return
        val snapshot = snapshotOf(handle) ?: ProjectileProfiles.presentationSnapshot(profile)
        MinecraftUtil.sendPacketTo(player, ProjectileProfileTableMessage(handle, snapshot))
    }

    @JvmStatic
    fun receive(handle: Int, snapshot: Tag) {
        val tag = snapshot as? CompoundTag ?: return
        val id = ResourceLocation.tryParse(tag.getString("Id")) ?: return
        val profile = ProjectileProfiles.readPresentationSnapshot(tag, id) ?: return
        received.put(handle, profile)
    }

    @JvmStatic
    fun received(handle: Int): ResolvedProjectileProfile? {
        return if (handle > 0) received.get(handle) else null
    }

    @EventBusSubscriber(value = [Dist.CLIENT], modid = "superbwarfare")
    object ClientLifecycle {
        @SubscribeEvent
        fun logout(event: LoggingOut) {
            received.clear()
        }
    }
}
