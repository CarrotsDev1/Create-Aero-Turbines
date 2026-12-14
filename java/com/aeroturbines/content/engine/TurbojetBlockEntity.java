package com.aeroturbines.content.engine;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class TurbojetBlockEntity extends AbstractTurbineBlockEntity {
    public TurbojetBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, EngineSize size) {
        super(type, pos, state, EngineType.TURBOJET, size);
    }

    @Override
    protected double getSubclassLoadBurnModifier(double loadFactor) {
        return 1.0 + (0.45 * loadFactor * loadFactor);
    }
}
