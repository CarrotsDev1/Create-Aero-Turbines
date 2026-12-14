package com.aeroturbines.content.engine;

import com.aeroturbines.registry.ModBlocks;
import com.simibubi.create.content.kinetics.base.HorizontalKineticBlock;
import com.simibubi.create.foundation.block.IBE;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

public class AbstractTurbineBlock extends HorizontalKineticBlock implements IBE<AbstractTurbineBlockEntity> {
    private final EngineType engineType;
    private final EngineSize engineSize;
    private final Supplier<? extends BlockEntityType<? extends AbstractTurbineBlockEntity>> blockEntityType;

    public AbstractTurbineBlock(Properties properties, EngineType engineType, EngineSize engineSize,
                                Supplier<? extends BlockEntityType<? extends AbstractTurbineBlockEntity>> blockEntityType) {
        super(properties);
        this.engineType = engineType;
        this.engineSize = engineSize;
        this.blockEntityType = blockEntityType;
    }

    @Override
    public Direction.Axis getRotationAxis(BlockState state) {
        return engineType.hasVerticalOutput()
                ? Direction.Axis.Y
                : state.getValue(HORIZONTAL_FACING).getAxis();
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        if (engineType.hasVerticalOutput()) {
            return face == Direction.UP || face == Direction.DOWN;
        }
        Direction facing = state.getValue(HORIZONTAL_FACING);
        return face == facing || face == facing.getOpposite();
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        BlockState placed = super.getStateForPlacement(ctx);
        if (placed == null) return null;

        Direction facing = placed.getValue(HORIZONTAL_FACING);
        Level level = ctx.getLevel();
        BlockPos origin = ctx.getClickedPos();

        for (BlockPos offset : engineSize.getStructuralOffsets(facing)) {
            BlockPos target = origin.offset(offset);
            if (!level.getBlockState(target).canBeReplaced(ctx)) {
                return null;
            }
        }
        return placed;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (level.isClientSide) return;

        Direction facing = state.getValue(HORIZONTAL_FACING);
        Direction backDir = facing.getOpposite();
        Direction rightDir = facing.getClockWise();

        for (EngineSize.LocalOffset local : engineSize.getLocalOffsets()) {
            BlockPos target = pos
                    .relative(backDir, local.back())
                    .relative(rightDir, local.right())
                    .above(local.up());
            level.setBlock(target, ModBlocks.TURBINE_STRUCTURAL.get().defaultBlockState()
                    .setValue(TurbineStructuralBlock.FACING, facing), 3);
            if (level.getBlockEntity(target) instanceof TurbineStructuralBlockEntity structuralBe) {
                structuralBe.setLocalOffset(local.back(), local.right(), local.up());
            }
        }
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!isMoving && !state.is(newState.getBlock()) && !level.isClientSide) {
            Direction facing = state.getValue(HORIZONTAL_FACING);
            for (BlockPos offset : engineSize.getStructuralOffsets(facing)) {
                BlockPos target = pos.offset(offset);
                if (level.getBlockState(target).is(ModBlocks.TURBINE_STRUCTURAL.get())) {
                    level.setBlock(target, Blocks.AIR.defaultBlockState(), 35);
                }
            }
        }
        super.onRemove(state, level, pos, newState, isMoving);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide) {
            withBlockEntityDo(level, pos, AbstractTurbineBlockEntity::toggleManualIgnition);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public Class<AbstractTurbineBlockEntity> getBlockEntityClass() {
        return AbstractTurbineBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends AbstractTurbineBlockEntity> getBlockEntityType() {
        return blockEntityType.get();
    }
}
