package com.atsuishio.superbwarfare.network.message.receive;

import com.atsuishio.superbwarfare.api.projectile.SmoothedBallisticProjectile;
import com.atsuishio.superbwarfare.client.ClientProjectileTerrainImpacts;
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
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.IntSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.GeneratedSerializer.DefaultImpls;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.network.NetworkEvent.Context;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Serializable
public final class ProjectileContactWithdrawnMessage extends ClientPacketPayload {
   @NotNull
   public static final ProjectileContactWithdrawnMessage.Companion Companion = new ProjectileContactWithdrawnMessage.Companion(null);
   private final int id;
   private final int step;

   public ProjectileContactWithdrawnMessage(int id, int step) {
      this.id = id;
      this.step = step;
   }

   public final int getId() {
      return this.id;
   }

   public final int getStep() {
      return this.step;
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "<this>");
      int entity = this.step;
      if (1 <= entity ? entity >= 40001 : true) {
         int $i$a$-check-ProjectileContactWithdrawnMessage$handler$1 = 0;
         String var10 = "Invalid withdrawn contact step " + this.step + " for entity " + this.id;
         throw new IllegalStateException(var10.toString());
      } else {
         ClientLevel var10000 = MinecraftUtil.getClientLevel();
         Entity entityx = var10000 != null ? var10000.getEntity(this.id) : null;
         if (entityx == null || !ClientProjectileTerrainImpacts.ended(entityx)) {
            if (entityx instanceof SmoothedBallisticProjectile && ((SmoothedBallisticProjectile)entityx).smoothsBallisticFlight()) {
               ((SmoothedBallisticProjectile)entityx).withdrawPredictedContact(this.step);
            } else {
               int var10001;
               String var10002;
               label33: {
                  var11 = UnmatchedImpactPoints.INSTANCE;
                  var10001 = this.id;
                  if (entityx != null) {
                     int var7 = this.id;
                     UnmatchedImpactPoints var6 = UnmatchedImpactPoints.INSTANCE;
                     int $i$a$-let-ProjectileContactWithdrawnMessage$handler$2 = 0;
                     String var8 = entityx.getType() + " (not a client-flown ballistic round)";
                     var11 = var6;
                     var10001 = var7;
                     var10002 = var8;
                     if (var8 != null) {
                        break label33;
                     }
                  }

                  var10002 = "no such entity";
               }

               var11.report(var10001, var10002);
            }
         }
      }
   }

   public final int component1() {
      return this.id;
   }

   public final int component2() {
      return this.step;
   }

   @NotNull
   public final ProjectileContactWithdrawnMessage copy(int id, int step) {
      return new ProjectileContactWithdrawnMessage(id, step);
   }

   // $VF: synthetic method
   public static ProjectileContactWithdrawnMessage copy$default(ProjectileContactWithdrawnMessage var0, int var1, int var2, int var3, Object var4) {
      if ((var3 & 1) != 0) {
         var1 = var0.id;
      }

      if ((var3 & 2) != 0) {
         var2 = var0.step;
      }

      return var0.copy(var1, var2);
   }

   @NotNull
   @Override
   public String toString() {
      return "ProjectileContactWithdrawnMessage(id=" + this.id + ", step=" + this.step + ")";
   }

   @Override
   public int hashCode() {
      int result = Integer.hashCode(this.id);
      return result * 31 + Integer.hashCode(this.step);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof ProjectileContactWithdrawnMessage var2)) {
         return false;
      } else {
         return this.id != var2.id ? false : this.step == var2.step;
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(ProjectileContactWithdrawnMessage self, CompositeEncoder output, SerialDescriptor serialDesc) {
      output.encodeIntElement(serialDesc, 0, self.id);
      output.encodeIntElement(serialDesc, 1, self.step);
   }

   // $VF: synthetic method
   public ProjectileContactWithdrawnMessage(int seen0, int id, int step, SerializationConstructorMarker serializationConstructorMarker) {
      if (3 != (3 & seen0)) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 3, ProjectileContactWithdrawnMessage.$serializer.INSTANCE.getDescriptor());
      }

      super();
      this.id = id;
      this.step = step;
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<ProjectileContactWithdrawnMessage> {
      @NotNull
      public static final ProjectileContactWithdrawnMessage.$serializer INSTANCE = new ProjectileContactWithdrawnMessage.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull ProjectileContactWithdrawnMessage value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         ProjectileContactWithdrawnMessage.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final ProjectileContactWithdrawnMessage deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         int var5 = 0;
         int var6 = 0;
         int var7 = 0;
         CompositeDecoder var8 = decoder.beginStructure(var2);
         if (var8.decodeSequentially()) {
            var6 = var8.decodeIntElement(var2, 0);
            var5 |= 1;
            var7 = var8.decodeIntElement(var2, 1);
            var5 |= 2;
         } else {
            while (var3) {
               int var4 = var8.decodeElementIndex(var2);
               switch (var4) {
                  case -1:
                     var3 = false;
                     break;
                  case 0:
                     var6 = var8.decodeIntElement(var2, 0);
                     var5 |= 1;
                     break;
                  case 1:
                     var7 = var8.decodeIntElement(var2, 1);
                     var5 |= 2;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var8.endStructure(var2);
         return new ProjectileContactWithdrawnMessage(var5, var6, var7, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         return new KSerializer[]{IntSerializer.INSTANCE, IntSerializer.INSTANCE};
      }

      @NotNull
      public KSerializer<?>[] typeParametersSerializers() {
         return DefaultImpls.typeParametersSerializers(this);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public void serialize(Encoder encoder, Object value) {
         this.serialize(encoder, (ProjectileContactWithdrawnMessage)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.network.message.receive.ProjectileContactWithdrawnMessage", INSTANCE, 2
         );
         var0.addElement("id", false);
         var0.addElement("step", false);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<ProjectileContactWithdrawnMessage> serializer() {
         return (KSerializer<ProjectileContactWithdrawnMessage>)ProjectileContactWithdrawnMessage.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
