package com.atsuishio.superbwarfare.network.message.receive;

import com.atsuishio.superbwarfare.api.effect.ExplosionBurstPresentations;
import com.atsuishio.superbwarfare.api.vehicle.render.FarTerrainPolicy;
import com.atsuishio.superbwarfare.api.vehicle.render.FarTerrainServer;
import com.atsuishio.superbwarfare.api.vehicle.render.VehicleDeathEffects;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.network.ClientPacketPayload;
import com.atsuishio.superbwarfare.serialization.kserializer.Vec3Serializer;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.LazyThreadSafetyMode;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlinx.serialization.DeserializationStrategy;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.Serializable;
import kotlinx.serialization.SerializationStrategy;
import kotlinx.serialization.UnknownFieldException;
import kotlinx.serialization.descriptors.SerialDescriptor;
import kotlinx.serialization.encoding.CompositeDecoder;
import kotlinx.serialization.encoding.CompositeEncoder;
import kotlinx.serialization.encoding.Decoder;
import kotlinx.serialization.encoding.Encoder;
import kotlinx.serialization.internal.BooleanSerializer;
import kotlinx.serialization.internal.EnumsKt;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.LongSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;
import kotlinx.serialization.internal.GeneratedSerializer.DefaultImpls;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkEvent.Context;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Serializable
public final class ExplosionBurstMessage extends ClientPacketPayload {
   @NotNull
   public static final ExplosionBurstMessage.Companion Companion = new ExplosionBurstMessage.Companion(null);
   @NotNull
   private final ExplosionBurstMessage.Recipe recipe;
   @NotNull
   private final Vec3 position;
   private final boolean underwater;
   private final long seed;
   @NotNull
   private final String vehicleUuid;
   @JvmField
   @NotNull
   private static final KSerializer<Object>[] $childSerializers;
   private static final double FORCED_PARTICLE_RANGE = 512.0;

   public ExplosionBurstMessage(
      @NotNull ExplosionBurstMessage.Recipe recipe, @NotNull Vec3 position, boolean underwater, long seed, @NotNull String vehicleUuid
   ) {
      Intrinsics.checkNotNullParameter(recipe, "recipe");
      Intrinsics.checkNotNullParameter(position, "position");
      Intrinsics.checkNotNullParameter(vehicleUuid, "vehicleUuid");
      super();
      this.recipe = recipe;
      this.position = position;
      this.underwater = underwater;
      this.seed = seed;
      this.vehicleUuid = vehicleUuid;
   }

   // $VF: synthetic method
   public ExplosionBurstMessage(ExplosionBurstMessage.Recipe var1, Vec3 var2, boolean var3, long var4, String var6, int var7, DefaultConstructorMarker var8) {
      if ((var7 & 16) != 0) {
         var6 = "";
      }

      this(var1, var2, var3, var4, var6);
   }

   @NotNull
   public final ExplosionBurstMessage.Recipe getRecipe() {
      return this.recipe;
   }

   @NotNull
   public final Vec3 getPosition() {
      return this.position;
   }

   public final boolean getUnderwater() {
      return this.underwater;
   }

   public final long getSeed() {
      return this.seed;
   }

