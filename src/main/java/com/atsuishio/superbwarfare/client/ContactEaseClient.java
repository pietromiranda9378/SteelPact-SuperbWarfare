package com.atsuishio.superbwarfare.client;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.api.projectile.BulletHitBox;
import com.atsuishio.superbwarfare.api.projectile.ContactEase;
import com.atsuishio.superbwarfare.api.projectile.SmoothedBallisticProjectile;
import com.atsuishio.superbwarfare.entity.projectile.ProjectileEntity;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public final class ContactEaseClient {
   @NotNull
   public static final ContactEaseClient INSTANCE = new ContactEaseClient();
   @NotNull
   private static final LinkedHashMap<Integer, ContactEaseClient.Seen> seen = new LinkedHashMap<Integer, ContactEaseClient.Seen>() {
      @Override
      protected boolean removeEldestEntry(Entry<Integer, ContactEaseClient.Seen> eldest) {
         return this.size() > 4096;
      }

      // $VF: bridge method
      public boolean containsValue(ContactEaseClient.Seen p0) {
         return super.containsValue(p0);
      }

      // $VF: bridge method
      @Override
      public final boolean containsValue(Object value) {
         return !(value instanceof ContactEaseClient.Seen) ? false : this.containsValue((ContactEaseClient.Seen)value);
      }

      // $VF: bridge method
      public ContactEaseClient.Seen get(Integer p0) {
         return (ContactEaseClient.Seen)super.get(p0);
      }

      // $VF: synthetic method
      // $VF: bridge method
      @Override
      public final Object get(Object key) {
         return !(key instanceof Integer) ? null : this.get((Integer)key);
      }

      // $VF: bridge method
      public final ContactEaseClient.Seen get(Object key) {
         return !(key instanceof Integer) ? null : this.get((Integer)key);
      }

      // $VF: bridge method
      public ContactEaseClient.Seen getOrDefault(Integer p0, ContactEaseClient.Seen p1) {
         return super.getOrDefault(p0, p1);
      }

      // $VF: synthetic method
      // $VF: bridge method
      @Override
      public final Object getOrDefault(Object key, Object defaultValue) {
         return !(key instanceof Integer) ? defaultValue : this.getOrDefault((Integer)key, (ContactEaseClient.Seen)defaultValue);
      }

      // $VF: bridge method
      public final ContactEaseClient.Seen getOrDefault(Object key, ContactEaseClient.Seen defaultValue) {
         return !(key instanceof Integer) ? defaultValue : this.getOrDefault((Integer)key, defaultValue);
      }

      // $VF: bridge method
      public Collection<ContactEaseClient.Seen> getValues() {
         return super.values();
      }

      // $VF: bridge method
      @Override
      public final Collection<ContactEaseClient.Seen> values() {
         return this.getValues();
      }

      // $VF: bridge method
      public int getSize() {
         return super.size();
      }

      // $VF: bridge method
      @Override
      public final int size() {
         return this.getSize();
      }

      // $VF: bridge method
      public boolean containsKey(Integer p0) {
         return super.containsKey(p0);
      }

      // $VF: bridge method
      @Override
      public final boolean containsKey(Object key) {
         return !(key instanceof Integer) ? false : this.containsKey((Integer)key);
      }

      // $VF: bridge method
      public ContactEaseClient.Seen remove(Integer p0) {
         return (ContactEaseClient.Seen)super.remove(p0);
      }

      // $VF: synthetic method
      // $VF: bridge method
      @Override
      public final Object remove(Object key) {
         return !(key instanceof Integer) ? null : this.remove((Integer)key);
      }

      // $VF: bridge method
      public final ContactEaseClient.Seen remove(Object key) {
         return !(key instanceof Integer) ? null : this.remove((Integer)key);
      }

      // $VF: bridge method
      public boolean remove(Integer p0, ContactEaseClient.Seen p1) {
         return super.remove(p0, p1);
      }

      // $VF: bridge method
      @Override
      public final boolean remove(Object key, Object value) {
         if (!(key instanceof Integer)) {
            return false;
         } else {
            return !(value instanceof ContactEaseClient.Seen) ? false : this.remove((Integer)key, (ContactEaseClient.Seen)value);
         }
      }

      // $VF: bridge method
      public Set<Entry<Integer, ContactEaseClient.Seen>> getEntries() {
         return super.entrySet();
      }

      // $VF: bridge method
      @Override
      public final Set<Entry<Integer, ContactEaseClient.Seen>> entrySet() {
         return this.getEntries();
      }

      // $VF: bridge method
      public Set<Integer> getKeys() {
         return super.keySet();
      }

      // $VF: bridge method
      @Override
      public final Set<Integer> keySet() {
         return this.getKeys();
      }
   };
   @NotNull
   private static final HashSet<UUID> latencyUnknown = new HashSet<>();
   private static final double BODY_REACH = 1.5;

   private ContactEaseClient() {
   }

   @JvmStatic
   public static final void predictionArrived(
      @NotNull Level level, @NotNull Entity round, @NotNull SmoothedBallisticProjectile sync, int step, @NotNull Vec3 point
   ) {
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(round, "round");
      Intrinsics.checkNotNullParameter(sync, "sync");
      Intrinsics.checkNotNullParameter(point, "point");
      Entity body = INSTANCE.bodyAt(level, round, sync, point);
      Integer serverStep = sync.clientServerStep();
      if (body != null && serverStep != null) {
         seen.put(round.getId(), new ContactEaseClient.Seen(step, body.getId(), INSTANCE.lastMove(body), Math.max(1, step - (serverStep + 1))));
      } else {
         seen.remove(round.getId());
      }
   }

   @JvmStatic
   public static final void exactPointArrived(@NotNull Level level, @NotNull Entity round, @NotNull SmoothedBallisticProjectile sync) {
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(round, "round");
      Intrinsics.checkNotNullParameter(sync, "sync");
      ContactEaseClient.Seen prediction = (ContactEaseClient.Seen)seen.remove(round.getId());
      ContactEase.Stop var10000 = sync.clientContactStop();
      if (var10000 != null) {
         ContactEase.Stop stop = var10000;
         ContactEaseClient.Seen var14;
         if (prediction != null) {
            int $i$a$_takeIf_ContactEaseClient$exactPointArrived$atPrediction$1 = 0;
            var14 = stop.fromPrediction && prediction.getStep() == stop.step ? prediction : null;
         } else {
            var14 = null;
         }

         ContactEaseClient.Seen atPrediction = var14;
         Entity var15;
         if (stop.fromPrediction) {
            if (atPrediction != null) {
               int $i$a$_let_ContactEaseClient$exactPointArrived$body$1 = 0;
               var15 = level.getEntity(atPrediction.getBodyId());
            } else {
               var15 = null;
            }
         } else {
            var15 = level.getEntity(stop.entityId);
         }

         Entity body = var15;
         Vec3 var16;
         if (body != null) {
            ContactEaseClient var13 = INSTANCE;
            int $i$a$_let_ContactEaseClient$exactPointArrived$velocityNow$1 = 0;
            var16 = var13.lastMove(body);
         } else {
            var16 = null;
         }

         Vec3 velocityNow = var16;
         ContactEase.Allowance var17 = ContactEase.allowance(
            stop,
            round instanceof ProjectileEntity,
            INSTANCE.otherPlayerPingTicks(level, sync),
            velocityNow != null ? velocityNow.length() : 0.0,
            atPrediction != null ? atPrediction.getVelocity() : null,
            velocityNow,
            atPrediction != null ? atPrediction.getTicksAhead() : 1
         );
         if (var17 != null) {
            ContactEase.Allowance allowance = var17;
            ProjectileDrawReport var18 = ProjectileDrawReport.INSTANCE;
            UUID var10001 = round.getUUID();
            Intrinsics.checkNotNullExpressionValue(var10001, "getUUID(...)");
            var18.expectEase(var10001, allowance, System.nanoTime());
         }
      }
   }

   @JvmStatic
   public static final void clear() {
      seen.clear();
      latencyUnknown.clear();
   }

   private final Integer otherPlayerPingTicks(Level level, SmoothedBallisticProjectile sync) {
      Integer var10000 = sync.clientShooterId();
      Entity var9;
      if (var10000 != null) {
         int it = var10000.intValue();
         int $i$a$_let_ContactEaseClient$otherPlayerPingTicks$shooter$1 = 0;
         var9 = level.getEntity(it);
      } else {
         var9 = null;
      }

      Entity info = var9;
      Player var10 = info instanceof Player ? (Player)info : null;
      if ((info instanceof Player ? (Player)info : null) == null) {
         return null;
      } else {
         Player shooter = var10;
         Minecraft minecraft = Minecraft.getInstance();
         if (shooter == minecraft.player) {
            return null;
         } else {
            ClientPacketListener var11 = minecraft.getConnection();
            PlayerInfo infox = var11 != null ? var11.getPlayerInfo(shooter.getUUID()) : null;
            if (infox == null) {
               if (latencyUnknown.add(shooter.getUUID())) {
                  Mod.LOGGER
                     .warn(
                        "[SBW PROJECTILE] No tab-list entry for player {} ({}): its latency is unknown, its shots get no lag-compensation allowance (moves back stay the ERROR)",
                        shooter.getName().getString(),
                        shooter.getUUID()
                     );
               }

               return null;
            } else {
               return BulletHitBox.pingTicks(infox.getLatency());
            }
         }
      }
   }

   private final Entity bodyAt(Level level, Entity round, SmoothedBallisticProjectile sync, Vec3 point) {
      Integer shooterId = sync.clientShooterId();
      Entity best = null;
      double bestDistance = 1.5;

      for (Entity e : level.getEntities(round, new AABB(point, point).inflate(3.5), _a0 -> ContactEaseClient.bodyAt$lambda$4(tmp0, _a0))) {
         if (shooterId == null || e.getId() != shooterId) {
            AABB var10001 = e.getBoundingBox();
            Intrinsics.checkNotNullExpressionValue(var10001, "getBoundingBox(...)");
            double d = this.distanceToBox(var10001, point);
            if (d <= bestDistance) {
               best = e;
               bestDistance = d;
            }
         }
      }

      return best;
   }

   private final double distanceToBox(AABB box, Vec3 p) {
      double dx = Math.max(box.minX - p.x, Math.max(0.0, p.x - box.maxX));
      double dy = Math.max(box.minY - p.y, Math.max(0.0, p.y - box.maxY));
      double dz = Math.max(box.minZ - p.z, Math.max(0.0, p.z - box.maxZ));
      return Math.sqrt(dx * dx + dy * dy + dz * dz);
   }

   private final Vec3 lastMove(Entity e) {
      return new Vec3(e.getX() - e.xOld, e.getY() - e.yOld, e.getZ() - e.zOld);
   }

   private static final boolean bodyAt$lambda$3(Entity it) {
      return it.isPickable() && !it.isSpectator() && it.isAlive();
   }

   private static final boolean bodyAt$lambda$4(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (Boolean)$tmp0.invoke(p0);
   }

      private static final class Seen {
      private final int step;
      private final int bodyId;
      @NotNull
      private final Vec3 velocity;
      private final int ticksAhead;

      public Seen(int step, int bodyId, @NotNull Vec3 velocity, int ticksAhead) {
         super();
         Intrinsics.checkNotNullParameter(velocity, "velocity");
         this.step = step;
         this.bodyId = bodyId;
         this.velocity = velocity;
         this.ticksAhead = ticksAhead;
      }

      public final int getStep() {
         return this.step;
      }

      public final int getBodyId() {
         return this.bodyId;
      }

      @NotNull
      public final Vec3 getVelocity() {
         return this.velocity;
      }

      public final int getTicksAhead() {
         return this.ticksAhead;
      }
   }
}
