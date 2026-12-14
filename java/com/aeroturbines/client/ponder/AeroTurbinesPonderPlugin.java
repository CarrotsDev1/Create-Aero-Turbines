package com.aeroturbines.client.ponder;

import com.aeroturbines.AeroTurbinesMod;
import com.aeroturbines.content.engine.EngineSize;
import com.aeroturbines.content.engine.EngineType;
import com.aeroturbines.registry.ModBlocks;
import net.createmod.ponder.api.registration.PonderPlugin;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.createmod.ponder.api.registration.PonderTagRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;

public final class AeroTurbinesPonderPlugin implements PonderPlugin {

    public static final ResourceLocation TURBINE_TAG =
            ResourceLocation.fromNamespaceAndPath(AeroTurbinesMod.MOD_ID, "aircraft_turbines");

    @Override
    public String getModId() {
        return AeroTurbinesMod.MOD_ID;
    }

    @Override
    public void registerScenes(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        List<ResourceLocation> allEngines = new ArrayList<>();
        for (EngineType type : EngineType.values()) {
            for (EngineSize size : EngineSize.values()) {
                allEngines.add(ModBlocks.getEngine(type, size).getId());
            }
        }

        helper.forComponents(allEngines)
                .addStoryBoard("turbine_fueling", TurbinePonderScenes::fuelingAndIgnition, TURBINE_TAG)
                .addStoryBoard("turbine_throttle", TurbinePonderScenes::throttleAndDrivetrain, TURBINE_TAG);
    }

    @Override
    public void registerTags(PonderTagRegistrationHelper<ResourceLocation> helper) {
        helper.registerTag(TURBINE_TAG)
                .addToIndex()
                .item(ModBlocks.getEngine(EngineType.TURBOFAN, EngineSize.COMPACT_1X1).get(), true, false)
                .title("Aircraft Turbines")
                .description("Kerosene-powered turbine engines for Create Aeronautics aircraft")
                .register();

        var entries = helper.addToTag(TURBINE_TAG);
        for (EngineType type : EngineType.values()) {
            for (EngineSize size : EngineSize.values()) {
                entries.add(ModBlocks.getEngine(type, size).getId());
            }
        }
    }
}
