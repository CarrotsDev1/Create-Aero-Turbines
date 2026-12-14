package com.aeroturbines.client;

import com.aeroturbines.content.engine.AbstractTurbineBlockEntity;
import com.aeroturbines.content.engine.EngineSize;
import com.aeroturbines.content.engine.EngineType;
import com.simibubi.create.content.kinetics.base.HorizontalKineticBlock;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

import java.util.Map;
import java.util.WeakHashMap;

public final class TurbineClientEffects {
    private static final Map<AbstractTurbineBlockEntity, TurbineSoundInstance> ACTIVE_SOUNDS = new WeakHashMap<>();

    public static void clientTick(AbstractTurbineBlockEntity turbine) {
        Level level = turbine.getLevel();
        if (level == null || !level.isClientSide) return;

        float spool = turbine.getSpoolProgress();
        if (spool <= 0.01f) {
            ACTIVE_SOUNDS.remove(turbine);
            return;
        }

        TurbineSoundInstance current = ACTIVE_SOUNDS.get(turbine);
        if (current == null || current.isStopped()) {
            TurbineSoundInstance next = new TurbineSoundInstance(turbine);
            ACTIVE_SOUNDS.put(turbine, next);
            Minecraft.getInstance().getSoundManager().play(next);
        }

        spawnExhaustParticles(level, turbine, spool);
    }

    private static void spawnExhaustParticles(Level level, AbstractTurbineBlockEntity turbine, float spool) {
        RandomSource rand = level.random;
        if (rand.nextFloat() > Math.max(0.25f, spool)) return;

        Direction facing = turbine.getBlockState().getValue(HorizontalKineticBlock.HORIZONTAL_FACING);
        Direction exhaustDir = facing.getOpposite();
        BlockPos pos = turbine.getBlockPos();

        double lengthOffset = switch (turbine.getEngineSize()) {
            case COMPACT_1X1 -> 0.65;
            case MEDIUM_1X2 -> 1.65;
            case LARGE_2X2 -> 1.75;
        };
        double centerShiftX = (turbine.getEngineSize() == EngineSize.LARGE_2X2 ? facing.getClockWise().getStepX() * 0.5 : 0.0);
        double centerShiftZ = (turbine.getEngineSize() == EngineSize.LARGE_2X2 ? facing.getClockWise().getStepZ() * 0.5 : 0.0);
        double centerShiftY = (turbine.getEngineSize() == EngineSize.LARGE_2X2 ? 0.5 : 0.0);

        double x = pos.getX() + 0.5 + centerShiftX + exhaustDir.getStepX() * lengthOffset;
        double y = pos.getY() + 0.5 + centerShiftY;
        double z = pos.getZ() + 0.5 + centerShiftZ + exhaustDir.getStepZ() * lengthOffset;

        double velScale = 0.12 + (spool * 0.35);
        double vx = exhaustDir.getStepX() * velScale + (rand.nextDouble() - 0.5) * 0.03;
        double vy = (rand.nextDouble() - 0.5) * 0.03;
        double vz = exhaustDir.getStepZ() * velScale + (rand.nextDouble() - 0.5) * 0.03;

        level.addParticle(ParticleTypes.SMOKE, x, y, z, vx, vy, vz);

        if (turbine.getEngineType() == EngineType.TURBOJET && spool > 0.72f) {
            level.addParticle(ParticleTypes.FLAME, x, y, z, vx * 0.8, vy, vz * 0.8);
            if (spool > 0.90f && rand.nextBoolean()) {
                level.addParticle(ParticleTypes.SOUL_FIRE_FLAME, x, y, z, vx * 0.6, vy, vz * 0.6);
            }
        } else if (turbine.getEngineType() == EngineType.TURBOFAN && spool > 0.6f && rand.nextInt(3) == 0) {
            level.addParticle(ParticleTypes.CLOUD, x, y, z, vx * 1.1, vy, vz * 1.1);
        }
    }
}
