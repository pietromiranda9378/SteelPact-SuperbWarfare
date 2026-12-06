package com.atsuishio.superbwarfare.client.screens;

import com.atsuishio.superbwarfare.inventory.menu.FuMO25Menu;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import com.atsuishio.superbwarfare.tools.SeekTool;
import java.util.List;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.Camera;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent.ClientTickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(value = Dist.CLIENT, bus = Bus.FORGE)
public final class FuMO25ScreenHelper {
   @NotNull
   public static final FuMO25ScreenHelper INSTANCE = new FuMO25ScreenHelper();
   public static final int TOLERANCE_DISTANCE_SQR = 256;
   @Nullable
   private static BlockPos pos;
   @Nullable
   private static List<? extends Entity> entities;

   private FuMO25ScreenHelper() {
   }

   @Nullable
   public static final BlockPos getPos() {
      return pos;
   }

   public static final void setPos(@Nullable BlockPos value) {
      pos = value;
   }

   /** @deprecated */
   // $VF: synthetic method
   @JvmStatic
   public static void getPos$annotations() {
   }

   @Nullable
   public static final List<Entity> getEntities() {
      return (List<Entity>)(Object)((List<Entity>)(Object)(entities));
   }

   public static final void setEntities(@Nullable List<? extends Entity> value) {
      entities = value;
   }

   /** @deprecated */
   // $VF: synthetic method
   @JvmStatic
   public static void getEntities$annotations() {
   }

   @SubscribeEvent
   public static void __sub_onClientTick_1(@NotNull ClientTickEvent event) {
      INSTANCE.onClientTick(event);
   }

   public final void onClientTick(@NotNull ClientTickEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (event.side == LogicalSide.CLIENT) {
         if (event.phase == Phase.END) {
            LocalPlayer var10000 = MinecraftUtil.getMc().player;
            if (var10000 != null) {
               LocalPlayer player = var10000;
               Camera camera = MinecraftUtil.getMc().gameRenderer.getMainCamera();
               Vec3 cameraPos = camera.getPosition();
               AbstractContainerMenu var7 = player.containerMenu;
               FuMO25Menu var8 = var7 instanceof FuMO25Menu ? (FuMO25Menu)var7 : null;
               if ((var7 instanceof FuMO25Menu ? (FuMO25Menu)var7 : null) != null) {
                  FuMO25Menu menu = var8;
                  if (pos != null) {
                     BlockPos var9 = pos;
                     Intrinsics.checkNotNull(pos);
                     if (var9.distToCenterSqr((Position)cameraPos) > 256.0) {
                        pos = BlockPos.containing((Position)cameraPos);
                     }

                     if (menu.getEnergy() <= 0L) {
                        resetEntities();
                     } else {
                        long funcType = menu.getFuncType();
                        entities = SeekTool.getEntitiesWithinRange(pos, player.level(), funcType == 1L ? 128.0 : 96.0);
                     }
                  }
               }
            }
         }
      }
   }

   @JvmStatic
   public static final void resetEntities() {
      if (entities != null) {
         entities = null;
      }
   }
}
