package com.atsuishio.superbwarfare.data.gun;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import com.atsuishio.superbwarfare.tools.InventoryTool;

/**
 * Dynamic per-ammo-type pool for mixed vehicle/aircraft/helicopter projectile belts.
 *
 * <p>Tracks exact loaded counts and partial-belt leftovers ("Buffer") per distinct physical
 * {@code ConsumptionItem} inside {@code GunData.gunDataTag["MixedBeltPool"]}. When one ammo type
 * runs dry mid-combat, {@link #resolveNextRoundWithSkip} skips empty slots and continues firing
 * remaining types without locking the weapon. Withdraw refunds exact remaining whole items per
 * type with zero conversion or duplication.</p>
 */
public final class MixedBeltAmmoPool {
   public static final String TAG_ROOT = "MixedBeltPool";
   private static final String TAG_LOADED = "Loaded";
   private static final String TAG_BUFFER = "Buffer";
   private static final String TAG_NOTIFIED = "NotifiedEmpty";

   private MixedBeltAmmoPool() {
   }

   public static final class SkipResolution {
      @NotNull public final ProjectileBeltRound round;
      @NotNull public final String itemId;
      public final int effectiveOffset;
      public final boolean skipped;

      public SkipResolution(@NotNull ProjectileBeltRound round, @NotNull String itemId, int effectiveOffset, boolean skipped) {
         this.round = round;
         this.itemId = itemId;
         this.effectiveOffset = effectiveOffset;
         this.skipped = skipped;
      }
   }

   public static final class HudEntry {
      @NotNull public final String itemId;
      @NotNull public final String shortLabel;
      public final int loaded;
      public final int buffer;

      public HudEntry(@NotNull String itemId, @NotNull String shortLabel, int loaded, int buffer) {
         this.itemId = itemId;
         this.shortLabel = shortLabel;
         this.loaded = loaded;
         this.buffer = buffer;
      }
   }

   @Nullable
   private static CompoundTag rootOrNull(@NotNull GunData data) {
      return data.gunDataTag.contains(TAG_ROOT, 10) ? data.gunDataTag.getCompound(TAG_ROOT) : null;
   }

   @NotNull
   private static CompoundTag rootOrCreate(@NotNull GunData data) {
      if (!data.gunDataTag.contains(TAG_ROOT, 10)) {
         data.gunDataTag.put(TAG_ROOT, new CompoundTag());
      }
      return data.gunDataTag.getCompound(TAG_ROOT);
   }

   @NotNull
   private static CompoundTag subTag(@NotNull CompoundTag root, @NotNull String key) {
      if (!root.contains(key, 10)) {
         root.put(key, new CompoundTag());
      }
      return root.getCompound(key);
   }

   @Nullable
   public static AmmoConsumer findConsumerForRound(@NotNull GunData data, @NotNull ProjectileBeltRound round) {
      String ammoId = round.getAmmo();
      if (ammoId == null || ammoId.isBlank()) {
         return null;
      }
      List<AmmoConsumer> comp = data.get(GunProp.PROJECTILE_BELT_AMMO_TYPE);
      if (comp != null) {
         for (AmmoConsumer c : comp) {
            if (c != null && ammoId.equals(c.getAmmo())) {
               return c;
            }
         }
      }
      List<AmmoConsumer> main = data.get(GunProp.AMMO_CONSUMER);
      if (main != null) {
         for (AmmoConsumer c : main) {
            if (c != null && ammoId.equals(c.getAmmo())) {
               return c;
            }
         }
      }
      return null;
   }

   @Nullable
   public static String resolveRoundItemId(@NotNull GunData data, @NotNull ProjectileBeltRound round) {
      AmmoConsumer consumer = findConsumerForRound(data, round);
      if (consumer == null) {
         return null;
      }
      String cons = consumer.getConsumptionItem();
      if (cons != null && !cons.isBlank()) {
         return cons.trim().toLowerCase(Locale.ROOT);
      }
      ItemStack st = consumer.stack();
      if (st != null && !st.isEmpty() && st.getItem() != Items.AIR) {
         ResourceLocation rl = ForgeRegistries.ITEMS.getKey(st.getItem());
         if (rl != null) {
            return rl.toString().toLowerCase(Locale.ROOT);
         }
      }
      return null;
   }

