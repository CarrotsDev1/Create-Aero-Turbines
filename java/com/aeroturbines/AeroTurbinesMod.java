package com.aeroturbines;

import com.aeroturbines.compat.TurbineContraptionIntegration;
import com.aeroturbines.config.AeroTurbinesConfig;
import com.aeroturbines.registry.ModBlockEntities;
import com.aeroturbines.registry.ModBlocks;
import com.aeroturbines.registry.ModCreativeTabs;
import com.aeroturbines.registry.ModFluids;
import com.aeroturbines.registry.ModItems;
import com.aeroturbines.registry.ModSounds;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

@Mod(AeroTurbinesMod.MOD_ID)
public class AeroTurbinesMod {
    public static final String MOD_ID = "aeroturbines";

    public AeroTurbinesMod(IEventBus modEventBus, ModContainer modContainer) {
        ModFluids.register(modEventBus);
        ModBlocks.register(modEventBus);
        ModItems.register(modEventBus);
        ModBlockEntities.register(modEventBus);
        ModSounds.register(modEventBus);
        ModCreativeTabs.register(modEventBus);

        modContainer.registerConfig(ModConfig.Type.SERVER, AeroTurbinesConfig.SERVER_SPEC);
        modContainer.registerConfig(ModConfig.Type.CLIENT, AeroTurbinesConfig.CLIENT_SPEC);

        modEventBus.addListener(this::onCommonSetup);
        modEventBus.addListener(this::registerCapabilities);
    }

    private void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(TurbineContraptionIntegration::register);
    }

    private void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (var holder : ModBlockEntities.allEngines()) {
            event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, holder.get(),
                    (be, side) -> be.getFluidHandler());
        }
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, ModBlockEntities.TURBINE_STRUCTURAL.get(),
                (structural, side) -> {
                    var core = structural.getCore();
                    return core != null ? core.getFluidHandler() : null;
                });
    }
}
