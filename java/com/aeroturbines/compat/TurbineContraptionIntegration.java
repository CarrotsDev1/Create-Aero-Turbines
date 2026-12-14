package com.aeroturbines.compat;

import com.aeroturbines.content.engine.AbstractTurbineBlock;
import com.aeroturbines.content.engine.TurbineStructuralBlock;
import com.aeroturbines.content.engine.TurbineStructuralBlockEntity;
import com.simibubi.create.api.contraption.BlockMovementChecks;
import com.simibubi.create.api.contraption.BlockMovementChecks.CheckResult;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public final class TurbineContraptionIntegration {

    public static void register() {
        BlockMovementChecks.registerAttachedCheck(TurbineContraptionIntegration::checkTurbineAttachment);
    }

    private static CheckResult checkTurbineAttachment(BlockState state, Level level, BlockPos pos, Direction direction) {
        BlockPos neighborPos = pos.relative(direction);
        BlockState neighborState = level.getBlockState(neighborPos);

        if (state.getBlock() instanceof AbstractTurbineBlock
                && neighborState.getBlock() instanceof TurbineStructuralBlock) {
            if (level.getBlockEntity(neighborPos) instanceof TurbineStructuralBlockEntity structural
                    && pos.equals(structural.getCorePos())) {
                return CheckResult.SUCCESS;
            }
        }

        if (state.getBlock() instanceof TurbineStructuralBlock
                && level.getBlockEntity(pos) instanceof TurbineStructuralBlockEntity self) {
            BlockPos corePos = self.getCorePos();
            if (corePos == null) {
                return CheckResult.PASS;
            }
            if (neighborPos.equals(corePos) && neighborState.getBlock() instanceof AbstractTurbineBlock) {
                return CheckResult.SUCCESS;
            }
            if (neighborState.getBlock() instanceof TurbineStructuralBlock
                    && level.getBlockEntity(neighborPos) instanceof TurbineStructuralBlockEntity other
                    && corePos.equals(other.getCorePos())) {
                return CheckResult.SUCCESS;
            }
        }

        return CheckResult.PASS;
    }
}