   @Nullable
   public static Item resolveItem(@Nullable String itemId) {
      if (itemId == null || itemId.isBlank()) {
         return null;
      }
      ResourceLocation rl = ResourceLocation.tryParse(itemId);
      if (rl == null) {
         return null;
      }
      Item item = ForgeRegistries.ITEMS.getValue(rl);
      return (item == null || item == Items.AIR) ? null : item;
   }

   public static int loadAmountFor(@NotNull GunData data, @NotNull String itemId) {
      List<AmmoConsumer> comp = data.get(GunProp.PROJECTILE_BELT_AMMO_TYPE);
      if (comp != null) {
         for (AmmoConsumer c : comp) {
            if (c != null && itemId.equalsIgnoreCase(c.getConsumptionItem())) {
               return Math.max(1, c.getLoadAmount());
            }
         }
      }
      List<AmmoConsumer> main = data.get(GunProp.AMMO_CONSUMER);
      if (main != null) {
         for (AmmoConsumer c : main) {
            if (c != null && itemId.equalsIgnoreCase(c.getConsumptionItem())) {
               return Math.max(1, c.getLoadAmount());
            }
         }
      }
      AmmoConsumer selected = GunData.selectedAmmoConsumer$default(data, null, 1, null);
      return selected != null ? Math.max(1, selected.getLoadAmount()) : 1;
   }

   /** Returns distinct physical ammo item IDs weighted by shot count in the current belt cycle. */
   @NotNull
   public static Map<String, Integer> beltItemWeights(@NotNull GunData data) {
      ProjectileBeltProfile belt = data.get(GunProp.PROJECTILE_BELT);
      if (belt == null || !belt.isValid()) {
         return Collections.emptyMap();
      }
      Map<String, Integer> weights = new LinkedHashMap<>();
      for (ProjectileBeltRound r : belt.getRounds()) {
         if (r == null) continue;
         String itemId = resolveRoundItemId(data, r);
         if (itemId == null || resolveItem(itemId) == null) continue;
         weights.merge(itemId, Math.max(1, r.getShots()), Integer::sum);
      }
      return weights;
   }

   public static boolean isMixedBelt(@NotNull GunData data) {
      return beltItemWeights(data).size() >= 2;
   }

   public static boolean hasActivePool(@NotNull GunData data) {
      CompoundTag root = rootOrNull(data);
      if (root == null) return false;
      CompoundTag loaded = root.contains(TAG_LOADED, 10) ? root.getCompound(TAG_LOADED) : null;
      return loaded != null && !loaded.isEmpty();
   }

   public static int totalLoaded(@NotNull GunData data) {
      CompoundTag root = rootOrNull(data);
      if (root == null || !root.contains(TAG_LOADED, 10)) return 0;
      CompoundTag loaded = root.getCompound(TAG_LOADED);
      int sum = 0;
      for (String k : loaded.getAllKeys()) {
         sum += Math.max(0, loaded.getInt(k));
      }
      return sum;
   }

   public static int totalBuffer(@NotNull GunData data) {
      CompoundTag root = rootOrNull(data);
      if (root == null || !root.contains(TAG_BUFFER, 10)) return 0;
      CompoundTag buf = root.getCompound(TAG_BUFFER);
      int sum = 0;
      for (String k : buf.getAllKeys()) {
         sum += Math.max(0, buf.getInt(k));
      }
      return sum;
   }

   public static int getLoaded(@NotNull GunData data, @NotNull String itemId) {
      CompoundTag root = rootOrNull(data);
      if (root == null || !root.contains(TAG_LOADED, 10)) return 0;
      return Math.max(0, root.getCompound(TAG_LOADED).getInt(itemId));
   }

