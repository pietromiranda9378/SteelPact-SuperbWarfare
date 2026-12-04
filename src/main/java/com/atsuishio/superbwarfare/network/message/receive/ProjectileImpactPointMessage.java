package com.atsuishio.superbwarfare.network.message.receive;

import com.atsuishio.superbwarfare.api.projectile.SmoothedBallisticProjectile;
import com.atsuishio.superbwarfare.client.ClientProjectileTerrainImpacts;
import com.atsuishio.superbwarfare.client.ContactEaseClient;
import com.atsuishio.superbwarfare.client.FarProjectilePlayback;
import com.atsuishio.superbwarfare.network.ClientPacketPayload;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import java.util.function.Supplier;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.Serializable;
import kotlinx.serialization.UnknownFieldException;
import kotlinx.serialization.descriptors.SerialDescriptor;
import kotlinx.serialization.encoding.CompositeDecoder;
import kotlinx.serialization.encoding.CompositeEncoder;
import kotlinx.serialization.encoding.Decoder;
import kotlinx.serialization.encoding.Encoder;
import kotlinx.serialization.internal.BooleanSerializer;
import kotlinx.serialization.internal.DoubleSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.IntSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.GeneratedSerializer.DefaultImpls;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkEvent.Context;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Serializable
public final class ProjectileImpactPointMessage extends ClientPacketPayload {
   @NotNull
   public static final ProjectileImpactPointMessage.Companion Companion = new ProjectileImpactPointMessage.Companion(null);
   private final int id;
   private final double x;
   private final double y;
   private final double z;
   private final int step;
   private final boolean finalFlag;

   public ProjectileImpactPointMessage(int id, double x, double y, double z, int step, boolean var9) {
      this.id = id;
      this.x = x;
      this.y = y;
      this.z = z;
      this.step = step;
      this.finalFlag = var9;
   }

   public final int getId() {
      return this.id;
   }

   public final double getX() {
      return this.x;
   }

   public final double getY() {
      return this.y;
   }

   public final double getZ() {
      return this.z;
   }

   public final int getStep() {
      return this.step;
   }

   public final boolean getFinal() {
      return this.finalFlag;
   }

