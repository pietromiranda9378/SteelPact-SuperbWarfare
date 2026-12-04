package com.atsuishio.superbwarfare.data.projectile;

import com.atsuishio.superbwarfare.data.IDBasedData;
import com.atsuishio.superbwarfare.serialization.kserializer.GsonObjectSerializer;
import com.atsuishio.superbwarfare.serialization.kserializer.ResourceLocationSerializer;
import com.google.gson.JsonObject;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.jvm.JvmField;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlinx.serialization.DeserializationStrategy;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.SerialName;
import kotlinx.serialization.Serializable;
import kotlinx.serialization.SerializationStrategy;
import kotlinx.serialization.Transient;
import kotlinx.serialization.UnknownFieldException;
import kotlinx.serialization.builtins.BuiltinSerializersKt;
import kotlinx.serialization.descriptors.SerialDescriptor;
import kotlinx.serialization.encoding.CompositeDecoder;
import kotlinx.serialization.encoding.CompositeEncoder;
import kotlinx.serialization.encoding.Decoder;
import kotlinx.serialization.encoding.Encoder;
import kotlinx.serialization.internal.FloatSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.IntSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.GeneratedSerializer.DefaultImpls;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Serializable
public final class DefaultProjectileProfile implements IDBasedData<DefaultProjectileProfile> {
   @NotNull
   public static final DefaultProjectileProfile.Companion Companion = new DefaultProjectileProfile.Companion(null);
   @NotNull
   private transient String profileId = "";
   @Nullable
   private ProjectileCombatData combat;
   @Nullable
   private ResourceLocation visualProfile;
   @Nullable
   private ResourceLocation impactVisualProfile;
   @NotNull
   private MotionSyncPolicy motionSync = MotionSyncPolicy.INHERIT;
   @Nullable
   private ProjectileCollisionData collision;
   private int luminance;
   @NotNull
   private ProjectileTrailMode trailMode = ProjectileTrailMode.DEFAULT;
   private float renderScale = 1.0F;
   @Nullable
   private GuidedPropulsionData guidedPropulsion;
   @NotNull
   private JsonObject extensions = new JsonObject();
   @JvmField
   @NotNull
   private static final KSerializer<Object>[] $childSerializers;

   public DefaultProjectileProfile() {
   }

   /** @deprecated */
   // $VF: synthetic method
   @Transient
   private static void getProfileId$annotations() {
   }

   @NotNull
   @Override
   public String getId() {
      return this.profileId;
   }

   @Override
   public void setId(@NotNull String id) {
      Intrinsics.checkNotNullParameter(id, "id");
      this.profileId = id;
   }

   @Nullable
   public final ProjectileCombatData getCombat() {
      return this.combat;
   }