   public static int getBuffer(@NotNull GunData data, @NotNull String itemId) {
      CompoundTag root = rootOrNull(data);
      if (root == null || !root.contains(TAG_BUFFER, 10)) return 0;
      return Math.max(0, root.getCompound(TAG_BUFFER).getInt(itemId));
   }

   @NotNull
   public static Set<String> allTrackedItemIds(@NotNull GunData data) {
      Set<String> ids = new LinkedHashSet<>(beltItemWeights(data).keySet());
      CompoundTag root = rootOrNull(data);
      if (root != null) {
         if (root.contains(TAG_LOADED, 10)) ids.addAll(root.getCompound(TAG_LOADED).getAllKeys());
         if (root.contains(TAG_BUFFER, 10)) ids.addAll(root.getCompound(TAG_BUFFER).getAllKeys());
      }
      return ids;
   }

   /** Returns the next round to fire, skipping any ammo type whose loaded count is zero when a pool is active. */
   @Nullable
   public static SkipResolution resolveNextRoundWithSkip(@NotNull GunData data, int startPhase, int slot) {
      ProjectileBeltProfile belt = data.get(GunProp.PROJECTILE_BELT);
      if (belt == null || !belt.isValid()) {
         return null;
      }
      int cycle = belt.cycleLength();
      if (cycle <= 0) return null;

      ProjectileBeltRound first = belt.roundAt(ProjectileBeltFeed.roundIndex(startPhase, slot));
      if (first == null) return null;
      String firstItem = resolveRoundItemId(data, first);
      boolean activePool = isMixedBelt(data) && hasActivePool(data) && totalLoaded(data) > 0;
      if (!activePool || firstItem == null || getLoaded(data, firstItem) > 0) {
         return new SkipResolution(first, firstItem != null ? firstItem : "", 0, false);
      }

      for (int offset = 1; offset < cycle; offset++) {
         ProjectileBeltRound candidate = belt.roundAt(ProjectileBeltFeed.roundIndex(startPhase + offset, slot));
         if (candidate == null) continue;
         String candItem = resolveRoundItemId(data, candidate);
         if (candItem != null && getLoaded(data, candItem) > 0) {
            return new SkipResolution(candidate, candItem, offset, true);
         }
      }
      return new SkipResolution(first, firstItem, 0, false);
   }

   /** Counts total available backup rounds across all ammo types of the mixed belt. */
   public static int countBackupTotal(@NotNull GunData data, @Nullable Entity entity, @Nullable IItemHandler handler) {
      Map<String, Integer> weights = beltItemWeights(data);
      if (weights.size() < 2) return 0;
      if (entity instanceof Player p && p.isCreative()) return Integer.MAX_VALUE;
      if (entity != null && InventoryTool.hasCreativeAmmoBox(entity)) return Integer.MAX_VALUE;
      if (handler != null && InventoryTool.hasCreativeAmmoBox(handler)) return Integer.MAX_VALUE;

      IItemHandler inv = handler;
      if (inv == null && entity != null) {
         inv = entity.getCapability(ForgeCapabilities.ITEM_HANDLER).resolve().orElse(null);
      }
      long total = 0L;
      for (String itemId : weights.keySet()) {
         total += getBuffer(data, itemId);
         Item item = resolveItem(itemId);
         if (item != null && inv != null) {
            int count = InventoryTool.countItem(inv, item);
            total += (long) count * loadAmountFor(data, itemId);
         }
      }
      return (int) Math.min(total, 2147483647L);
   }

