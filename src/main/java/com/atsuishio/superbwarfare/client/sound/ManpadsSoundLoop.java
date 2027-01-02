package com.atsuishio.superbwarfare.client.sound;

import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.init.ModSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Seamless client-side looping MANPADS seeker tones (active/idle, locking, locked).
 * Attached directly to the local player so there is zero silent gap and zero distance fadeout.
 */
@OnlyIn(Dist.CLIENT)
public final class ManpadsSoundLoop extends AbstractTickableSoundInstance {
    private static ManpadsSoundLoop activeInstance;
    private static int activeStage = -1; // -1 = stopped, 0 = active/idle, 1 = locking, 2 = locked

    private final LocalPlayer player;
    private final int stage;

    private ManpadsSoundLoop(LocalPlayer player, int stage, SoundEvent event, float volume) {
        super(event, SoundSource.PLAYERS, SoundInstance.createUnseededRandom());
        this.player = player;
        this.stage = stage;
        this.looping = true;
        this.delay = 0;
        this.relative = true;
        this.attenuation = Attenuation.NONE;
        this.volume = volume;
        this.pitch = 1.0F;
        this.x = 0.0;
        this.y = 0.0;
        this.z = 0.0;
    }

    @Override
    public void tick() {
        Minecraft mc = Minecraft.getInstance();
        if (this.player == null || !this.player.isAlive() || this.player.isRemoved()
            || mc.player != this.player
            || !this.player.getMainHandItem().is(ModItems.IGLA_9K38.get())
            || activeStage != this.stage) {
            this.stop();
        }
    }

    public static void setStage(LocalPlayer player, int stage) {
        Minecraft mc = Minecraft.getInstance();
        if (player == null || !player.isAlive() || !player.getMainHandItem().is(ModItems.IGLA_9K38.get())) {
            stopAll();
            return;
        }
        if (activeStage == stage && activeInstance != null && !activeInstance.isStopped()
            && mc.getSoundManager().isActive(activeInstance)) {
            return;
        }
        stopAll();
        SoundEvent event;
        float volume;
        switch (stage) {
            case 2 -> {
                event = ModSounds.IGLA_LOCKED.get();
                volume = 1.25F;
            }
            case 1 -> {
                event = ModSounds.IGLA_LOCKING.get();
                volume = 1.20F;
            }
            case 0 -> {
                event = ModSounds.IGLA_ACTIVE.get();
                volume = 0.65F;
            }
            default -> {
                return;
            }
        }
        ManpadsSoundLoop next = new ManpadsSoundLoop(player, stage, event, volume);
        activeStage = stage;
        activeInstance = next;
        mc.getSoundManager().play(next);
    }

    public static void stopAll() {
        activeStage = -1;
        if (activeInstance != null) {
            try {
                Minecraft.getInstance().getSoundManager().stop(activeInstance);
            } catch (Throwable ignored) {
            }
            activeInstance = null;
        }
    }
}
