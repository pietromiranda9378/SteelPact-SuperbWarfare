package com.atsuishio.superbwarfare.mixins;

import it.unimi.dsi.fastutil.longs.LongSortedSet;
import net.minecraft.world.level.entity.EntitySectionStorage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(EntitySectionStorage.class)
public interface EntitySectionStorageAccessor {
   @Accessor("sectionIds")
   LongSortedSet sbw$sectionIds();
}