   @NotNull
   public final String getVehicleUuid() {
      return this.vehicleUuid;
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "<this>");
      ExplosionBurstPresentations.emit(this);
   }

   @NotNull
   public final ExplosionBurstMessage.Recipe component1() {
      return this.recipe;
   }

   @NotNull
   public final Vec3 component2() {
      return this.position;
   }

   public final boolean component3() {
      return this.underwater;
   }

   public final long component4() {
      return this.seed;
   }

   @NotNull
   public final String component5() {
      return this.vehicleUuid;
   }

   @NotNull
   public final ExplosionBurstMessage copy(
      @NotNull ExplosionBurstMessage.Recipe recipe, @NotNull Vec3 position, boolean underwater, long seed, @NotNull String vehicleUuid
   ) {
      Intrinsics.checkNotNullParameter(recipe, "recipe");
      Intrinsics.checkNotNullParameter(position, "position");
      Intrinsics.checkNotNullParameter(vehicleUuid, "vehicleUuid");
      return new ExplosionBurstMessage(recipe, position, underwater, seed, vehicleUuid);
   }

   // $VF: synthetic method
   public static ExplosionBurstMessage copy$default(
      ExplosionBurstMessage var0, ExplosionBurstMessage.Recipe var1, Vec3 var2, boolean var3, long var4, String var6, int var7, Object var8
   ) {
      if ((var7 & 1) != 0) {
         var1 = var0.recipe;
      }

      if ((var7 & 2) != 0) {
         var2 = var0.position;
      }

      if ((var7 & 4) != 0) {
         var3 = var0.underwater;
      }

      if ((var7 & 8) != 0) {
         var4 = var0.seed;
      }

      if ((var7 & 16) != 0) {
         var6 = var0.vehicleUuid;
      }

      return var0.copy(var1, var2, var3, var4, var6);
   }

   @NotNull
   @Override
   public String toString() {
      return "ExplosionBurstMessage(recipe="
         + this.recipe
         + ", position="
         + this.position
         + ", underwater="
         + this.underwater
         + ", seed="
         + this.seed
         + ", vehicleUuid="
         + this.vehicleUuid
         + ")";
   }

   @Override
   public int hashCode() {
      int result = this.recipe.hashCode();
      result = result * 31 + this.position.hashCode();
      result = result * 31 + Boolean.hashCode(this.underwater);
      result = result * 31 + Long.hashCode(this.seed);
      return result * 31 + this.vehicleUuid.hashCode();
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof ExplosionBurstMessage var2)) {
         return false;
      } else if (this.recipe != var2.recipe) {
         return false;
      } else if (!Intrinsics.areEqual(this.position, var2.position)) {
         return false;
      } else if (this.underwater != var2.underwater) {
         return false;
      } else {
         return this.seed != var2.seed ? false : Intrinsics.areEqual(this.vehicleUuid, var2.vehicleUuid);
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(ExplosionBurstMessage self, CompositeEncoder output, SerialDescriptor serialDesc) {
      KSerializer[] var3 = $childSerializers;
      output.encodeSerializableElement(serialDesc, 0, (SerializationStrategy)var3[0], self.recipe);
      output.encodeSerializableElement(serialDesc, 1, (SerializationStrategy)Vec3Serializer.INSTANCE, self.position);
      output.encodeBooleanElement(serialDesc, 2, self.underwater);
      output.encodeLongElement(serialDesc, 3, self.seed);
      if (output.shouldEncodeElementDefault(serialDesc, 4) ? true : !Intrinsics.areEqual(self.vehicleUuid, "")) {
         output.encodeStringElement(serialDesc, 4, self.vehicleUuid);
      }
   }

   // $VF: synthetic method
   public ExplosionBurstMessage(
      int seen0,
      ExplosionBurstMessage.Recipe recipe,
      Vec3 position,
      boolean underwater,
      long seed,
      String vehicleUuid,
      SerializationConstructorMarker serializationConstructorMarker
   ) {
      if (15 != (15 & seen0)) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 15, ExplosionBurstMessage.$serializer.INSTANCE.getDescriptor());
      }

      super();
      this.recipe = recipe;
      this.position = position;
      this.underwater = underwater;
      this.seed = seed;
      if ((seen0 & 16) == 0) {
         this.vehicleUuid = "";
      } else {
         this.vehicleUuid = vehicleUuid;
      }
   }

   @JvmStatic
   public static final void sendFarDeath(@NotNull VehicleEntity vehicle) {
      Companion.sendFarDeath(vehicle);
   }

   @JvmStatic
   public static final void send(@NotNull ServerLevel level, @NotNull ExplosionBurstMessage.Recipe recipe, @NotNull Vec3 position, boolean underwater) {
      Companion.send(level, recipe, position, underwater);
   }

   static {
      KSerializer[] var0 = new KSerializer[]{ExplosionBurstMessage.Recipe.Companion.serializer(), null, null, null, null};
      $childSerializers = var0;
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<ExplosionBurstMessage> {
      @NotNull
      public static final ExplosionBurstMessage.$serializer INSTANCE = new ExplosionBurstMessage.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull ExplosionBurstMessage value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         ExplosionBurstMessage.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final ExplosionBurstMessage deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         int var5 = 0;
         ExplosionBurstMessage.Recipe var6 = null;
         Vec3 var7 = null;
         boolean var8 = false;
         long var9 = 0L;
         String var11 = null;
         CompositeDecoder var12 = decoder.beginStructure(var2);
         KSerializer[] var13 = ExplosionBurstMessage.$childSerializers;
         if (var12.decodeSequentially()) {
            var6 = (ExplosionBurstMessage.Recipe)var12.decodeSerializableElement(var2, 0, (DeserializationStrategy)var13[0], var6);
            var5 |= 1;
            var7 = (Vec3)var12.decodeSerializableElement(var2, 1, (DeserializationStrategy)Vec3Serializer.INSTANCE, var7);
            var5 |= 2;
            var8 = var12.decodeBooleanElement(var2, 2);
            var5 |= 4;
            var9 = var12.decodeLongElement(var2, 3);
            var5 |= 8;
            var11 = var12.decodeStringElement(var2, 4);
            var5 |= 16;
         } else {
            while (var3) {
               int var4 = var12.decodeElementIndex(var2);
               switch (var4) {
                  case -1:
                     var3 = false;
                     break;
                  case 0:
                     var6 = (ExplosionBurstMessage.Recipe)var12.decodeSerializableElement(var2, 0, (DeserializationStrategy)var13[0], var6);
                     var5 |= 1;
                     break;
                  case 1:
                     var7 = (Vec3)var12.decodeSerializableElement(var2, 1, (DeserializationStrategy)Vec3Serializer.INSTANCE, var7);
                     var5 |= 2;
                     break;
                  case 2:
                     var8 = var12.decodeBooleanElement(var2, 2);
                     var5 |= 4;
                     break;
                  case 3:
                     var9 = var12.decodeLongElement(var2, 3);
                     var5 |= 8;
                     break;
                  case 4:
                     var11 = var12.decodeStringElement(var2, 4);
                     var5 |= 16;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var12.endStructure(var2);
         return new ExplosionBurstMessage(var5, var6, var7, var8, var9, var11, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         KSerializer[] var1 = ExplosionBurstMessage.$childSerializers;
         return new KSerializer[]{var1[0], Vec3Serializer.INSTANCE, BooleanSerializer.INSTANCE, LongSerializer.INSTANCE, StringSerializer.INSTANCE};
      }

      @NotNull
      public KSerializer<?>[] typeParametersSerializers() {
         return DefaultImpls.typeParametersSerializers(this);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public void serialize(Encoder encoder, Object value) {
         this.serialize(encoder, (ExplosionBurstMessage)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.network.message.receive.ExplosionBurstMessage", INSTANCE, 5
         );
         var0.addElement("recipe", false);
         var0.addElement("position", false);
         var0.addElement("underwater", false);
         var0.addElement("seed", false);
         var0.addElement("vehicleUuid", true);
         descriptor = (SerialDescriptor)var0;
      }
   }

         public static final class Companion {
      private Companion() {
      }

      @JvmStatic
      public final void sendFarDeath(@NotNull VehicleEntity vehicle) {
         Intrinsics.checkNotNullParameter(vehicle, "vehicle");
         Level $this$forEach$iv = vehicle.level();
         ServerLevel var10000 = $this$forEach$iv instanceof ServerLevel ? (ServerLevel)$this$forEach$iv : null;
         if (($this$forEach$iv instanceof ServerLevel ? (ServerLevel)$this$forEach$iv : null) != null) {
            ServerLevel level = var10000;
            VehicleDeathEffects.INSTANCE.capture(vehicle);
            ExplosionBurstMessage.Recipe var10002 = ExplosionBurstMessage.Recipe.FAR_VEHICLE;
            Vec3 var10003 = vehicle.getBoundingBox().getCenter();
            Intrinsics.checkNotNullExpressionValue(var10003, "getCenter(...)");
            long var10005 = level.random.nextLong();
            String var10006 = vehicle.getStringUUID();
            Intrinsics.checkNotNullExpressionValue(var10006, "getStringUUID(...)");
            ExplosionBurstMessage message = new ExplosionBurstMessage(var10002, var10003, false, var10005, var10006);
            List var19 = level.players();
            Intrinsics.checkNotNullExpressionValue(var19, "players(...)");
            Iterable $this$filter$iv = var19;
            int $i$f$filter = 0;
            var destination$iv$iv = new ArrayList();
            int $i$f$filterTo = 0;

            for (Object element$iv$iv : $this$filter$iv) {
               ServerPlayer it = (ServerPlayer)element$iv$iv;
               int $i$a$-filter-ExplosionBurstMessage$Companion$sendFarDeath$1 = 0;
               FarTerrainServer var20 = FarTerrainServer.INSTANCE;
               Intrinsics.checkNotNull(it);
               if (var20.selected(it, vehicle)) {
                  destination$iv$iv.add(element$iv$iv);
               }
            }

            var var14 = (Iterable & List)destination$iv$iv;
            $i$f$filter = 0;

            for (Object element$iv : var14) {
               ServerPlayer it = (ServerPlayer)element$iv;
               int $i$a$-forEach-ExplosionBurstMessage$Companion$sendFarDeath$2 = 0;
               Intrinsics.checkNotNull(it);
               MinecraftUtil.sendPacketTo((Player)it, message);
            }
         }
      }

      @JvmStatic
      public final void send(@NotNull ServerLevel level, @NotNull ExplosionBurstMessage.Recipe recipe, @NotNull Vec3 position, boolean underwater) {
         Intrinsics.checkNotNullParameter(level, "level");
         Intrinsics.checkNotNullParameter(recipe, "recipe");
         Intrinsics.checkNotNullParameter(position, "position");
         ExplosionBurstMessage message = new ExplosionBurstMessage(recipe, position, underwater, level.random.nextLong(), null, 16, null);
         FarTerrainServer.rememberEffect(level, position, 32.0);

         for (ServerPlayer player : level.players()) {
            UUID var10000 = player.getUUID();
            Intrinsics.checkNotNullExpressionValue(var10000, "getUUID(...)");
            if (VehicleDeathEffects.allowsFullFx(var10000)) {
               FarTerrainServer var9 = FarTerrainServer.INSTANCE;
               Intrinsics.checkNotNull(player);
               int far = var9.radius(player);
               if (VehicleDeathEffects.INSTANCE.retainedRecipient(player)
                  || player.distanceToSqr(position) <= 262144.0
                  || far > 0 && FarTerrainPolicy.INSTANCE.inside(player.getX(), player.getZ(), position.x, position.z, far)) {
                  MinecraftUtil.sendPacketTo((Player)player, message);
               }
            }
         }
      }

      @NotNull
      public final KSerializer<ExplosionBurstMessage> serializer() {
         return (KSerializer<ExplosionBurstMessage>)ExplosionBurstMessage.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }

   @Serializable
      public static enum Recipe {
      LARGE,
      HUGE,
      GIANT,
      FAR_VEHICLE,
      AIR_MISSILE,
      AIRCRAFT_BREAKUP;

      @NotNull
      public static final ExplosionBurstMessage.Recipe.Companion Companion = new ExplosionBurstMessage.Recipe.Companion(null);
      @NotNull
      private static final Lazy<KSerializer<Object>> $cachedSerializer$delegate = LazyKt.lazy(
         LazyThreadSafetyMode.PUBLICATION,
         () -> EnumsKt.createSimpleEnumSerializer("com.atsuishio.superbwarfare.network.message.receive.ExplosionBurstMessage.Recipe", values())
      );
      // $VF: synthetic field
      private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

      @NotNull
      public static EnumEntries<ExplosionBurstMessage.Recipe> getEntries() {
         return $ENTRIES;
      }

      // $VF: synthetic method
      private static final ExplosionBurstMessage.Recipe[] $values() {
         return new ExplosionBurstMessage.Recipe[]{LARGE, HUGE, GIANT, FAR_VEHICLE, AIR_MISSILE, AIRCRAFT_BREAKUP};
      }

            public static final class Companion {
         private Companion() {
         }

         @NotNull
         public final KSerializer<ExplosionBurstMessage.Recipe> serializer() {
            return this.get$cachedSerializer();
         }

         // $VF: synthetic method
         private final KSerializer get$cachedSerializer() {
            return (KSerializer)ExplosionBurstMessage.Recipe.$cachedSerializer$delegate.getValue();
         }

         // $VF: synthetic method
         public Companion(DefaultConstructorMarker $constructor_marker) {
            this();
         }
      }
   }
}
