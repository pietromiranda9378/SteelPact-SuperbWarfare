package com.atsuishio.superbwarfare.api.projectile;

import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class PresentationIdCodec {
   @NotNull
   public static final PresentationIdCodec INSTANCE = new PresentationIdCodec();
   @NotNull
   public static final String SAVE_KEY = "SbwPresentationId";

   private PresentationIdCodec() {
   }

   @JvmStatic
   public static final void writeSpawn(@Nullable ResourceLocation id, @NotNull FriendlyByteBuf buffer) {
      Intrinsics.checkNotNullParameter(buffer, "buffer");
      buffer.writeBoolean(id != null);
      if (id != null) {
         buffer.writeResourceLocation(id);
      }
   }

   @JvmStatic
   @Nullable
   public static final ResourceLocation readSpawn(@NotNull FriendlyByteBuf buffer) {
      Intrinsics.checkNotNullParameter(buffer, "buffer");
      return buffer.readBoolean() ? buffer.readResourceLocation() : null;
   }

   @JvmStatic
   public static final void write(@Nullable ResourceLocation id, @NotNull CompoundTag compound) {
      Intrinsics.checkNotNullParameter(compound, "compound");
      if (id != null) {
         compound.putString("SbwPresentationId", id.toString());
      }
   }

   @JvmStatic
   @Nullable
   public static final ResourceLocation read(@NotNull CompoundTag compound) {
      Intrinsics.checkNotNullParameter(compound, "compound");
      return compound.contains("SbwPresentationId", 8) ? ResourceLocation.tryParse(compound.getString("SbwPresentationId")) : null;
   }
}
