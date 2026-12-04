package com.atsuishio.superbwarfare.data.projectile;

import com.atsuishio.superbwarfare.serialization.kserializer.GsonObjectSerializer;
import com.google.gson.JsonObject;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.Regex;
import kotlinx.serialization.DeserializationStrategy;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.SerialName;
import kotlinx.serialization.Serializable;
import kotlinx.serialization.SerializationStrategy;
import kotlinx.serialization.UnknownFieldException;
import kotlinx.serialization.builtins.BuiltinSerializersKt;
import kotlinx.serialization.descriptors.SerialDescriptor;
import kotlinx.serialization.encoding.CompositeDecoder;
import kotlinx.serialization.encoding.CompositeEncoder;
import kotlinx.serialization.encoding.Decoder;
import kotlinx.serialization.encoding.Encoder;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;
import kotlinx.serialization.internal.GeneratedSerializer.DefaultImpls;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Serializable
public final class ProjectilePresentation {
   @NotNull
   public static final ProjectilePresentation.Companion Companion = new ProjectilePresentation.Companion(null);
   @NotNull
   private final String weapon;
   @Nullable
   private final String ammo;
   @NotNull
   private final String visualProfile;
   @NotNull
   private final JsonObject extensions;
   @NotNull
   private static final Regex RESOURCE_ID = new Regex("[a-z0-9_.-]+:[a-z0-9_./-]+");
   @NotNull
   private static final Regex WEAPON = new Regex("[a-z0-9_.-]+:[a-z0-9_./-]+(/[A-Za-z0-9_@.-]+)?");

   public ProjectilePresentation(@NotNull String weapon, @Nullable String ammo, @NotNull String visualProfile, @NotNull JsonObject extensions) {
      Intrinsics.checkNotNullParameter(weapon, "weapon");
      Intrinsics.checkNotNullParameter(visualProfile, "visualProfile");
      Intrinsics.checkNotNullParameter(extensions, "extensions");
      super();
      this.weapon = weapon;
      this.ammo = ammo;
      this.visualProfile = visualProfile;
      this.extensions = extensions;
      CharSequence var5 = this.weapon;
      if (!WEAPON.matches(var5)) {
         int $i$a$-require-ProjectilePresentation$4 = 0;
         String var13 = "Weapon must be <entity type>/<weapon> or a gun id";
         throw new IllegalArgumentException(var13.toString());
      } else {
         boolean var10000;
         label23: {
            if (this.ammo != null) {
               var5 = this.ammo;
               if (!RESOURCE_ID.matches(var5)) {
                  var10000 = false;
                  break label23;
               }
            }

            var10000 = true;
         }

         if (!var10000) {
            int $i$a$-require-ProjectilePresentation$5 = 0;
            String var11 = "Ammo must be an item id";
            throw new IllegalArgumentException(var11.toString());
         } else {
            var5 = this.visualProfile;
            if (!RESOURCE_ID.matches(var5)) {
               int $i$a$-require-ProjectilePresentation$6 = 0;
               String var9 = "VisualProfile must be a resource id";
               throw new IllegalArgumentException(var9.toString());
            }
         }
      }
   }

   // $VF: synthetic method
   public ProjectilePresentation(String var1, String var2, String var3, JsonObject var4, int var5, DefaultConstructorMarker var6) {
      if ((var5 & 2) != 0) {
         var2 = null;
      }

      if ((var5 & 8) != 0) {
         var4 = new JsonObject();
      }

      this(var1, var2, var3, var4);
   }