   /** Consumes one shot of {@code itemId} from the mixed pool and alerts the shooter once if that type hits zero. */
   public static boolean consumeShot(@NotNull GunData data, @Nullable String itemId, @Nullable Entity shooter, int cost) {
      if (cost <= 0 || itemId == null || itemId.isEmpty() || !hasActivePool(data)) {
         return false;
      }
      boolean creative = shooter instanceof Player p && p.isCreative();
      CompoundTag root = rootOrCreate(data);
      CompoundTag loaded = subTag(root, TAG_LOADED);
      int current = Math.max(0, loaded.getInt(itemId));
      if (current <= 0) {
         // Pick any non-empty tracked item so ammo stays consistent
         for (String k : loaded.getAllKeys()) {
            int v = Math.max(0, loaded.getInt(k));
            if (v > 0) {
               itemId = k;
               current = v;
               break;
            }
         }
      }
      if (!creative && current > 0) {
         int next = Math.max(0, current - cost);
         loaded.putInt(itemId, next);
         int total = totalLoaded(data);
         data.ammo.set(total);
         if (next == 0 && total > 0) {
            CompoundTag notified = subTag(root, TAG_NOTIFIED);
            if (!notified.getBoolean(itemId)) {
               notified.putBoolean(itemId, true);
               notifyDepleted(shooter, itemId, loaded);
            }
         }
         data.save();
         return true;
      }
      if (creative) {
         return true;
      }
      return false;
   }

   private static void notifyDepleted(@Nullable Entity shooter, @NotNull String depletedId, @NotNull CompoundTag loaded) {
      if (!(shooter instanceof ServerPlayer sp)) return;
      String nextId = null;
      for (String k : loaded.getAllKeys()) {
         if (!k.equals(depletedId) && loaded.getInt(k) > 0) {
            nextId = k;
            break;
         }
      }
      String dLabel = shortTag(depletedId);
      if (nextId != null) {
         sp.displayClientMessage(
            Component.literal(dLabel + " esgotada — disparando " + shortTag(nextId)).withStyle(ChatFormatting.GOLD),
            true
         );
      }
   }

   /**
    * Reloads a mixed belt proportionally from {@code Buffer} + inventory. If any type lacks enough
    * rounds to meet its share, the remaining magazine capacity is filled with whichever other belt
    * types still have stock (so players never get stuck holding unused HE when API runs out).
    */
   public static boolean reloadMixedBelt(@NotNull GunData data, @Nullable Entity entity, boolean extraOne) {
      Map<String, Integer> weights = beltItemWeights(data);
      if (weights.size() < 2) return false;
      int mag = data.get(GunProp.MAGAZINE);
      if (mag <= 0) return false;

      boolean creative = (entity instanceof Player p && p.isCreative())
         || (entity != null && InventoryTool.hasCreativeAmmoBox(entity));

      CompoundTag root = rootOrCreate(data);
      CompoundTag loaded = subTag(root, TAG_LOADED);
      CompoundTag buffer = subTag(root, TAG_BUFFER);
      CompoundTag notified = subTag(root, TAG_NOTIFIED);

      // Migrate any legacy pre-pool loaded ammo proportionally once so nothing disappears
      int currentTotal = totalLoaded(data);
      if (loaded.isEmpty() && data.ammo.get() > 0) {
         distributeLegacyRounds(loaded, weights, data.ammo.get());
         currentTotal = totalLoaded(data);
      }

      int targetTotal = mag + (extraOne ? 1 : 0);
      int needed = Math.max(0, targetTotal - currentTotal);
      if (needed == 0) {
         data.ammo.set(currentTotal);
         return true;
      }

      int totalWeight = 0;
      for (int w : weights.values()) totalWeight += w;
      if (totalWeight <= 0) return false;

      // Compute proportional target share inside targetTotal for each ammo type
      Map<String, Integer> deficit = new LinkedHashMap<>();
      int assigned = 0;
      String largestKey = null;
      int largestWeight = -1;
      for (Map.Entry<String, Integer> e : weights.entrySet()) {
         int share = (int) Math.floor((double) targetTotal * e.getValue() / totalWeight);
         assigned += share;
         int haveLoaded = Math.max(0, loaded.getInt(e.getKey()));
         deficit.put(e.getKey(), Math.max(0, share - haveLoaded));
         if (e.getValue() > largestWeight) {
            largestWeight = e.getValue();
            largestKey = e.getKey();
         }
      }
      if (largestKey != null && assigned < targetTotal) {
         deficit.put(largestKey, deficit.get(largestKey) + (targetTotal - assigned));
      }

      IItemHandler inv = entity != null ? entity.getCapability(ForgeCapabilities.ITEM_HANDLER).resolve().orElse(null) : null;
      int addedTotal = 0;

      // Pass 1: pull proportional share
      for (Map.Entry<String, Integer> e : deficit.entrySet()) {
         if (addedTotal >= needed) break;
         int want = Math.min(e.getValue(), needed - addedTotal);
         if (want <= 0) continue;
         int got = pullRounds(data, e.getKey(), want, inv, buffer, creative);
         if (got > 0) {
            loaded.putInt(e.getKey(), Math.max(0, loaded.getInt(e.getKey())) + got);
            notified.putBoolean(e.getKey(), false);
            addedTotal += got;
         }
      }

      // Pass 2: combat fallback — fill leftover capacity with any remaining belt ammo type
      if (addedTotal < needed) {
         for (String itemId : weights.keySet()) {
            if (addedTotal >= needed) break;
            int want = needed - addedTotal;
            int got = pullRounds(data, itemId, want, inv, buffer, creative);
            if (got > 0) {
               loaded.putInt(itemId, Math.max(0, loaded.getInt(itemId)) + got);
               notified.putBoolean(itemId, false);
               addedTotal += got;
            }
         }
      }

      int finalTotal = totalLoaded(data);
      data.ammo.set(finalTotal);
      data.reload.setState(com.atsuishio.superbwarfare.data.gun.value.ReloadState.NOT_RELOADING);
      data.fireIndex.reset();
      data.save();
      return true;
   }