   public final void setCombat(@Nullable ProjectileCombatData var1) {
      this.combat = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("Combat")
   public static void getCombat$annotations() {
   }

   @Nullable
   public final ResourceLocation getVisualProfile() {
      return this.visualProfile;
   }

   public final void setVisualProfile(@Nullable ResourceLocation var1) {
      this.visualProfile = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("VisualProfile")
   public static void getVisualProfile$annotations() {
   }

   @Nullable
   public final ResourceLocation getImpactVisualProfile() {
      return this.impactVisualProfile;
   }

   public final void setImpactVisualProfile(@Nullable ResourceLocation var1) {
      this.impactVisualProfile = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("ImpactVisualProfile")
   public static void getImpactVisualProfile$annotations() {
   }

   @NotNull
   public final MotionSyncPolicy getMotionSync() {
      return this.motionSync;
   }

   public final void setMotionSync(@NotNull MotionSyncPolicy var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.motionSync = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("MotionSync")
   public static void getMotionSync$annotations() {
   }

   @Nullable
   public final ProjectileCollisionData getCollision() {
      return this.collision;
   }

   public final void setCollision(@Nullable ProjectileCollisionData var1) {
      this.collision = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("Collision")
   public static void getCollision$annotations() {
   }

   public final int getLuminance() {
      return this.luminance;
   }

   public final void setLuminance(int var1) {
      this.luminance = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("Luminance")
   public static void getLuminance$annotations() {
   }

   @NotNull
   public final ProjectileTrailMode getTrailMode() {
      return this.trailMode;
   }

   public final void setTrailMode(@NotNull ProjectileTrailMode var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.trailMode = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("TrailMode")
   public static void getTrailMode$annotations() {
   }

   public final float getRenderScale() {
      return this.renderScale;
   }

   public final void setRenderScale(float var1) {
      this.renderScale = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("RenderScale")
   public static void getRenderScale$annotations() {
   }

   @Nullable
   public final GuidedPropulsionData getGuidedPropulsion() {
      return this.guidedPropulsion;
   }

   public final void setGuidedPropulsion(@Nullable GuidedPropulsionData var1) {
      this.guidedPropulsion = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("GuidedPropulsion")
   public static void getGuidedPropulsion$annotations() {
   }

   @NotNull
   public final JsonObject getExtensions() {
      return this.extensions;
   }

   public final void setExtensions(@NotNull JsonObject var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.extensions = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("Extensions")
   public static void getExtensions$annotations() {
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(DefaultProjectileProfile self, CompositeEncoder output, SerialDescriptor serialDesc) {
      KSerializer[] var3 = $childSerializers;
      if (output.shouldEncodeElementDefault(serialDesc, 0) ? true : self.combat != null) {
         output.encodeNullableSerializableElement(serialDesc, 0, (SerializationStrategy)ProjectileCombatData.$serializer.INSTANCE, self.combat);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 1) ? true : self.visualProfile != null) {
         output.encodeNullableSerializableElement(serialDesc, 1, (SerializationStrategy)ResourceLocationSerializer.INSTANCE, self.visualProfile);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 2) ? true : self.impactVisualProfile != null) {
         output.encodeNullableSerializableElement(serialDesc, 2, (SerializationStrategy)ResourceLocationSerializer.INSTANCE, self.impactVisualProfile);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 3) ? true : self.motionSync != MotionSyncPolicy.INHERIT) {
         output.encodeSerializableElement(serialDesc, 3, (SerializationStrategy)var3[3], self.motionSync);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 4) ? true : self.collision != null) {
         output.encodeNullableSerializableElement(serialDesc, 4, (SerializationStrategy)ProjectileCollisionData.$serializer.INSTANCE, self.collision);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 5) ? true : self.luminance != 0) {
         output.encodeIntElement(serialDesc, 5, self.luminance);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 6) ? true : self.trailMode != ProjectileTrailMode.DEFAULT) {
         output.encodeSerializableElement(serialDesc, 6, (SerializationStrategy)var3[6], self.trailMode);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 7) ? true : Float.compare(self.renderScale, 1.0F) != 0) {
         output.encodeFloatElement(serialDesc, 7, self.renderScale);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 8) ? true : self.guidedPropulsion != null) {
         output.encodeNullableSerializableElement(serialDesc, 8, (SerializationStrategy)GuidedPropulsionData.$serializer.INSTANCE, self.guidedPropulsion);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 9) ? true : !Intrinsics.areEqual(self.extensions, new JsonObject())) {
         output.encodeSerializableElement(serialDesc, 9, (SerializationStrategy)GsonObjectSerializer.INSTANCE, self.extensions);
      }
   }

   // $VF: synthetic method
   public DefaultProjectileProfile(
      int seen0,
      ProjectileCombatData combat,
      ResourceLocation visualProfile,
      ResourceLocation impactVisualProfile,
      MotionSyncPolicy motionSync,
      ProjectileCollisionData collision,
      int luminance,
      ProjectileTrailMode trailMode,
      float renderScale,
      GuidedPropulsionData guidedPropulsion,
      JsonObject extensions,
      SerializationConstructorMarker serializationConstructorMarker
   ) {
      if ((0 & seen0) != 0) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 0, DefaultProjectileProfile.$serializer.INSTANCE.getDescriptor());
      }

      super();
      this.profileId = "";
      if ((seen0 & 1) == 0) {
         this.combat = null;
      } else {
         this.combat = combat;
      }

      if ((seen0 & 2) == 0) {
         this.visualProfile = null;
      } else {
         this.visualProfile = visualProfile;
      }

      if ((seen0 & 4) == 0) {
         this.impactVisualProfile = null;
      } else {
         this.impactVisualProfile = impactVisualProfile;
      }

      if ((seen0 & 8) == 0) {
         this.motionSync = MotionSyncPolicy.INHERIT;
      } else {
         this.motionSync = motionSync;
      }

      if ((seen0 & 16) == 0) {
         this.collision = null;
      } else {
         this.collision = collision;
      }

      if ((seen0 & 32) == 0) {
         this.luminance = 0;
      } else {
         this.luminance = luminance;
      }

      if ((seen0 & 64) == 0) {
         this.trailMode = ProjectileTrailMode.DEFAULT;
      } else {
         this.trailMode = trailMode;
      }

      if ((seen0 & 128) == 0) {
         this.renderScale = 1.0F;
      } else {
         this.renderScale = renderScale;
      }

      if ((seen0 & 256) == 0) {
         this.guidedPropulsion = null;
      } else {
         this.guidedPropulsion = guidedPropulsion;
      }

      if ((seen0 & 512) == 0) {
         this.extensions = new JsonObject();
      } else {
         this.extensions = extensions;
      }
   }

