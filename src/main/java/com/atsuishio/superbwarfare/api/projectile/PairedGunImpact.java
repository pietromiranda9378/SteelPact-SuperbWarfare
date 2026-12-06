package com.atsuishio.superbwarfare.api.projectile;

import com.atsuishio.superbwarfare.entity.mixin.OBBHitter;
import com.atsuishio.superbwarfare.entity.projectile.ProjectileEntity;
import com.atsuishio.superbwarfare.entity.projectile.SmallCannonShellEntity;
import com.atsuishio.superbwarfare.world.phys.ProjectileContact;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class PairedGunImpact {
    private static final String PAIRED = "sbwPairedGunImpact";
    private static final String MUZZLE = "sbwPairedMuzzle";
    private static final String LEAD = "sbwPristineGunLead";
    private static final String ATTACHED = "sbwPaidGunCompanion";
    private static final String OTHER = "sbwPairedGunSurvivor";
    private static final String ROUNDS = "sbwPaidGunRounds";
    private static final String SPENT = "sbwPrimaryGunRoundSpent";
    private static final Set<String> FLIGHT_STATE = Set.of("sbwFarProjectileLifetime", "sbwCrossedUnloadedColumn", "SBWVehicleBulletReductionKind");
    private static final ThreadLocal<PairedGunImpact.Contact> CURRENT = new ThreadLocal<>();

    private PairedGunImpact() {
    }

    public static UUID companionId(Entity entity) {
        PairedGunImpact.Group group = entity instanceof PairedGunImpact.Carrier carrier ? carrier.gunImpactGroup() : null;
        return group == null ? null : group.rounds.get(0).getUUID();
    }

    public static List<UUID> companionIds(Entity entity) {
        PairedGunImpact.Group group = entity instanceof PairedGunImpact.Carrier carrier ? carrier.gunImpactGroup() : null;
        return group == null ? List.of() : group.rounds.stream().map(Entity::getUUID).toList();
    }

    public static boolean supports(Entity entity) {
        return entity != null && (entity.getClass() == ProjectileEntity.class || entity.getClass() == SmallCannonShellEntity.class);
    }

    public static void prepareLead(Entity entity) {
        if (supports(entity)
            && entity.level() instanceof ServerLevel
            && ((PairedGunImpact.Carrier) entity).gunImpactGroup() == null
            && !entity.getPersistentData().getBoolean(ATTACHED)) {
            saveMuzzle(entity);
            entity.getPersistentData().putBoolean(LEAD, true);
        } else {
            throw new IllegalArgumentException("Unsupported gun group lead " + entity);
        }
    }

    public static boolean canPairLead(Entity entity) {
        return supports(entity) && entity.isAlive() && entity.level() instanceof ServerLevel && entity.getPersistentData().getBoolean(LEAD);
    }

    public static void contactStarted(Projectile projectile, HitResult hit) {
        if (hit.getType() != Type.MISS && supports(projectile) && !projectile.level().isClientSide) {
            projectile.getPersistentData().remove(LEAD);
        }
    }

    public static void mark(Entity lead, Entity paid) {
        if (canPairLead(lead)
            && supports(paid)
            && paid.getClass() == lead.getClass()
            && paid.level() == lead.level()
            && paid != lead
            && !paid.isAddedToWorld()
            && !paid.isRemoved()
            && ((PairedGunImpact.Carrier) paid).gunImpactGroup() == null
            && !paid.getPersistentData().getBoolean(ATTACHED)) {
            PairedGunImpact.Carrier carrier = (PairedGunImpact.Carrier) lead;
            PairedGunImpact.Group group = carrier.gunImpactGroup();
            if (group == null) {
                group = new PairedGunImpact.Group();
                carrier.setGunImpactGroup(group);
            }

            paid.getPersistentData().remove(LEAD);
            paid.getPersistentData().putBoolean(ATTACHED, true);
            saveMuzzle(paid);
            group.rounds.add((Projectile) paid);
            lead.getPersistentData().putBoolean(PAIRED, true);
        } else {
            throw new IllegalStateException("Incompatible paid gun group " + lead + " / " + paid);
        }
    }

    public static boolean isPaired(Entity entity) {
        return entity.getPersistentData().getBoolean(PAIRED);
    }

    public static boolean handlesContact(Entity entity) {
        if (!(entity instanceof PairedGunImpact.Carrier carrier)) {
            return false;
        }
        return carrier.gunImpactGroup() != null
            || entity.getPersistentData().contains(OTHER)
            || entity.getPersistentData().contains(ROUNDS);
    }

    public static boolean isAdditional(Entity entity) {
        PairedGunImpact.Contact current = CURRENT.get();
        return entity != null && current != null && current.additional == entity;
    }

    public static boolean repeatingOn(Entity target) {
        PairedGunImpact.Contact current = CURRENT.get();
        return target != null && current != null && current.additional != null && current.target == target;
    }

    private static void writeGroup(PairedGunImpact.Group group, CompoundTag data) {
        if (group.rounds.size() == 1) {
            data.put(OTHER, group.rounds.get(0).saveWithoutId(new CompoundTag()));
        } else {
            ListTag saved = new ListTag();
            for (Projectile round : group.rounds) {
                saved.add(round.saveWithoutId(new CompoundTag()));
            }
            data.put(ROUNDS, saved);
        }

        if (group.primarySpent) {
            data.putBoolean(SPENT, true);
        }
    }

    public static void saveCompanion(Projectile lead, CompoundTag output) {
        PairedGunImpact.Group group = ((PairedGunImpact.Carrier) lead).gunImpactGroup();
        if (group != null) {
            CompoundTag data = output.getCompound("ForgeData");
            writeGroup(group, data);
            output.put("ForgeData", data);
        }
    }

    public static void loadCompanion(Projectile lead, CompoundTag input) {
        PairedGunImpact.Carrier carrier = (PairedGunImpact.Carrier) lead;
        carrier.setGunImpactGroup(null);
        CompoundTag data = input.getCompound("ForgeData");
        if (data.contains(OTHER) || data.contains(ROUNDS)) {
            PairedGunImpact.Group group = new PairedGunImpact.Group();
            group.primarySpent = data.getBoolean(SPENT);
            if (data.contains(OTHER, 10)) {
                if (data.contains(ROUNDS)) {
                    throw new IllegalStateException("Conflicting saved gun groups on " + lead.getUUID());
                }
                restoreRound(lead, group, data.getCompound(OTHER));
            } else {
                ListTag saved = data.getList(ROUNDS, 10);
                if (saved.isEmpty()) {
                    throw new IllegalStateException("Empty saved gun group on " + lead.getUUID());
                }
                for (int index = 0; index < saved.size(); index++) {
                    restoreRound(lead, group, saved.getCompound(index));
                }
            }

            if (input.get("ForgeData") == lead.getPersistentData()) {
                input.put("ForgeData", data.copy());
            }

            CompoundTag live = lead.getPersistentData();
            live.remove(OTHER);
            live.remove(ROUNDS);
            live.remove(SPENT);
            carrier.setGunImpactGroup(group);
        } else if (data.getBoolean(PAIRED) || data.getBoolean(SPENT)) {
            throw new IllegalStateException("Missing paid gun group for " + lead.getUUID());
        }
    }

    private static void restoreRound(Projectile lead, PairedGunImpact.Group group, CompoundTag state) {
        if (!state.hasUUID("UUID")) {
            throw new IllegalStateException("Saved paid gun round lacks its UUID on " + lead.getUUID());
        }
        CompoundTag data = state.getCompound("ForgeData");
        if (!data.getBoolean(PAIRED) && !data.contains(OTHER) && !data.contains(ROUNDS)) {
            if (lead.getType().create(lead.level()) instanceof Projectile round && lead.getClass() == round.getClass()) {
                round.load(state.copy());
                round.getPersistentData().putBoolean(ATTACHED, true);
                group.rounds.add(round);
            } else {
                throw new IllegalStateException("Cannot recreate gun round " + lead.getType());
            }
        } else {
            throw new IllegalStateException("Nested saved gun round on " + lead.getUUID());
        }
    }

    public static void removed(Entity lead, RemovalReason reason) {
        if (lead instanceof PairedGunImpact.Carrier carrier) {
            PairedGunImpact.Group group = carrier.gunImpactGroup();
            if (group != null) {
                if (reason.shouldDestroy()) {
                    lead.getPersistentData().remove(PAIRED);
                } else {
                    writeGroup(group, lead.getPersistentData());
                }
                carrier.setGunImpactGroup(null);
            }
        }
    }

    public static boolean deferRemoval(Entity entity, RemovalReason reason) {
        if (reason != RemovalReason.DISCARDED) {
            return false;
        }
        PairedGunImpact.Contact current = CURRENT.get();
        if (current != null && current.primary == entity && current.damagingAsPrimary) {
            current.discarded = true;
            return true;
        }
        return false;
    }

    public static PairedGunImpact.Contact prepare(Projectile primary, HitResult hit) {
        if (hit.getType() != Type.MISS && primary.level() instanceof ServerLevel && primary instanceof PairedGunImpact.Carrier carrier) {
            PairedGunImpact.Group group = carrier.gunImpactGroup();
            if (group == null) {
                CompoundTag data = primary.getPersistentData();
                if (!data.contains(OTHER) && !data.contains(ROUNDS)) {
                    return null;
                }
                CompoundTag input = new CompoundTag();
                input.put("ForgeData", data);
                loadCompanion(primary, input);
                group = carrier.gunImpactGroup();
            }

            PairedGunImpact.Contact active = CURRENT.get();
            if (active != null && active.primary == primary) {
                return null;
            }
            restoreMuzzle(primary);
            return new PairedGunImpact.Contact(primary, group);
        }
        return null;
    }

    public static void resolve(PairedGunImpact.Contact contact, HitResult hit, Consumer<Projectile> nativeHit, Consumer<CompoundTag> adopt) {
        Projectile primary = contact.primary;
        PairedGunImpact.Carrier carrier = (PairedGunImpact.Carrier) primary;
        PairedGunImpact.Group group = contact.group;
        PairedGunImpact.Contact previous = CURRENT.get();
        CURRENT.set(contact);

        try {
            contact.target = hit instanceof EntityHitResult body ? body.getEntity() : null;
            if (hit instanceof BlockHitResult block) {
                contact.acceptedBlock = ProjectileCollisionQueries.blockState((ServerLevel) primary.level(), block.getBlockPos());
            }

            boolean attempted = false;
            if (!group.primarySpent) {
                contact.damagingAsPrimary = true;
                nativeHit.accept(primary);
                contact.damagingAsPrimary = false;
                if (primary.isRemoved()) {
                    return;
                }

                group.primarySpent = contact.discarded;
                attempted = true;
            }

            int kept = 0;
            boolean targetPresent = true;

            for (int index = 0; index < group.rounds.size(); index++) {
                Projectile round = group.rounds.get(index);
                if (targetPresent && attempted) {
                    targetPresent = stillTargetable(contact, hit);
                }

                align(contact, round, hit);
                if (targetPresent) {
                    contact.additional = attempted ? round : null;
                    nativeHit.accept(round);
                    contact.additional = null;
                    attempted = true;
                }

                if (primary.isRemoved()) {
                    return;
                }

                if (!round.isRemoved()) {
                    group.rounds.set(kept++, round);
                }
            }

            while (group.rounds.size() > kept) {
                group.rounds.remove(group.rounds.size() - 1);
            }

            CompoundTag data = primary.getPersistentData();
            if (kept == 0) {
                carrier.setGunImpactGroup(null);
                data.remove(PAIRED);
                if (group.primarySpent) {
                    primary.discard();
                    return;
                }
            } else if (group.primarySpent) {
                Projectile first = group.rounds.get(0);
                adopt.accept(first.saveWithoutId(new CompoundTag()));

                for (String key : Set.copyOf(data.getAllKeys())) {
                    if (!FLIGHT_STATE.contains(key)) {
                        data.remove(key);
                    }
                }

                for (String key : first.getPersistentData().getAllKeys()) {
                    if (!FLIGHT_STATE.contains(key) && !ATTACHED.equals(key)) {
                        data.put(key, first.getPersistentData().get(key).copy());
                    }
                }

                if (kept > 1) {
                    data.putBoolean(PAIRED, true);
                }

                carrier.setGunImpactGroup(group);
                restoreMuzzle(primary);
                primary.setDeltaMovement(first.getDeltaMovement());
            }
        } finally {
            if (previous == null) {
                CURRENT.remove();
            } else {
                CURRENT.set(previous);
            }
        }
    }

    private static void align(PairedGunImpact.Contact contact, Projectile round, HitResult hit) {
        restoreMuzzle(round);
        Vec3 pos = contact.position;
        round.moveTo(pos.x, pos.y, pos.z, contact.yaw, contact.pitch);
        round.setDeltaMovement(contact.motion);
        round.tickCount = contact.age;
        if (hit instanceof EntityHitResult && round instanceof OBBHitter extra) {
            extra.sbw$setProjectileContact(contact.selectedPart);
        }
    }

    private static void saveMuzzle(Entity shot) {
        shot.getPersistentData().putLongArray(
            MUZZLE,
            new long[]{Double.doubleToRawLongBits(shot.getX()), Double.doubleToRawLongBits(shot.getY()), Double.doubleToRawLongBits(shot.getZ())}
        );
    }

    private static void restoreMuzzle(Entity shot) {
        long[] xyz = shot.getPersistentData().getLongArray(MUZZLE);
        if (xyz.length == 3) {
            ProjectileProfiles.recordServerLaunchPosition(
                shot, new Vec3(Double.longBitsToDouble(xyz[0]), Double.longBitsToDouble(xyz[1]), Double.longBitsToDouble(xyz[2]))
            );
        }
    }

    private static boolean stillTargetable(PairedGunImpact.Contact contact, HitResult hit) {
        if (hit instanceof EntityHitResult body) {
            return body.getEntity().isAlive() && body.getEntity().level() == contact.primary.level();
        }
        if (hit instanceof BlockHitResult block) {
            ServerLevel level = (ServerLevel) contact.primary.level();
            BlockPos pos = block.getBlockPos();
            BlockState state = ProjectileCollisionQueries.blockState(level, pos);
            if (state.isAir()) {
                return false;
            }
            return state == contact.acceptedBlock
                || ProjectileCollisionQueries.INSTANCE.withLoadedColumns(
                    level, contact.primary, () -> touches(block, state.getCollisionShape(level, pos, CollisionContext.of(contact.primary)))
                );
        }
        return false;
    }

    static boolean touches(BlockHitResult hit, VoxelShape shape) {
        BlockPos pos = hit.getBlockPos();
        Vec3 local = hit.getLocation().subtract(pos.getX(), pos.getY(), pos.getZ());
        return shape.closestPointTo(local).filter(point -> point.distanceToSqr(local) <= 1.0E-14).isPresent();
    }

    public interface Carrier {
        PairedGunImpact.Group gunImpactGroup();

        void setGunImpactGroup(PairedGunImpact.Group group);
    }

    public static final class Contact {
        final Projectile primary;
        final PairedGunImpact.Group group;
        final Vec3 position;
        final Vec3 motion;
        final float yaw;
        final float pitch;
        final int age;
        Entity target;
        BlockState acceptedBlock;
        final ProjectileContact selectedPart;
        Projectile additional;
        boolean discarded;
        boolean damagingAsPrimary;

        Contact(Projectile primary, PairedGunImpact.Group group) {
            this.primary = primary;
            this.group = group;
            this.position = primary.position();
            this.motion = primary.getDeltaMovement();
            this.yaw = primary.getYRot();
            this.pitch = primary.getXRot();
            this.age = primary.tickCount;
            this.selectedPart = primary instanceof OBBHitter lead ? lead.sbw$getProjectileContact() : null;
        }
    }

    public static final class Group {
        final ArrayList<Projectile> rounds = new ArrayList<>(2);
        boolean primarySpent;
    }
}
