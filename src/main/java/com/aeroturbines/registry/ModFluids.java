package com.aeroturbines.registry;

import com.aeroturbines.AeroTurbinesMod;
import com.aeroturbines.content.fluid.KeroseneFluidType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class ModFluids {
    public static final TagKey<Fluid> KEROSENE_TAG =
            TagKey.create(Registries.FLUID, ResourceLocation.fromNamespaceAndPath("c", "kerosene"));

    public static final DeferredRegister<FluidType> FLUID_TYPES =
            DeferredRegister.create(NeoForgeRegistries.FLUID_TYPES, AeroTurbinesMod.MOD_ID);
    public static final DeferredRegister<Fluid> FLUIDS =
            DeferredRegister.create(Registries.FLUID, AeroTurbinesMod.MOD_ID);

    public static final DeferredHolder<FluidType, FluidType> KEROSENE_TYPE =
            FLUID_TYPES.register("kerosene", KeroseneFluidType::new);

    public static final DeferredHolder<Fluid, FlowingFluid> SOURCE_KEROSENE =
            FLUIDS.register("kerosene", () -> new BaseFlowingFluid.Source(keroseneProperties()));

    public static final DeferredHolder<Fluid, FlowingFluid> FLOWING_KEROSENE =
            FLUIDS.register("flowing_kerosene", () -> new BaseFlowingFluid.Flowing(keroseneProperties()));

    private static BaseFlowingFluid.Properties keroseneProperties() {
        return new BaseFlowingFluid.Properties(KEROSENE_TYPE, SOURCE_KEROSENE, FLOWING_KEROSENE)
                .slopeFindDistance(3)
                .levelDecreasePerBlock(1)
                .block(ModBlocks.KEROSENE_BLOCK)
                .bucket(ModItems.KEROSENE_BUCKET);
    }

    public static void register(IEventBus bus) {
        FLUID_TYPES.register(bus);
        FLUIDS.register(bus);
    }
}
