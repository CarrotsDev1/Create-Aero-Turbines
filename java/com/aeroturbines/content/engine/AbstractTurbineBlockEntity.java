package com.aeroturbines.content.engine;

import com.aeroturbines.config.AeroTurbinesConfig;
import com.aeroturbines.registry.ModFluids;
import com.simibubi.create.content.kinetics.base.GeneratingKineticBlockEntity;
import com.simibubi.create.content.kinetics.base.HorizontalKineticBlock;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

import java.util.List;

public abstract class AbstractTurbineBlockEntity extends GeneratingKineticBlockEntity {

    public enum EngineState {
        OFF, STARTING, RUNNING, STARVED, OVERLOADED
    }

    protected final EngineType engineType;
    protected final EngineSize engineSize;
    protected final FluidTank fuelTank;

    protected EngineState state = EngineState.OFF;
    protected boolean manualIgnition = false;
    protected float targetThrottle = 0.0f;
    protected float externalThrottle = -1.0f;
    protected int externalThrottleHoldTicks = 0;
    protected float spoolProgress = 0.0f;
    protected int startupTicksRemaining = 0;
    protected int overstressTicks = 0;
    protected double fuelAccumulator = 0.0;
    protected double lastBurnRateMbPerTick = 0.0;
    protected int lastBroadcastRpm = 0;