   @NotNull
   public final String getWeapon() {
      return this.weapon;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("Weapon")
   public static void getWeapon$annotations() {
   }

   @Nullable
   public final String getAmmo() {
      return this.ammo;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("Ammo")
   public static void getAmmo$annotations() {
   }

   @NotNull
   public final String getVisualProfile() {
      return this.visualProfile;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("VisualProfile")
   public static void getVisualProfile$annotations() {
   }

   @NotNull
   public final JsonObject getExtensions() {
      return this.extensions;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("Extensions")
   public static void getExtensions$annotations() {
   }

   @NotNull
   public final String component1() {
      return this.weapon;
   }

   @Nullable
   public final String component2() {
      return this.ammo;
   }

   @NotNull
   public final String component3() {
      return this.visualProfile;
   }

   @NotNull
   public final JsonObject component4() {
      return this.extensions;
   }

   @NotNull
   public final ProjectilePresentation copy(@NotNull String weapon, @Nullable String ammo, @NotNull String visualProfile, @NotNull JsonObject extensions) {
      Intrinsics.checkNotNullParameter(weapon, "weapon");
      Intrinsics.checkNotNullParameter(visualProfile, "visualProfile");
      Intrinsics.checkNotNullParameter(extensions, "extensions");
      return new ProjectilePresentation(weapon, ammo, visualProfile, extensions);
   }

   // $VF: synthetic method
   public static ProjectilePresentation copy$default(ProjectilePresentation var0, String var1, String var2, String var3, JsonObject var4, int var5, Object var6) {
      if ((var5 & 1) != 0) {
         var1 = var0.weapon;
      }

      if ((var5 & 2) != 0) {
         var2 = var0.ammo;
      }

      if ((var5 & 4) != 0) {
         var3 = var0.visualProfile;
      }

      if ((var5 & 8) != 0) {
         var4 = var0.extensions;
      }

      return var0.copy(var1, var2, var3, var4);
   }

   @NotNull
   @Override
   public String toString() {
      return "ProjectilePresentation(weapon="
         + this.weapon
         + ", ammo="
         + this.ammo
         + ", visualProfile="
         + this.visualProfile
         + ", extensions="
         + this.extensions
         + ")";
   }

   @Override
   public int hashCode() {
      int result = this.weapon.hashCode();
      result = result * 31 + (this.ammo == null ? 0 : this.ammo.hashCode());
      result = result * 31 + this.visualProfile.hashCode();
      return result * 31 + this.extensions.hashCode();
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof ProjectilePresentation var2)) {
         return false;
      } else if (!Intrinsics.areEqual(this.weapon, var2.weapon)) {
         return false;
      } else if (!Intrinsics.areEqual(this.ammo, var2.ammo)) {
         return false;
      } else {
         return !Intrinsics.areEqual(this.visualProfile, var2.visualProfile) ? false : Intrinsics.areEqual(this.extensions, var2.extensions);
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(ProjectilePresentation self, CompositeEncoder output, SerialDescriptor serialDesc) {
      output.encodeStringElement(serialDesc, 0, self.weapon);
      if (output.shouldEncodeElementDefault(serialDesc, 1) ? true : self.ammo != null) {
         output.encodeNullableSerializableElement(serialDesc, 1, (SerializationStrategy)StringSerializer.INSTANCE, self.ammo);
      }

      output.encodeStringElement(serialDesc, 2, self.visualProfile);
      if (output.shouldEncodeElementDefault(serialDesc, 3) ? true : !Intrinsics.areEqual(self.extensions, new JsonObject())) {
         output.encodeSerializableElement(serialDesc, 3, (SerializationStrategy)GsonObjectSerializer.INSTANCE, self.extensions);
      }
   }

   // $VF: synthetic method
   public ProjectilePresentation(
      int seen0, String weapon, String ammo, String visualProfile, JsonObject extensions, SerializationConstructorMarker serializationConstructorMarker
   ) {
      if (5 != (5 & seen0)) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 5, ProjectilePresentation.$serializer.INSTANCE.getDescriptor());
      }

      super();
      this.weapon = weapon;
      if ((seen0 & 2) == 0) {
         this.ammo = null;
      } else {
         this.ammo = ammo;
      }

      this.visualProfile = visualProfile;
      if ((seen0 & 8) == 0) {
         this.extensions = new JsonObject();
      } else {
         this.extensions = extensions;
      }

      CharSequence var7 = this.weapon;
      if (!WEAPON.matches(var7)) {
         int $i$a$-require-ProjectilePresentation$4 = 0;
         String var15 = "Weapon must be <entity type>/<weapon> or a gun id";
         throw new IllegalArgumentException(var15.toString());
      } else {
         boolean var10000;
         label35: {
            if (this.ammo != null) {
               var7 = this.ammo;
               if (!RESOURCE_ID.matches(var7)) {
                  var10000 = false;
                  break label35;
               }
            }

            var10000 = true;
         }

         if (!var10000) {
            int $i$a$-require-ProjectilePresentation$5 = 0;
            String var13 = "Ammo must be an item id";
            throw new IllegalArgumentException(var13.toString());
         } else {
            var7 = this.visualProfile;
            if (!RESOURCE_ID.matches(var7)) {
               int $i$a$-require-ProjectilePresentation$6 = 0;
               String var11 = "VisualProfile must be a resource id";
               throw new IllegalArgumentException(var11.toString());
            }
         }
      }
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<ProjectilePresentation> {
      @NotNull
      public static final ProjectilePresentation.$serializer INSTANCE = new ProjectilePresentation.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull ProjectilePresentation value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         ProjectilePresentation.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final ProjectilePresentation deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         int var5 = 0;
         String var6 = null;
         String var7 = null;
         String var8 = null;
         JsonObject var9 = null;
         CompositeDecoder var10 = decoder.beginStructure(var2);
         if (var10.decodeSequentially()) {
            var6 = var10.decodeStringElement(var2, 0);
            var5 |= 1;
            var7 = (String)var10.decodeNullableSerializableElement(var2, 1, (DeserializationStrategy)StringSerializer.INSTANCE, var7);
            var5 |= 2;
            var8 = var10.decodeStringElement(var2, 2);
            var5 |= 4;
            var9 = (JsonObject)var10.decodeSerializableElement(var2, 3, (DeserializationStrategy)GsonObjectSerializer.INSTANCE, var9);
            var5 |= 8;
         } else {
            while (var3) {
               int var4 = var10.decodeElementIndex(var2);
               switch (var4) {
                  case -1:
                     var3 = false;
                     break;
                  case 0:
                     var6 = var10.decodeStringElement(var2, 0);
                     var5 |= 1;
                     break;
                  case 1:
                     var7 = (String)var10.decodeNullableSerializableElement(var2, 1, (DeserializationStrategy)StringSerializer.INSTANCE, var7);
                     var5 |= 2;
                     break;
                  case 2:
                     var8 = var10.decodeStringElement(var2, 2);
                     var5 |= 4;
                     break;
                  case 3:
                     var9 = (JsonObject)var10.decodeSerializableElement(var2, 3, (DeserializationStrategy)GsonObjectSerializer.INSTANCE, var9);
                     var5 |= 8;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var10.endStructure(var2);
         return new ProjectilePresentation(var5, var6, var7, var8, var9, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         return new KSerializer[]{
            StringSerializer.INSTANCE,
            BuiltinSerializersKt.getNullable((KSerializer)StringSerializer.INSTANCE),
            StringSerializer.INSTANCE,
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
         this.serialize(encoder, (ProjectilePresentation)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.data.projectile.ProjectilePresentation", INSTANCE, 4
         );
         var0.addElement("Weapon", false);
         var0.addElement("Ammo", true);
         var0.addElement("VisualProfile", false);
         var0.addElement("Extensions", true);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<ProjectilePresentation> serializer() {
         return (KSerializer<ProjectilePresentation>)ProjectilePresentation.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
