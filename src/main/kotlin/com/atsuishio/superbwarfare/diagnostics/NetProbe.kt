package com.atsuishio.superbwarfare.diagnostics

import io.netty.buffer.ByteBuf
import io.netty.channel.Channel
import io.netty.channel.ChannelHandler.Sharable
import io.netty.channel.ChannelHandlerContext
import io.netty.channel.ChannelInboundHandlerAdapter
import net.minecraft.network.ConnectionProtocol
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.network.protocol.PacketFlow
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.LongAdder

object NetProbe {
    private const val WIRE: String = "sbw_netprobe_wire"
    private const val PACKETS: String = "sbw_netprobe_packets"
    private val wire = LongAdder()
    private val bytes = ConcurrentHashMap<String, LongAdder>()
    private val counts = ConcurrentHashMap<String, LongAdder>()
    private var channel: Channel? = null

    private val names: Map<Int, String> by lazy {
        runCatching {
            ConnectionProtocol.PLAY.getPacketsByIds(PacketFlow.CLIENTBOUND)
                .int2ObjectEntrySet()
                .associate { it.intKey to it.value.simpleName }
        }.getOrElse { emptyMap() }
    }

    private fun classify(frame: ByteBuf) {
        val view = FriendlyByteBuf(frame.duplicate())
        val id = view.readVarInt()
        var key = names[id] ?: "id$id"
        if (key == "ClientboundCustomPayloadPacket") {
            val channel = view.readResourceLocation()
            key = if (view.isReadable) "$channel#${view.readUnsignedByte()}" else channel.toString()
        }
        bytes.computeIfAbsent(key) { LongAdder() }.add(frame.readableBytes().toLong())
        counts.computeIfAbsent(key) { LongAdder() }.increment()
    }

    fun start(target: Channel?) {
        stop()
        wire.reset()
        bytes.clear()
        counts.clear()
        if (target != null) {
            target.eventLoop().execute {
                val pipeline = target.pipeline()
                pipeline.addFirst(WIRE, Wire)
                val after = if (pipeline.get("decompress") != null) "decompress" else "splitter"
                if (pipeline.get(after) != null) {
                    pipeline.addAfter(after, PACKETS, Packets)
                }
            }
            channel = target
        }
    }

    fun stop() {
        val target = channel ?: return
        channel = null
        target.eventLoop().execute {
            val pipeline = target.pipeline()
            if (pipeline.get(WIRE) != null) {
                pipeline.remove(WIRE)
            }
            if (pipeline.get(PACKETS) != null) {
                pipeline.remove(PACKETS)
            }
        }
    }

    fun report(seconds: Double): Map<String, Any> {
        val s = seconds.coerceAtLeast(0.001)
        val packetTotal = bytes.values.sumOf { it.sum() }
        return linkedMapOf(
            "wireKBps" to wire.sum().toDouble() / 1024.0 / s,
            "decompressedKBps" to packetTotal.toDouble() / 1024.0 / s,
            "packetsPerSecond" to counts.values.sumOf { it.sum() }.toDouble() / s,
            "topByBytes" to bytes.entries
                .sortedByDescending { it.value.sum() }
                .take(20)
                .associate { entry ->
                    entry.key to linkedMapOf(
                        "KBps" to entry.value.sum().toDouble() / 1024.0 / s,
                        "perSecond" to (counts[entry.key]?.sum() ?: 0L).toDouble() / s
                    )
                }
        )
    }

    @Sharable
    private object Packets : ChannelInboundHandlerAdapter() {
        override fun channelRead(ctx: ChannelHandlerContext, msg: Any) {
            if (msg is ByteBuf && msg.isReadable) {
                runCatching { classify(msg) }
            }
            ctx.fireChannelRead(msg)
        }
    }

    @Sharable
    private object Wire : ChannelInboundHandlerAdapter() {
        override fun channelRead(ctx: ChannelHandlerContext, msg: Any) {
            if (msg is ByteBuf) {
                wire.add(msg.readableBytes().toLong())
            }
            ctx.fireChannelRead(msg)
        }
    }
}