   static {
      KSerializer[] var0 = new KSerializer[]{
         null, null, null, MotionSyncPolicy.Companion.serializer(), null, null, ProjectileTrailMode.Companion.serializer(), null, null, null
      };
      $childSerializers = var0;
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<DefaultProjectileProfile> {
      @NotNull
      public static final DefaultProjectileProfile.$serializer INSTANCE = new DefaultProjectileProfile.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull DefaultProjectileProfile value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         DefaultProjectileProfile.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final DefaultProjectileProfile deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         int var5 = 0;
         ProjectileCombatData var6 = null;
         ResourceLocation var7 = null;
         ResourceLocation var8 = null;
         MotionSyncPolicy var9 = null;
         ProjectileCollisionData var10 = null;
         int var11 = 0;
         ProjectileTrailMode var12 = null;
         float var13 = 0.0F;
         GuidedPropulsionData var14 = null;
         JsonObject var15 = null;
         CompositeDecoder var16 = decoder.beginStructure(var2);
         KSerializer[] var17 = DefaultProjectileProfile.$childSerializers;
         if (var16.decodeSequentially()) {
            var6 = (ProjectileCombatData)var16.decodeNullableSerializableElement(
               var2, 0, (DeserializationStrategy)ProjectileCombatData.$serializer.INSTANCE, var6
            );
            var5 |= 1;
            var7 = (ResourceLocation)var16.decodeNullableSerializableElement(var2, 1, (DeserializationStrategy)ResourceLocationSerializer.INSTANCE, var7);
            var5 |= 2;
            var8 = (ResourceLocation)var16.decodeNullableSerializableElement(var2, 2, (DeserializationStrategy)ResourceLocationSerializer.INSTANCE, var8);
            var5 |= 4;
            var9 = (MotionSyncPolicy)var16.decodeSerializableElement(var2, 3, (DeserializationStrategy)var17[3], var9);
            var5 |= 8;
            var10 = (ProjectileCollisionData)var16.decodeNullableSerializableElement(
               var2, 4, (DeserializationStrategy)ProjectileCollisionData.$serializer.INSTANCE, var10
            );
            var5 |= 16;
            var11 = var16.decodeIntElement(var2, 5);
            var5 |= 32;
            var12 = (ProjectileTrailMode)var16.decodeSerializableElement(var2, 6, (DeserializationStrategy)var17[6], var12);
            var5 |= 64;
            var13 = var16.decodeFloatElement(var2, 7);
            var5 |= 128;
            var14 = (GuidedPropulsionData)var16.decodeNullableSerializableElement(
               var2, 8, (DeserializationStrategy)GuidedPropulsionData.$serializer.INSTANCE, var14
            );
            var5 |= 256;
            var15 = (JsonObject)var16.decodeSerializableElement(var2, 9, (DeserializationStrategy)GsonObjectSerializer.INSTANCE, var15);
            var5 |= 512;
         } else {
            while (var3) {
               int var4 = var16.decodeElementIndex(var2);
               switch (var4) {
                  case -1:
                     var3 = false;
                     break;
                  case 0:
                     var6 = (ProjectileCombatData)var16.decodeNullableSerializableElement(
                        var2, 0, (DeserializationStrategy)ProjectileCombatData.$serializer.INSTANCE, var6
                     );
                     var5 |= 1;
                     break;
                  case 1:
                     var7 = (ResourceLocation)var16.decodeNullableSerializableElement(
                        var2, 1, (DeserializationStrategy)ResourceLocationSerializer.INSTANCE, var7
                     );
                     var5 |= 2;
                     break;
                  case 2:
                     var8 = (ResourceLocation)var16.decodeNullableSerializableElement(
                        var2, 2, (DeserializationStrategy)ResourceLocationSerializer.INSTANCE, var8
                     );
                     var5 |= 4;
                     break;
                  case 3:
                     var9 = (MotionSyncPolicy)var16.decodeSerializableElement(var2, 3, (DeserializationStrategy)var17[3], var9);
                     var5 |= 8;
                     break;
                  case 4:
                     var10 = (ProjectileCollisionData)var16.decodeNullableSerializableElement(
                        var2, 4, (DeserializationStrategy)ProjectileCollisionData.$serializer.INSTANCE, var10
                     );
                     var5 |= 16;
                     break;
                  case 5:
                     var11 = var16.decodeIntElement(var2, 5);
                     var5 |= 32;
                     break;
                  case 6:
                     var12 = (ProjectileTrailMode)var16.decodeSerializableElement(var2, 6, (DeserializationStrategy)var17[6], var12);
                     var5 |= 64;
                     break;
                  case 7:
                     var13 = var16.decodeFloatElement(var2, 7);
                     var5 |= 128;
                     break;
                  case 8:
                     var14 = (GuidedPropulsionData)var16.decodeNullableSerializableElement(
                        var2, 8, (DeserializationStrategy)GuidedPropulsionData.$serializer.INSTANCE, var14
                     );
                     var5 |= 256;
                     break;
                  case 9:
                     var15 = (JsonObject)var16.decodeSerializableElement(var2, 9, (DeserializationStrategy)GsonObjectSerializer.INSTANCE, var15);
                     var5 |= 512;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var16.endStructure(var2);
         return new DefaultProjectileProfile(var5, var6, var7, var8, var9, var10, var11, var12, var13, var14, var15, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         KSerializer[] var1 = DefaultProjectileProfile.$childSerializers;
         return new KSerializer[]{
            BuiltinSerializersKt.getNullable((KSerializer)ProjectileCombatData.$serializer.INSTANCE),
            BuiltinSerializersKt.getNullable(ResourceLocationSerializer.INSTANCE),
            BuiltinSerializersKt.getNullable(ResourceLocationSerializer.INSTANCE),
            var1[3],
            BuiltinSerializersKt.getNullable((KSerializer)ProjectileCollisionData.$serializer.INSTANCE),
            IntSerializer.INSTANCE,
            var1[6],
            FloatSerializer.INSTANCE,
            BuiltinSerializersKt.getNullable((KSerializer)GuidedPropulsionData.$serializer.INSTANCE),
            GsonObjectSerializer.INSTANCE
         };
      }

      @NotNull
      public KSerializer<?>[] typeParametersSerializers() {
         return DefaultImpls.typeParametersSerializers(this);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public void serialize(Encoder encoder, Object value) {
         this.serialize(encoder, (DefaultProjectileProfile)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.data.projectile.DefaultProjectileProfile", INSTANCE, 10
         );
         var0.addElement("Combat", true);
         var0.addElement("VisualProfile", true);
         var0.addElement("ImpactVisualProfile", true);
         var0.addElement("MotionSync", true);
         var0.addElement("Collision", true);
         var0.addElement("Luminance", true);
         var0.addElement("TrailMode", true);
         var0.addElement("RenderScale", true);
         var0.addElement("GuidedPropulsion", true);
         var0.addElement("Extensions", true);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<DefaultProjectileProfile> serializer() {
         return (KSerializer<DefaultProjectileProfile>)DefaultProjectileProfile.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
