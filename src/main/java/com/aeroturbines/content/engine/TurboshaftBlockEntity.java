package com.aeroturbines.content.engine;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class TurboshaftBlockEntity extends AbstractTurbineBlockEntity {
    public TurboshaftBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, EngineSize size) {
        super(type, pos, state, EngineType.TURBOSHAFT, size);
    }

    @Override
    protected double getSubclassSpoolRateModifier(boolean spoolingUp) {
        return spoolingUp ? 1.25 : 1.15;
    }
}
