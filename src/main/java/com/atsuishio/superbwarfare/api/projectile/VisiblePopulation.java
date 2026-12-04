package com.atsuishio.superbwarfare.api.projectile;

import com.atsuishio.superbwarfare.entity.projectile.ProjectileEntity;
import com.atsuishio.superbwarfare.entity.projectile.SmallCannonShellEntity;
import com.atsuishio.superbwarfare.mixins.FarTerrainEntityManagerAccessor;
import com.atsuishio.superbwarfare.mixins.FarTerrainServerLevelAccessor;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.entity.EntityAccess;
import net.minecraft.world.level.entity.EntityLookup;
import net.minecraft.world.level.entity.PersistentEntitySectionManager;
import net.minecraftforge.common.extensions.IForgeEntity;

public final class VisiblePopulation {
   private static final ClassValue<Boolean> DEFAULT_CLASSIFICATION = new ClassValue<Boolean>() {
      protected Boolean computeValue(Class<?> type) {
         try {
            return type.getMethod("getClassification", boolean.class).getDeclaringClass() == IForgeEntity.class;
         } catch (NoSuchMethodException var3) {
            throw new IllegalStateException("Forge entity classification is missing for " + type.getName(), var3);
         }
      }

      // $VF: synthetic method
      // $VF: bridge method
      @Override
      protected Object computeValue(Class var1) {
         return this.computeValue(var1);
      }
   };

   private VisiblePopulation() {
   }

   public static Iterable<Entity> forLevel(ServerLevel level) {
      PersistentEntitySectionManager<Entity> manager = ((FarTerrainServerLevelAccessor)level).sbw$getEntityManager();
      EntityLookup<?> lookup = ((FarTerrainEntityManagerAccessor)manager).sbw$visibleEntities();
      return ((VisiblePopulation.Access)lookup).sbw$populationCandidates();
   }

   public static boolean include(EntityAccess entry) {
      Class<?> type = entry.getClass();
      return type != SmallCannonShellEntity.class && type != ProjectileEntity.class
         ? true
         : !DEFAULT_CLASSIFICATION.get(type) || ((Entity)entry).getType().getCategory() != MobCategory.MISC;
   }

   public interface Access {
      Iterable<Entity> sbw$populationCandidates();
   }
}
