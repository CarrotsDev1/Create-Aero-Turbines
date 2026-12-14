package com.aeroturbines.content.engine;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class TurbopropBlockEntity extends AbstractTurbineBlockEntity {
    public TurbopropBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, EngineSize size) {
        super(type, pos, state, EngineType.TURBOPROP, size);
    }

    @Override
    protected double getSubclassLoadBurnModifier(double loadFactor) {
        return 0.95 + (0.10 * loadFactor);
    }
}