   private static void distributeLegacyRounds(CompoundTag loaded, Map<String, Integer> weights, int amount) {
      int totalW = 0;
      for (int w : weights.values()) totalW += w;
      int given = 0;
      String firstKey = null;
      for (Map.Entry<String, Integer> e : weights.entrySet()) {
         if (firstKey == null) firstKey = e.getKey();
         int share = (int) Math.floor((double) amount * e.getValue() / Math.max(1, totalW));
         loaded.putInt(e.getKey(), share);
         given += share;
      }
      if (firstKey != null && given < amount) {
         loaded.putInt(firstKey, loaded.getInt(firstKey) + (amount - given));
      }
   }

   private static int pullRounds(GunData data, String itemId, int want, @Nullable IItemHandler inv,
                                 CompoundTag buffer, boolean creative) {
      if (want <= 0) return 0;
      if (creative) return want;

      int got = 0;
      int buf = Math.max(0, buffer.getInt(itemId));
      if (buf > 0) {
         int take = Math.min(buf, want);
         buffer.putInt(itemId, buf - take);
         got += take;
      }
      int rem = want - got;
      if (rem > 0 && inv != null) {
         Item item = resolveItem(itemId);
         if (item != null) {
            int loadAmt = loadAmountFor(data, itemId);
            int itemsNeeded = (rem + loadAmt - 1) / loadAmt;
            int consumed = InventoryTool.consumeItem(inv, item, itemsNeeded);
            if (consumed > 0) {
               int roundsFromItems = consumed * loadAmt;
               int used = Math.min(rem, roundsFromItems);
               int leftover = roundsFromItems - used;
               got += used;
               if (leftover > 0) {
                  buffer.putInt(itemId, Math.max(0, buffer.getInt(itemId)) + leftover);
               }
            }
         }
      }
      return got;
   }

