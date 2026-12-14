package com.aeroturbines.client;

import com.aeroturbines.config.AeroTurbinesConfig;
import com.aeroturbines.content.engine.AbstractTurbineBlockEntity;
import com.aeroturbines.registry.ModSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;

public class TurbineSoundInstance extends AbstractTickableSoundInstance {
    private final AbstractTurbineBlockEntity turbine;

    public TurbineSoundInstance(AbstractTurbineBlockEntity turbine) {
        super(ModSounds.loopFor(turbine.getEngineType()), SoundSource.BLOCKS, SoundInstance.createUnseededRandom());
        this.turbine = turbine;
        this.looping = true;
        this.delay = 0;
        this.x = turbine.getBlockPos().getX() + 0.5;
        this.y = turbine.getBlockPos().getY() + 0.5;
        this.z = turbine.getBlockPos().getZ() + 0.5;
        this.volume = 0.01f;
        this.pitch = 0.5f;
    }

    @Override
    public void tick() {
        if (turbine.isRemoved() || turbine.getSpoolProgress() <= 0.01f) {
            stop();
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null && turbine.getLevel() != null && turbine.getLevel() != mc.level && mc.player != null) {
            this.x = mc.player.getX();
            this.y = mc.player.getY();
            this.z = mc.player.getZ();
        } else {
            this.x = turbine.getBlockPos().getX() + 0.5;
            this.y = turbine.getBlockPos().getY() + 0.5;
            this.z = turbine.getBlockPos().getZ() + 0.5;
        }

        float spool = turbine.getSpoolProgress();
        float sizeBoost = switch (turbine.getEngineSize()) {
            case COMPACT_1X1 -> 0.85f;
            case MEDIUM_1X2 -> 1.0f;
            case LARGE_2X2 -> 1.2f;
        };
        float masterVol = AeroTurbinesConfig.CLIENT.engineSoundVolume.get().floatValue();

        this.volume = Mth.clamp(spool * sizeBoost * masterVol, 0.01f, 2.0f);
        float basePitch = switch (turbine.getEngineSize()) {
            case COMPACT_1X1 -> 0.65f;
            case MEDIUM_1X2 -> 0.55f;
            case LARGE_2X2 -> 0.45f;
        };
        this.pitch = Mth.clamp(basePitch + (spool * 0.95f), 0.4f, 1.8f);
    }
}
