package com.atsuishio.superbwarfare.client;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.network.message.send.VehicleActionInputMessage;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmOverloads;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@OnlyIn(Dist.CLIENT)
public final class VehicleActionInputClient {
   @NotNull
   public static final VehicleActionInputClient INSTANCE = new VehicleActionInputClient();
   @NotNull
   private static final LinkedHashMap<ResourceLocation, VehicleActionInputClient.ContextState> contexts = new LinkedHashMap<>();
   private static int sequence;

   private VehicleActionInputClient() {
   }

   @JvmStatic
   @JvmOverloads
   public static final void sync(@NotNull VehicleEntity vehicle, @NotNull ResourceLocation actionId, boolean held, @NotNull String contextKey) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(actionId, "actionId");
      Intrinsics.checkNotNullParameter(contextKey, "contextKey");
      int levelIdentity = System.identityHashCode(vehicle.level());
      Map $this$filterValues$iv = contexts;
      int $i$f$filterValues = 0;
      LinkedHashMap result$iv = new LinkedHashMap();

      for (Entry entry$iv : $this$filterValues$iv.entrySet()) {
         VehicleActionInputClient.ContextState it = (VehicleActionInputClient.ContextState)entry$iv.getValue();
         int $i$a$_filterValues_VehicleActionInputClient$sync$stale$1 = 0;
         if (it.getContext().getLevelIdentity() != levelIdentity
            || !Intrinsics.areEqual(it.getContext().getDimension(), vehicle.level().dimension().location().toString())
            || it.getContext().getVehicleId() != vehicle.getId()
            || !Intrinsics.areEqual(it.getContext().getVehicleUuid(), vehicle.getUUID())) {
            result$iv.put(entry$iv.getKey(), entry$iv.getValue());
         }
      }

      List stale = CollectionsKt.toList(result$iv.keySet());
      Iterable var13 = stale;
      Function1 action$iv = (Function1)(new Function1<ResourceLocation, Unit>(INSTANCE) {
         public final void invoke(ResourceLocation p0) {
            Intrinsics.checkNotNullParameter(p0, "p0");
            VehicleActionInputClient.clear(p0);
         }

         // $VF: synthetic method
         // $VF: bridge method
         public Object invoke(Object p1) {
            this.invoke((ResourceLocation)p1);
            return Unit.INSTANCE;
         }
      });
      int $i$f$forEach = 0;

      for (Object element$iv : var13) {
         action$iv.invoke(element$iv);
      }

      String var10003 = vehicle.level().dimension().location().toString();
      Intrinsics.checkNotNullExpressionValue(var10003, "toString(...)");
      int var10004 = vehicle.getId();
      UUID var10005 = vehicle.getUUID();
      Intrinsics.checkNotNullExpressionValue(var10005, "getUUID(...)");
      VehicleActionInputClient.Context nextContext = new VehicleActionInputClient.Context(levelIdentity, var10003, var10004, var10005, actionId, contextKey);
      VehicleActionInputClient.ContextState previous = contexts.get(actionId);
      if (previous != null && !Intrinsics.areEqual(previous.getContext(), nextContext)) {
         contexts.remove(actionId);
         if (previous.getLastHeld()) {
            INSTANCE.send(previous.getContext(), false);
         }
      }

      Map $this$getOrPut$iv = contexts;
      int $i$f$getOrPut = 0;
      Object value$iv = $this$getOrPut$iv.get(actionId);
      Object var10000;
      if (value$iv == null) {
         int $i$a$_getOrPut_VehicleActionInputClient$sync$state$1 = 0;
         Object answer$iv = new VehicleActionInputClient.ContextState(nextContext, false);
         $this$getOrPut$iv.put(actionId, answer$iv);
         var10000 = answer$iv;
      } else {
         var10000 = value$iv;
      }

