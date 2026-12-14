package com.aeroturbines.content.engine;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class TurbineStructuralBlockEntity extends BlockEntity {
    private int localBack = 0;
    private int localRight = 0;
    private int localUp = 0;
    private boolean initialized = false;

    public TurbineStructuralBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public void setLocalOffset(int back, int right, int up) {
        this.localBack = back;
        this.localRight = right;
        this.localUp = up;
        this.initialized = true;
        setChanged();
    }

    @Nullable
    public BlockPos getCorePos() {
        if (!initialized) return null;
        Direction facing = getBlockState().getValue(TurbineStructuralBlock.FACING);
        Direction backDir = facing.getOpposite();
        Direction rightDir = facing.getClockWise();

        return worldPosition
                .relative(backDir, -localBack)
                .relative(rightDir, -localRight)
                .below(localUp);
    }

    @Nullable
    public AbstractTurbineBlockEntity getCore() {
        BlockPos corePos = getCorePos();
        if (level == null || corePos == null) return null;
        return level.getBlockEntity(corePos) instanceof AbstractTurbineBlockEntity turbine ? turbine : null;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putBoolean("Initialized", initialized);
        tag.putInt("LocalBack", localBack);
        tag.putInt("LocalRight", localRight);
        tag.putInt("LocalUp", localUp);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        initialized = tag.getBoolean("Initialized");
        localBack = tag.getInt("LocalBack");
        localRight = tag.getInt("LocalRight");
        localUp = tag.getInt("LocalUp");
    }
}
