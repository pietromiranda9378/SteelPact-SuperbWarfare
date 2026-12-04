package com.atsuishio.superbwarfare.client.particle

import com.atsuishio.superbwarfare.init.ModParticleTypes
import com.mojang.datafixers.kinds.App
import com.mojang.datafixers.kinds.Applicative
import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import com.mojang.serialization.codecs.RecordCodecBuilder.Instance
import net.minecraft.commands.arguments.blocks.BlockStateParser
import net.minecraft.core.IdMap
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.particles.ParticleType
import net.minecraft.core.particles.ParticleOptions.Deserializer
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.Vec3
import net.minecraftforge.registries.ForgeRegistries

public class ImpactDebrisOption(state: BlockState, nx: Float, ny: Float, nz: Float, speed: Float) : ParticleOptions {
   public final val state: BlockState
   public final val nx: Float
   public final val ny: Float
   public final val nz: Float
   public final val speed: Float

   init {
      this.state = state
      this.nx = nx
      this.ny = ny
      this.nz = nz
      this.speed = speed
   }

   public constructor(state: BlockState, normal: Vec3, speed: Double) : this(state, normal.x.toFloat(), normal.y.toFloat(), normal.z.toFloat(), speed.toFloat())
   public open fun getType(): ParticleType<*> {
      val var10000: Any = ModParticleTypes.IMPACT_DEBRIS.get()
      return var10000 as ParticleType<?>
   }

   public open fun writeToNetwork(buffer: FriendlyByteBuf) {
      buffer.writeId(Block.BLOCK_STATE_REGISTRY as IdMap, this.state)
      buffer.writeFloat(this.nx)
      buffer.writeFloat(this.ny)
      buffer.writeFloat(this.nz)
      buffer.writeFloat(this.speed)
   }

   public open fun writeToString(): String {
      return "${ForgeRegistries.PARTICLE_TYPES.getKey(this.getType())} ${BlockStateParser.serialize(this.state)} ${this.nx} ${this.ny} ${this.nz} ${this.speed}"
   }

   @JvmStatic
   fun `CODEC$lambda$5$lambda$0`(it: ImpactDebrisOption): BlockState {
      return it.state
   }

   @JvmStatic
   fun `CODEC$lambda$5$lambda$1`(it: ImpactDebrisOption): java.lang.Float {
      return it.nx
   }

   @JvmStatic
   fun `CODEC$lambda$5$lambda$2`(it: ImpactDebrisOption): java.lang.Float {
      return it.ny
   }

   @JvmStatic
   fun `CODEC$lambda$5$lambda$3`(it: ImpactDebrisOption): java.lang.Float {
      return it.nz
   }

   @JvmStatic
   fun `CODEC$lambda$5$lambda$4`(it: ImpactDebrisOption): java.lang.Float {
      return it.speed
   }

   @JvmStatic
   fun `CODEC$lambda$5`(builder: Instance): App {
      return builder.group(
            BlockState.CODEC.fieldOf("state").forGetter(ImpactDebrisOption::CODEC$lambda$5$lambda$0) as App,
            Codec.FLOAT.fieldOf("nx").forGetter(ImpactDebrisOption::CODEC$lambda$5$lambda$1) as App,
            Codec.FLOAT.fieldOf("ny").forGetter(ImpactDebrisOption::CODEC$lambda$5$lambda$2) as App,
            Codec.FLOAT.fieldOf("nz").forGetter(ImpactDebrisOption::CODEC$lambda$5$lambda$3) as App,
            Codec.FLOAT.fieldOf("speed").forGetter(ImpactDebrisOption::CODEC$lambda$5$lambda$4) as App
         )
         .apply(builder as Applicative, ImpactDebrisOption::new)
   }

   @JvmStatic
   fun {
      val var10000: Codec = RecordCodecBuilder.create(ImpactDebrisOption::CODEC$lambda$5)
      CODEC = var10000
   }

   public companion object {
      public final val CODEC: Codec<ImpactDebrisOption>
      public final val DESERIALIZER: Deserializer<ImpactDebrisOption>
   }
}