    protected AbstractTurbineBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState blockState,
                                         EngineType engineType, EngineSize engineSize) {
        super(type, pos, blockState);
        this.engineType = engineType;
        this.engineSize = engineSize;
        this.fuelTank = new FluidTank(engineSize.getTankCapacityMb(), this::isKerosene) {
            @Override
            protected void onContentsChanged() {
                setChanged();
                sendData();
            }
        };
    }

    private boolean isKerosene(FluidStack stack) {
        return !stack.isEmpty() && (stack.getFluid().isSame(ModFluids.SOURCE_KEROSENE.get())
                || stack.getFluid().builtInRegistryHolder().is(ModFluids.KEROSENE_TAG));
    }

    public IFluidHandler getFluidHandler() {
        return fuelTank;
    }

    public EngineType getEngineType() {
        return engineType;
    }

    public EngineSize getEngineSize() {
        return engineSize;
    }

    public EngineState getEngineState() {
        return state;
    }

    public float getSpoolProgress() {
        return spoolProgress;
    }

    public void setExternalThrottle(float throttle, int holdTicks) {
        this.externalThrottle = Mth.clamp(throttle, 0.0f, 1.0f);
        this.externalThrottleHoldTicks = Math.max(1, holdTicks);
        setChanged();
    }

    public void toggleManualIgnition() {
        if (state == EngineState.OVERLOADED || state == EngineState.STARVED) {
            state = EngineState.OFF;
            overstressTicks = 0;
            manualIgnition = false;
        } else {
            manualIgnition = !manualIgnition;
        }
        setChanged();
        sendData();
    }

    protected double getSubclassLoadBurnModifier(double loadFactor) {
        return 1.0;
    }

    protected double getSubclassSpoolRateModifier(boolean spoolingUp) {
        return 1.0;
    }

    protected int getBestMultiblockSignal() {
        if (level == null) return 0;
        int best = level.getBestNeighborSignal(worldPosition);
        if (engineSize != EngineSize.COMPACT_1X1 && getBlockState().hasProperty(HorizontalKineticBlock.HORIZONTAL_FACING)) {
            Direction facing = getBlockState().getValue(HorizontalKineticBlock.HORIZONTAL_FACING);
            for (BlockPos offset : engineSize.getStructuralOffsets(facing)) {
                int sig = level.getBestNeighborSignal(worldPosition.offset(offset));
                if (sig > best) best = sig;
            }
        }
        return best;
    }

    @Override
    public void initialize() {
        super.initialize();
        updateGeneratedRotation();
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null) {
            return;
        }
        if (level.isClientSide) {
            com.aeroturbines.client.TurbineClientEffects.clientTick(this);
            return;
        }

        AeroTurbinesConfig.EngineProfile cfg = engineType.getConfig();
        if (!cfg.enabled.get()) {
            shutDownTick(cfg);
            return;
        }

        if (externalThrottleHoldTicks > 0) {
            externalThrottleHoldTicks--;
            targetThrottle = (state == EngineState.OVERLOADED) ? 0.0f : externalThrottle;
            if (externalThrottleHoldTicks == 0) {
                externalThrottle = -1.0f;
            }
        } else {
            int redstone = getBestMultiblockSignal();
            if (redstone > 0) {
                targetThrottle = (state == EngineState.OVERLOADED) ? 0.0f : (redstone / 15.0f);
            } else {
                if (state == EngineState.OVERLOADED && !manualIgnition) {
                    state = EngineState.OFF;
                    overstressTicks = 0;
                }
                targetThrottle = manualIgnition ? 1.0f : 0.0f;
            }
        }

        boolean wantsRun = targetThrottle > 0.01f && state != EngineState.OVERLOADED;

        if (!wantsRun) {
            shutDownTick(cfg);
            return;
        }

        if (fuelTank.getFluidAmount() <= 0) {
            if (state == EngineState.STARTING || state == EngineState.RUNNING) {
                state = EngineState.STARVED;
            }
            lastBurnRateMbPerTick = 0.0;
            spoolDown(cfg);
            syncRotationIfChanged(cfg);
            return;
        }

        if (state == EngineState.STARVED || state == EngineState.OFF) {
            state = EngineState.STARTING;
            startupTicksRemaining = cfg.startupTicks.get();
        }

        if (isOverStressed()) {
            overstressTicks++;
            if (overstressTicks >= AeroTurbinesConfig.SERVER.overloadTripTicks.get()) {
                state = EngineState.OVERLOADED;
                manualIgnition = false;
                overstressTicks = 0;
                lastBurnRateMbPerTick = 0.0;
                spoolDown(cfg);
                syncRotationIfChanged(cfg);
                sendData();
                return;
            }
        } else {
            overstressTicks = Math.max(0, overstressTicks - 1);
        }

        if (state == EngineState.STARTING) {
            consumeFuel(cfg, 0.15);
            startupTicksRemaining--;
            spoolProgress = Mth.clamp(spoolProgress + (float) (cfg.spoolUpRate.get() * 0.25), 0.0f, 0.15f);
            if (startupTicksRemaining <= 0) {
                state = EngineState.RUNNING;
            }
            syncRotationIfChanged(cfg);
            return;
        }

        if (state == EngineState.RUNNING) {
            float diff = targetThrottle - spoolProgress;
            if (Math.abs(diff) > 0.0005f) {
                boolean up = diff > 0;
                double rate = (up ? cfg.spoolUpRate.get() : cfg.spoolDownRate.get()) * getSubclassSpoolRateModifier(up);
                spoolProgress = Mth.clamp(spoolProgress + (float) (Math.signum(diff) * Math.min(Math.abs(diff), rate)), 0.0f, 1.0f);
            }

            double loadFactor = computeLoadFactor();
            double burnMultiplier = (engineType.getIdleBurnFraction()
                    + engineType.getLoadBurnFraction() * loadFactor)
                    * getSubclassLoadBurnModifier(loadFactor)
                    * Math.max(0.15, spoolProgress);

            if (!consumeFuel(cfg, burnMultiplier)) {
                state = EngineState.STARVED;
                lastBurnRateMbPerTick = 0.0;
                spoolDown(cfg);
            }

            syncRotationIfChanged(cfg);
        }
    }

    private void shutDownTick(AeroTurbinesConfig.EngineProfile cfg) {
        lastBurnRateMbPerTick = 0.0;
        if (state != EngineState.OVERLOADED) {
            state = EngineState.OFF;
        }
        spoolDown(cfg);
        syncRotationIfChanged(cfg);
    }

    private void spoolDown(AeroTurbinesConfig.EngineProfile cfg) {
        if (spoolProgress > 0.0f) {
            double rate = cfg.spoolDownRate.get() * getSubclassSpoolRateModifier(false);
            spoolProgress = Math.max(0.0f, spoolProgress - (float) rate);
        }
    }

    private double computeLoadFactor() {
        float cap = getOrCreateNetwork() != null ? capacity : 0.0f;
        if (cap <= 0.0f) {
            return 0.0;
        }
        return Mth.clamp(stress / cap, 0.0f, 1.0f);
    }

    private boolean consumeFuel(AeroTurbinesConfig.EngineProfile cfg, double burnMultiplier) {
        double mbThisTick = cfg.baseFuelMbPerTick.get()
                * engineSize.getFuelMultiplier()
                * AeroTurbinesConfig.SERVER.globalFuelMultiplier.get()
                * burnMultiplier;

        lastBurnRateMbPerTick = mbThisTick;
        fuelAccumulator += mbThisTick;

        int wholeMb = (int) Math.floor(fuelAccumulator);
        if (wholeMb > 0) {
            FluidStack drained = fuelTank.drain(wholeMb, IFluidHandler.FluidAction.EXECUTE);
            if (drained.getAmount() < wholeMb) {
                fuelAccumulator = 0.0;
                return false;
            }
            fuelAccumulator -= wholeMb;
        }
        return fuelTank.getFluidAmount() > 0 || fuelAccumulator < 1.0;
    }

    private void syncRotationIfChanged(AeroTurbinesConfig.EngineProfile cfg) {
        int currentRpm = Math.round((float) (cfg.maxRpm.get() * spoolProgress));
        if (currentRpm != lastBroadcastRpm) {
            lastBroadcastRpm = currentRpm;
            notifyStressCapacityChange(calculateAddedStressCapacity());
            updateGeneratedRotation();
            setChanged();
            sendData();
        }
    }

    @Override
    public float getGeneratedSpeed() {
        AeroTurbinesConfig.EngineProfile cfg = engineType.getConfig();
        if (!cfg.enabled.get() || spoolProgress <= 0.005f) {
            return 0.0f;
        }
        return Math.round((float) (cfg.maxRpm.get() * spoolProgress));
    }

    @Override
    public float calculateAddedStressCapacity() {
        AeroTurbinesConfig.EngineProfile cfg = engineType.getConfig();
        if (!cfg.enabled.get() || spoolProgress <= 0.005f) {
            this.lastCapacityProvided = 0.0f;
            return 0.0f;
        }
        double effectiveMaxSu = cfg.baseMaxSu.get() * engineSize.getPowerMultiplier();
        double effectiveMaxRpm = Math.max(1.0, cfg.maxRpm.get());
        float suPerRpm = (float) (effectiveMaxSu / effectiveMaxRpm);
        this.lastCapacityProvided = suPerRpm;
        return suPerRpm;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        tooltip.add(Component.literal("    Status: ")
                .withStyle(ChatFormatting.GRAY)
                .append(Component.literal(state.name()).withStyle(switch (state) {
                    case RUNNING -> ChatFormatting.GREEN;
                    case STARTING -> ChatFormatting.YELLOW;
                    case STARVED, OVERLOADED -> ChatFormatting.RED;
                    case OFF -> ChatFormatting.DARK_GRAY;
                })));
        tooltip.add(Component.literal(String.format("    Spool: %.0f%%", spoolProgress * 100.0f))
                .withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.literal(String.format("    Kerosene: %d / %d mB",
                        fuelTank.getFluidAmount(), fuelTank.getCapacity()))
                .withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.literal(String.format("    Burn Rate: %.2f mB/t", lastBurnRateMbPerTick))
                .withStyle(ChatFormatting.GRAY));
        return true;
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(compound, registries, clientPacket);
        compound.putString("EngineState", state.name());
        compound.putBoolean("ManualIgnition", manualIgnition);
        compound.putFloat("SpoolProgress", spoolProgress);
        compound.putInt("StartupTicks", startupTicksRemaining);
        compound.putInt("OverstressTicks", overstressTicks);
        compound.putDouble("FuelAccumulator", fuelAccumulator);
        compound.putDouble("LastBurnRate", lastBurnRateMbPerTick);
        fuelTank.writeToNBT(registries, compound);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        try {
            state = EngineState.valueOf(compound.getString("EngineState"));
        } catch (IllegalArgumentException ignored) {
            state = EngineState.OFF;
        }
        manualIgnition = compound.getBoolean("ManualIgnition");
        spoolProgress = compound.getFloat("SpoolProgress");
        startupTicksRemaining = compound.getInt("StartupTicks");
        overstressTicks = compound.getInt("OverstressTicks");
        fuelAccumulator = compound.getDouble("FuelAccumulator");
        lastBurnRateMbPerTick = compound.getDouble("LastBurnRate");
        fuelTank.readFromNBT(registries, compound);
    }
}
