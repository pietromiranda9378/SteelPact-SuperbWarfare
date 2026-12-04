package com.atsuishio.superbwarfare.serialization;

import com.atsuishio.superbwarfare.data.ModColor;
import com.atsuishio.superbwarfare.data.ModColorSerializer;
import com.atsuishio.superbwarfare.data.vehicle.subdata.CollisionLevel;
import com.atsuishio.superbwarfare.serialization.kserializer.BlockPosSerializer;
import com.atsuishio.superbwarfare.serialization.kserializer.GsonObjectSerializer;
import com.atsuishio.superbwarfare.serialization.kserializer.ResourceLocationSerializer;
import com.atsuishio.superbwarfare.serialization.kserializer.SoundEventSerializer;
import com.atsuishio.superbwarfare.serialization.kserializer.TagSerializer;
import com.atsuishio.superbwarfare.serialization.kserializer.UUIDSerializer;
import com.atsuishio.superbwarfare.serialization.kserializer.Vec2Serializer;
import com.atsuishio.superbwarfare.serialization.kserializer.Vec3Serializer;
import com.atsuishio.superbwarfare.serialization.kserializer.Vector3fSerializer;
import com.google.gson.JsonObject;
import java.util.UUID;
import kotlin.jvm.internal.Reflection;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.modules.SerializersModule;
import kotlinx.serialization.modules.SerializersModuleBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3f;

public final class SerializersModuleKt {
   @NotNull
   private static final SerializersModule serializersModule;

   @NotNull
   public static final SerializersModule getSerializersModule() {
      return serializersModule;
   }

   static {
      int $i$f$SerializersModule = 0;
      SerializersModuleBuilder builder$iv = new SerializersModuleBuilder();
      int $i$a$_SerializersModule_SerializersModuleKt$serializersModule$1 = 0;
      KSerializer serializer$iv = BlockPosSerializer.INSTANCE;
      int $i$f$contextual = 0;
      builder$iv.contextual(Reflection.getOrCreateKotlinClass(BlockPos.class), serializer$iv);
      serializer$iv = ResourceLocationSerializer.INSTANCE;
      $i$f$contextual = 0;
      builder$iv.contextual(Reflection.getOrCreateKotlinClass(ResourceLocation.class), serializer$iv);
      serializer$iv = GsonObjectSerializer.INSTANCE;
      $i$f$contextual = 0;
      builder$iv.contextual(Reflection.getOrCreateKotlinClass(JsonObject.class), serializer$iv);
      serializer$iv = SoundEventSerializer.INSTANCE;
      $i$f$contextual = 0;
      builder$iv.contextual(Reflection.getOrCreateKotlinClass(SoundEvent.class), serializer$iv);
      serializer$iv = TagSerializer.INSTANCE;
      $i$f$contextual = 0;
      builder$iv.contextual(Reflection.getOrCreateKotlinClass(Tag.class), serializer$iv);
      serializer$iv = UUIDSerializer.INSTANCE;
      $i$f$contextual = 0;
      builder$iv.contextual(Reflection.getOrCreateKotlinClass(UUID.class), serializer$iv);
      serializer$iv = Vec3Serializer.INSTANCE;
      $i$f$contextual = 0;
      builder$iv.contextual(Reflection.getOrCreateKotlinClass(Vec3.class), serializer$iv);
      serializer$iv = Vector3fSerializer.INSTANCE;
      $i$f$contextual = 0;
      builder$iv.contextual(Reflection.getOrCreateKotlinClass(Vector3f.class), serializer$iv);
      serializer$iv = Vec2Serializer.INSTANCE;
      $i$f$contextual = 0;
      builder$iv.contextual(Reflection.getOrCreateKotlinClass(Vec2.class), serializer$iv);
      serializer$iv = CollisionLevel.LimitSerializer.INSTANCE;
      $i$f$contextual = 0;
      builder$iv.contextual(Reflection.getOrCreateKotlinClass(CollisionLevel.Limit.class), serializer$iv);
      serializer$iv = ModColorSerializer.INSTANCE;
      $i$f$contextual = 0;
      builder$iv.contextual(Reflection.getOrCreateKotlinClass(ModColor.class), serializer$iv);
      serializersModule = builder$iv.build();
   }
}