      VehicleActionInputClient.ContextState state = (VehicleActionInputClient.ContextState)var10000;
      if (state.getLastHeld() != held) {
         INSTANCE.send(state.getContext(), held);
         state.setLastHeld(held);
      }
   }

   // $VF: synthetic method
   public static void sync$default(VehicleEntity var0, ResourceLocation var1, boolean var2, String var3, int var4, Object var5) {
      if ((var4 & 8) != 0) {
         var3 = "";
      }

      sync(var0, var1, var2, var3);
   }

   @JvmStatic
   public static final void clear() {
      Set var10000 = contexts.keySet();
      Intrinsics.checkNotNullExpressionValue(var10000, "<get-keys>(...)");
      Iterable $this$forEach$iv = CollectionsKt.toList(var10000);
      Function1 action$iv = (Function1)(new Function1<ResourceLocation, Unit>(INSTANCE) {
         public final void invoke(ResourceLocation p0) {
            Intrinsics.checkNotNullParameter(p0, "p0");
            VehicleActionInputClient.clear(p0);
         }

         // $VF: synthetic method
         // $VF: bridge method
         public Object invoke(Object p1) {
            this.invoke((ResourceLocation)p1);
            return Unit.INSTANCE;
         }
      });
      int $i$f$forEach = 0;

      for (Object element$iv : $this$forEach$iv) {
         action$iv.invoke(element$iv);
      }
   }

   @JvmStatic
   public static final void clear(@NotNull ResourceLocation actionId) {
      Intrinsics.checkNotNullParameter(actionId, "actionId");
      VehicleActionInputClient.ContextState var10000 = contexts.remove(actionId);
      if (var10000 != null) {
         VehicleActionInputClient.ContextState state = var10000;
         if (state.getLastHeld()) {
            INSTANCE.send(state.getContext(), false);
         }
      }
   }

   private final void send(VehicleActionInputClient.Context context, boolean held) {
      sequence++;
      int var10002 = context.getVehicleId();
      String var10003 = context.getActionId().toString();
      Intrinsics.checkNotNullExpressionValue(var10003, "toString(...)");
      MinecraftUtil.sendPacketToServer(new VehicleActionInputMessage(var10002, var10003, sequence, held));
   }

   @JvmStatic
   @JvmOverloads
   public static final void sync(@NotNull VehicleEntity vehicle, @NotNull ResourceLocation actionId, boolean held) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(actionId, "actionId");
      sync$default(vehicle, actionId, held, null, 8, null);
   }

      private static final class Context {
      private final int levelIdentity;
      @NotNull
      private final String dimension;
      private final int vehicleId;
      @NotNull
      private final UUID vehicleUuid;
      @NotNull
      private final ResourceLocation actionId;
      @NotNull
      private final String contextKey;

      public Context(
         int levelIdentity, @NotNull String dimension, int vehicleId, @NotNull UUID vehicleUuid, @NotNull ResourceLocation actionId, @NotNull String contextKey
      ) {
         Intrinsics.checkNotNullParameter(dimension, "dimension");
         Intrinsics.checkNotNullParameter(vehicleUuid, "vehicleUuid");
         Intrinsics.checkNotNullParameter(actionId, "actionId");
         Intrinsics.checkNotNullParameter(contextKey, "contextKey");
         super();
         this.levelIdentity = levelIdentity;
         this.dimension = dimension;
         this.vehicleId = vehicleId;
         this.vehicleUuid = vehicleUuid;
         this.actionId = actionId;
         this.contextKey = contextKey;
      }

      public final int getLevelIdentity() {
         return this.levelIdentity;
      }

      @NotNull
      public final String getDimension() {
         return this.dimension;
      }

      public final int getVehicleId() {
         return this.vehicleId;
      }

      @NotNull
      public final UUID getVehicleUuid() {
         return this.vehicleUuid;
      }

      @NotNull
      public final ResourceLocation getActionId() {
         return this.actionId;
      }

      @NotNull
      public final String getContextKey() {
         return this.contextKey;
      }

      public final int component1() {
         return this.levelIdentity;
      }

      @NotNull
      public final String component2() {
         return this.dimension;
      }

      public final int component3() {
         return this.vehicleId;
      }

      @NotNull
      public final UUID component4() {
         return this.vehicleUuid;
      }

      @NotNull
      public final ResourceLocation component5() {
         return this.actionId;
      }

      @NotNull
      public final String component6() {
         return this.contextKey;
      }

      @NotNull
      public final VehicleActionInputClient.Context copy(
         int levelIdentity, @NotNull String dimension, int vehicleId, @NotNull UUID vehicleUuid, @NotNull ResourceLocation actionId, @NotNull String contextKey
      ) {
         Intrinsics.checkNotNullParameter(dimension, "dimension");
         Intrinsics.checkNotNullParameter(vehicleUuid, "vehicleUuid");
         Intrinsics.checkNotNullParameter(actionId, "actionId");
         Intrinsics.checkNotNullParameter(contextKey, "contextKey");
         return new VehicleActionInputClient.Context(levelIdentity, dimension, vehicleId, vehicleUuid, actionId, contextKey);
      }

      // $VF: synthetic method
      public static VehicleActionInputClient.Context copy$default(
         VehicleActionInputClient.Context var0, int var1, String var2, int var3, UUID var4, ResourceLocation var5, String var6, int var7, Object var8
      ) {
         if ((var7 & 1) != 0) {
            var1 = var0.levelIdentity;
         }

         if ((var7 & 2) != 0) {
            var2 = var0.dimension;
         }

         if ((var7 & 4) != 0) {
            var3 = var0.vehicleId;
         }

         if ((var7 & 8) != 0) {
            var4 = var0.vehicleUuid;
         }

         if ((var7 & 16) != 0) {
            var5 = var0.actionId;
         }

         if ((var7 & 32) != 0) {
            var6 = var0.contextKey;
         }

         return var0.copy(var1, var2, var3, var4, var5, var6);
      }

      @NotNull
      @Override
      public String toString() {
         return "Context(levelIdentity="
            + this.levelIdentity
            + ", dimension="
            + this.dimension
            + ", vehicleId="
            + this.vehicleId
            + ", vehicleUuid="
            + this.vehicleUuid
            + ", actionId="
            + this.actionId
            + ", contextKey="
            + this.contextKey
            + ")";
      }

      @Override
      public int hashCode() {
         int result = Integer.hashCode(this.levelIdentity);
         result = result * 31 + this.dimension.hashCode();
         result = result * 31 + Integer.hashCode(this.vehicleId);
         result = result * 31 + this.vehicleUuid.hashCode();
         result = result * 31 + this.actionId.hashCode();
         return result * 31 + this.contextKey.hashCode();
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VehicleActionInputClient.Context var2)) {
            return false;
         } else if (this.levelIdentity != var2.levelIdentity) {
            return false;
         } else if (!Intrinsics.areEqual(this.dimension, var2.dimension)) {
            return false;
         } else if (this.vehicleId != var2.vehicleId) {
            return false;
         } else if (!Intrinsics.areEqual(this.vehicleUuid, var2.vehicleUuid)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.actionId, var2.actionId) ? false : Intrinsics.areEqual(this.contextKey, var2.contextKey);
         }
      }
   }

      private static final class ContextState {
      @NotNull
      private final VehicleActionInputClient.Context context;
      private boolean lastHeld;

      public ContextState(@NotNull VehicleActionInputClient.Context context, boolean lastHeld) {
         Intrinsics.checkNotNullParameter(context, "context");
         super();
         this.context = context;
         this.lastHeld = lastHeld;
      }

      @NotNull
      public final VehicleActionInputClient.Context getContext() {
         return this.context;
      }

      public final boolean getLastHeld() {
         return this.lastHeld;
      }

      public final void setLastHeld(boolean var1) {
         this.lastHeld = <set-?>;
      }

      @NotNull
      public final VehicleActionInputClient.Context component1() {
         return this.context;
      }

      public final boolean component2() {
         return this.lastHeld;
      }

      @NotNull
      public final VehicleActionInputClient.ContextState copy(@NotNull VehicleActionInputClient.Context context, boolean lastHeld) {
         Intrinsics.checkNotNullParameter(context, "context");
         return new VehicleActionInputClient.ContextState(context, lastHeld);
      }

      // $VF: synthetic method
      public static VehicleActionInputClient.ContextState copy$default(
         VehicleActionInputClient.ContextState var0, VehicleActionInputClient.Context var1, boolean var2, int var3, Object var4
      ) {
         if ((var3 & 1) != 0) {
            var1 = var0.context;
         }

         if ((var3 & 2) != 0) {
            var2 = var0.lastHeld;
         }

         return var0.copy(var1, var2);
      }

      @NotNull
      @Override
      public String toString() {
         return "ContextState(context=" + this.context + ", lastHeld=" + this.lastHeld + ")";
      }

      @Override
      public int hashCode() {
         int result = this.context.hashCode();
         return result * 31 + Boolean.hashCode(this.lastHeld);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VehicleActionInputClient.ContextState var2)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.context, var2.context) ? false : this.lastHeld == var2.lastHeld;
         }
      }
   }
}