   public final boolean valid() {
      double var1 = this.x;
      if (!Double.isInfinite(var1) && !Double.isNaN(var1)) {
         var1 = this.y;
         if (!Double.isInfinite(var1) && !Double.isNaN(var1)) {
            var1 = this.z;
            if (!Double.isInfinite(var1) && !Double.isNaN(var1) && Math.abs(this.x) <= 3.0E7 && Math.abs(this.z) <= 3.0E7 && Math.abs(this.y) <= 2.0E7) {
               int var5 = this.step;
               if (0 <= var5 ? var5 < 40001 : false) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "this");
      if (!this.valid()) {
         int $i$a$_check_ProjectileImpactPointMessage$handler$1 = 0;
         String var8 = "Invalid projectile impact point for entity " + this.id + ": (" + this.x + ", " + this.y + ", " + this.z + ") step " + this.step;
         throw new IllegalStateException(var8.toString());
      } else {
         ClientLevel var10000 = MinecraftUtil.getClientLevel();
         Entity entity = var10000 != null ? var10000.getEntity(this.id) : null;
         if (entity == null || !ClientProjectileTerrainImpacts.ended(entity)) {
            if (entity instanceof SmoothedBallisticProjectile && ((SmoothedBallisticProjectile)entity).smoothsBallisticFlight()) {
               var10000 = MinecraftUtil.getClientLevel();
               Intrinsics.checkNotNull(var10000);
               ClientLevel level = var10000;
               if (this.finalFlag) {
                  ContactEaseClient.exactPointArrived((Level)level, entity, (SmoothedBallisticProjectile)entity);
                  FarProjectilePlayback.INSTANCE.finalImpactArrived(entity);
                  ((SmoothedBallisticProjectile)entity).acceptImpactPoint(new Vec3(this.x, this.y, this.z), this.step);
                  ClientProjectileTerrainImpacts.INSTANCE.confirmedNative$superbwarfare(level, entity, this.step);
               } else {
                  ContactEaseClient.predictionArrived((Level)level, entity, (SmoothedBallisticProjectile)entity, this.step, new Vec3(this.x, this.y, this.z));
                  ((SmoothedBallisticProjectile)entity).acceptPredictedContact(this.step, new Vec3(this.x, this.y, this.z));
               }
            } else {
               String var10001;
               label31: {
                  var9 = this;
                  if (entity != null) {
                     int $i$a$_let_ProjectileImpactPointMessage$handler$2 = 0;
                     var10001 = entity.getType() + " (not a client-flown ballistic round)";
                     var9 = this;
                     if (var10001 != null) {
                        break label31;
                     }
                  }

                  var10001 = "no such entity";
               }

               var9.unmatched(var10001);
            }
         }
      }
   }

   private final void unmatched(String what) {
      UnmatchedImpactPoints.INSTANCE.report(this.id, what);
   }

   public final int component1() {
      return this.id;
   }

   public final double component2() {
      return this.x;
   }

   public final double component3() {
      return this.y;
   }

   public final double component4() {
      return this.z;
   }

   public final int component5() {
      return this.step;
   }

   public final boolean component6() {
      return this.finalFlag;
   }

   @NotNull
   public final ProjectileImpactPointMessage copy(int id, double x, double y, double z, int step, boolean var9) {
      return new ProjectileImpactPointMessage(id, x, y, z, step, finalFlag);
   }

   // $VF: synthetic method
   public static ProjectileImpactPointMessage copy$default(
      ProjectileImpactPointMessage var0, int var1, double var2, double var4, double var6, int var8, boolean var9, int var10, Object var11
   ) {
      if ((var10 & 1) != 0) {
         var1 = var0.id;
      }

      if ((var10 & 2) != 0) {
         var2 = var0.x;
      }

      if ((var10 & 4) != 0) {
         var4 = var0.y;
      }

      if ((var10 & 8) != 0) {
         var6 = var0.z;
      }

      if ((var10 & 16) != 0) {
         var8 = var0.step;
      }

      if ((var10 & 32) != 0) {
         var9 = var0.finalFlag;
      }

      return var0.copy(var1, var2, var4, var6, var8, var9);
   }

   @NotNull
   @Override
   public String toString() {
      return "ProjectileImpactPointMessage(id="
         + this.id
         + ", x="
         + this.x
         + ", y="
         + this.y
         + ", z="
         + this.z
         + ", step="
         + this.step
         + ", final="
         + this.finalFlag
         + ")";
   }

   @Override
   public int hashCode() {
      int result = Integer.hashCode(this.id);
      result = result * 31 + Double.hashCode(this.x);
      result = result * 31 + Double.hashCode(this.y);
      result = result * 31 + Double.hashCode(this.z);
      result = result * 31 + Integer.hashCode(this.step);
      return result * 31 + Boolean.hashCode(this.finalFlag);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof ProjectileImpactPointMessage var2)) {
         return false;
      } else if (this.id != var2.id) {
         return false;
      } else if (Double.compare(this.x, var2.x) != 0) {
         return false;
      } else if (Double.compare(this.y, var2.y) != 0) {
         return false;
      } else if (Double.compare(this.z, var2.z) != 0) {
         return false;
      } else {
         return this.step != var2.step ? false : this.finalFlag == var2.finalFlag;
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(ProjectileImpactPointMessage self, CompositeEncoder output, SerialDescriptor serialDesc) {
      output.encodeIntElement(serialDesc, 0, self.id);
      output.encodeDoubleElement(serialDesc, 1, self.x);
      output.encodeDoubleElement(serialDesc, 2, self.y);
      output.encodeDoubleElement(serialDesc, 3, self.z);
      output.encodeIntElement(serialDesc, 4, self.step);
      output.encodeBooleanElement(serialDesc, 5, self.finalFlag);
   }

   // $VF: synthetic method
   public ProjectileImpactPointMessage(
      int seen0, int id, double x, double y, double z, int step, boolean var10, SerializationConstructorMarker serializationConstructorMarker
   ) {
      if (63 != (63 & seen0)) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 63, ProjectileImpactPointMessage.$serializer.INSTANCE.getDescriptor());
      }

      super();
      this.id = id;
      this.x = x;
      this.y = y;
      this.z = z;
      this.step = step;
      this.finalFlag = var9;
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<ProjectileImpactPointMessage> {
      @NotNull
      public static final ProjectileImpactPointMessage.$serializer INSTANCE = new ProjectileImpactPointMessage.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull ProjectileImpactPointMessage value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         ProjectileImpactPointMessage.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final ProjectileImpactPointMessage deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         int var5 = 0;
         int var6 = 0;
         double var7 = 0.0;
         double var9 = 0.0;
         double var11 = 0.0;
         int var13 = 0;
         boolean var14 = false;
         CompositeDecoder var15 = decoder.beginStructure(var2);
         if (var15.decodeSequentially()) {
            var6 = var15.decodeIntElement(var2, 0);
            var5 |= 1;
            var7 = var15.decodeDoubleElement(var2, 1);
            var5 |= 2;
            var9 = var15.decodeDoubleElement(var2, 2);
            var5 |= 4;
            var11 = var15.decodeDoubleElement(var2, 3);
            var5 |= 8;
            var13 = var15.decodeIntElement(var2, 4);
            var5 |= 16;
            var14 = var15.decodeBooleanElement(var2, 5);
            var5 |= 32;
         } else {
            while (var3) {
               int var4 = var15.decodeElementIndex(var2);
               switch (var4) {
                  case -1:
                     var3 = false;
                     break;
                  case 0:
                     var6 = var15.decodeIntElement(var2, 0);
                     var5 |= 1;
                     break;
                  case 1:
                     var7 = var15.decodeDoubleElement(var2, 1);
                     var5 |= 2;
                     break;
                  case 2:
                     var9 = var15.decodeDoubleElement(var2, 2);
                     var5 |= 4;
                     break;
                  case 3:
                     var11 = var15.decodeDoubleElement(var2, 3);
                     var5 |= 8;
                     break;
                  case 4:
                     var13 = var15.decodeIntElement(var2, 4);
                     var5 |= 16;
                     break;
                  case 5:
                     var14 = var15.decodeBooleanElement(var2, 5);
                     var5 |= 32;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var15.endStructure(var2);
         return new ProjectileImpactPointMessage(var5, var6, var7, var9, var11, var13, var14, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         return new KSerializer[]{
            IntSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            IntSerializer.INSTANCE,
            BooleanSerializer.INSTANCE
         };
      }

      @NotNull
      public KSerializer<?>[] typeParametersSerializers() {
         return DefaultImpls.typeParametersSerializers(this);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public void serialize(Encoder encoder, Object value) {
         this.serialize(encoder, (ProjectileImpactPointMessage)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.network.message.receive.ProjectileImpactPointMessage", INSTANCE, 6
         );
         var0.addElement("id", false);
         var0.addElement("x", false);
         var0.addElement("y", false);
         var0.addElement("z", false);
         var0.addElement("step", false);
         var0.addElement("final", false);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<ProjectileImpactPointMessage> serializer() {
         return (KSerializer<ProjectileImpactPointMessage>)ProjectileImpactPointMessage.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