   /** Refunds every ammo type separately (Loaded + Buffer) as whole items, keeping un-itemizable leftovers in Buffer. */
   public static boolean withdrawMixedBelt(@NotNull GunData data, @Nullable Entity entity, @Nullable IItemHandler handler) {
      if (!hasActivePool(data) && totalBuffer(data) <= 0) {
         return false;
      }
      IItemHandler inv = handler;
      Player player = entity instanceof Player p ? p : null;
      if (inv == null && entity != null && player == null) {
         inv = entity.getCapability(ForgeCapabilities.ITEM_HANDLER).resolve().orElse(null);
      }

      CompoundTag root = rootOrCreate(data);
      CompoundTag loaded = subTag(root, TAG_LOADED);
      CompoundTag buffer = subTag(root, TAG_BUFFER);
      CompoundTag notified = subTag(root, TAG_NOTIFIED);

      Set<String> keys = new LinkedHashSet<>();
      keys.addAll(loaded.getAllKeys());
      keys.addAll(buffer.getAllKeys());

      for (String itemId : keys) {
         int totalRounds = Math.max(0, loaded.getInt(itemId)) + Math.max(0, buffer.getInt(itemId));
         if (totalRounds <= 0) {
            loaded.remove(itemId);
            buffer.remove(itemId);
            notified.remove(itemId);
            continue;
         }
         int loadAmt = loadAmountFor(data, itemId);
         int itemsToReturn = totalRounds / loadAmt;
         Item item = resolveItem(itemId);
         int returnedItems = 0;
         if (item != null && itemsToReturn > 0) {
            ItemStack template = new ItemStack(item);
            if (player != null) {
               returnedItems = InventoryTool.insertItem(player, template, itemsToReturn);
            } else if (inv != null) {
               returnedItems = InventoryTool.insertItem(inv, template, itemsToReturn);
            }
         }
         int remainingRounds = totalRounds - returnedItems * loadAmt;
         loaded.putInt(itemId, 0);
         if (remainingRounds > 0) {
            buffer.putInt(itemId, remainingRounds);
         } else {
            buffer.remove(itemId);
         }
         notified.remove(itemId);
      }
      data.ammo.set(0);
      data.save();
      return true;
   }

   @NotNull
   public static List<HudEntry> getHudEntries(@NotNull GunData data) {
      Map<String, Integer> weights = beltItemWeights(data);
      if (weights.size() < 2) return Collections.emptyList();
      List<HudEntry> out = new ArrayList<>(weights.size());
      for (String itemId : weights.keySet()) {
         out.add(new HudEntry(itemId, shortTag(itemId), getLoaded(data, itemId), getBuffer(data, itemId)));
      }
      return out;
   }

   @NotNull
   public static String shortTag(@NotNull String itemId) {
      String lower = itemId.toLowerCase(Locale.ROOT);
      if (lower.contains("apfsds")) return "APFSDS";
      if (lower.contains("apds")) return "APDS";
      if (lower.contains("apcr")) return "APCR";
      if (lower.contains("api")) return "API";
      if (lower.contains("aphe")) return "APHE";
      if (lower.contains("slap")) return "SLAP";
      if (lower.contains("hedp")) return "HEDP";
      if (lower.contains("hei") || lower.contains("3uof") || lower.contains("m792") || lower.contains("dm11") || lower.contains("dm81") || lower.contains("l13a2") || lower.contains("slsgr") || lower.contains("mk108") || lower.contains("shvak") || lower.contains("n37") || lower.contains("vog30")) return "HE";
      if (lower.contains("3ubr") || lower.contains("m791") || lower.contains("dm23") || lower.contains("dm43") || lower.contains("dm63") || lower.contains("pgu14") || lower.contains("bk27") || lower.contains("kpvt") || lower.contains("m8_") || lower.contains("bzt") || lower.contains("m80") || lower.contains("pkt") || lower.contains("m855")) return "AP";
      if (lower.contains("he")) return "HE";
      if (lower.contains("ap")) return "AP";
      int colon = itemId.indexOf(':');
      String path = colon >= 0 ? itemId.substring(colon + 1) : itemId;
      if (path.startsWith("ammo_")) path = path.substring(5);
      return path.length() > 6 ? path.substring(0, 6).toUpperCase(Locale.ROOT) : path.toUpperCase(Locale.ROOT);
   }
}
