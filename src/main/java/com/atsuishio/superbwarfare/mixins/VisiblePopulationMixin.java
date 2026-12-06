package com.atsuishio.superbwarfare.mixins;

import com.atsuishio.superbwarfare.api.projectile.VisibleEntitySubset;
import com.atsuishio.superbwarfare.api.projectile.VisiblePopulation;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.entity.EntityAccess;
import net.minecraft.world.level.entity.EntityLookup;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(EntityLookup.class)
public abstract class VisiblePopulationMixin<T extends EntityAccess> implements VisiblePopulation.Access {
   @Shadow
   @Final
   private Int2ObjectMap<T> byId;
   @Unique
   private VisibleEntitySubset<T> sbw$population;

   @Shadow
   public abstract Iterable<T> getAllEntities();

   @Override
   public Iterable<Entity> sbw$populationCandidates() {
      if (this.sbw$population == null) {
         if (this.byId.size() < 256) {
            return (Iterable<Entity>)(Iterable<?>)this.getAllEntities();
         }

         this.sbw$population = new VisibleEntitySubset<>(this.byId, VisiblePopulation::include);
      }

      return (Iterable<Entity>)(Iterable<?>)this.sbw$population.values();
   }

   @Redirect(
      method = "add",
      at = @At(value = "INVOKE", target = "Lit/unimi/dsi/fastutil/ints/Int2ObjectMap;put(ILjava/lang/Object;)Ljava/lang/Object;", remap = false)
   )
   private Object sbw$mirrorPopulationAdd(Int2ObjectMap<T> map, int id, Object value) {
      T entry = (T)value;
      T old = (T)map.put(id, entry);
      if (this.sbw$population != null) {
         this.sbw$population.put(id, old, entry);
      }

      return old;
   }

   @Redirect(method = "remove", at = @At(value = "INVOKE", target = "Lit/unimi/dsi/fastutil/ints/Int2ObjectMap;remove(I)Ljava/lang/Object;", remap = false))
   private Object sbw$mirrorPopulationRemove(Int2ObjectMap<T> map, int id) {
      T old = (T)map.remove(id);
      if (old != null && this.sbw$population != null) {
         this.sbw$population.remove(id);
      }

      return old;
   }
}
