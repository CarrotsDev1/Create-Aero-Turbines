package com.aeroturbines.content.engine;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

import java.util.List;

public enum EngineSize {
    COMPACT_1X1("1x1", 1.0, 1.0, 4000),
    MEDIUM_1X2("1x2", 2.25, 2.0, 8000),
    LARGE_2X2("2x2", 4.5, 3.8, 16000);

    public record LocalOffset(int back, int right, int up) {}

    private final String suffix;
    private final double powerMultiplier;
    private final double fuelMultiplier;
    private final int tankCapacityMb;

    EngineSize(String suffix, double powerMultiplier, double fuelMultiplier, int tankCapacityMb) {
        this.suffix = suffix;
        this.powerMultiplier = powerMultiplier;
        this.fuelMultiplier = fuelMultiplier;
        this.tankCapacityMb = tankCapacityMb;
    }

    public String getSuffix() {
        return suffix;
    }

    public double getPowerMultiplier() {
        return powerMultiplier;
    }

    public double getFuelMultiplier() {
        return fuelMultiplier;
    }

    public int getTankCapacityMb() {
        return tankCapacityMb;
    }

    public List<LocalOffset> getLocalOffsets() {
        return switch (this) {
            case COMPACT_1X1 -> List.of();
            case MEDIUM_1X2 -> List.of(new LocalOffset(1, 0, 0));
            case LARGE_2X2 -> List.of(
                    new LocalOffset(0, 1, 0),
                    new LocalOffset(1, 0, 0),
                    new LocalOffset(1, 1, 0),
                    new LocalOffset(0, 0, 1),
                    new LocalOffset(0, 1, 1),
                    new LocalOffset(1, 0, 1),
                    new LocalOffset(1, 1, 1)
            );
        };
    }

    public List<BlockPos> getStructuralOffsets(Direction facing) {
        Direction back = facing.getOpposite();
        Direction right = facing.getClockWise();
        return getLocalOffsets().stream()
                .map(o -> BlockPos.ZERO.relative(back, o.back()).relative(right, o.right()).above(o.up()))
                .toList();
    }
}
