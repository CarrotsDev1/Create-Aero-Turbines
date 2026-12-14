package com.aeroturbines.content.engine;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class TurbofanBlockEntity extends AbstractTurbineBlockEntity {
    public TurbofanBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, EngineSize size) {
        super(type, pos, state, EngineType.TURBOFAN, size);
    }

    @Override
    protected double getSubclassLoadBurnModifier(double loadFactor) {
        return 0.90 + (0.15 * loadFactor);
    }
}
