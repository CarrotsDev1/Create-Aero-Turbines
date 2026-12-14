package com.aeroturbines.client;

import com.aeroturbines.content.engine.AbstractTurbineBlockEntity;
import com.aeroturbines.content.engine.EngineSize;
import com.aeroturbines.content.engine.EngineType;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.HorizontalKineticBlock;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

public class TurbineEngineRenderer extends KineticBlockEntityRenderer<AbstractTurbineBlockEntity> {

    public TurbineEngineRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected void renderSafe(AbstractTurbineBlockEntity be, float partialTicks, PoseStack ms,
                              MultiBufferSource buffer, int light, int overlay) {
        BlockState state = be.getBlockState();
        Direction facing = state.getValue(HorizontalKineticBlock.HORIZONTAL_FACING);
        Direction.Axis axis = be.getEngineType().hasVerticalOutput() ? Direction.Axis.Y : facing.getAxis();
        float angle = getAngleForBe(be, be.getBlockPos(), axis);

        VertexConsumer solidVb = buffer.getBuffer(RenderType.solid());

        SuperByteBuffer shaft = CachedBuffers.partialFacing(AllPartialModels.SHAFT_HALF, state,
                be.getEngineType().hasVerticalOutput() ? Direction.UP : facing.getOpposite());
        standardKineticRotationTransform(shaft, be, light).renderInto(ms, solidVb);

        ms.pushPose();
        if (be.getEngineSize() == EngineSize.LARGE_2X2) {
            Direction right = facing.getClockWise();
            ms.translate(right.getStepX() * 0.5, 0.5, right.getStepZ() * 0.5);
            ms.scale(2.0f, 2.0f, 2.0f);
            ms.translate(-0.25, -0.25, -0.25);
        }

        SuperByteBuffer fan = CachedBuffers.partialFacing(
                ModPartialModels.forType(be.getEngineType()),
                state,
                be.getEngineType() == EngineType.TURBOSHAFT ? Direction.UP : facing
        );
        kineticRotationTransform(fan, be, axis, angle, light);
        fan.renderInto(ms, solidVb);
        ms.popPose();
    }

    @Override
    public boolean shouldRenderOffScreen(AbstractTurbineBlockEntity be) {
        return be.getEngineSize() != EngineSize.COMPACT_1X1;
    }
}
