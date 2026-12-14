package com.aeroturbines.client;

import com.aeroturbines.AeroTurbinesMod;
import com.aeroturbines.client.ponder.AeroTurbinesPonderPlugin;
import com.aeroturbines.content.fluid.KeroseneFluidType;
import com.aeroturbines.registry.ModBlockEntities;
import com.aeroturbines.registry.ModFluids;
import net.createmod.ponder.foundation.PonderIndex;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

@EventBusSubscriber(modid = AeroTurbinesMod.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class AeroTurbinesClient {

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        ModPartialModels.init();
        PonderIndex.addPlugin(new AeroTurbinesPonderPlugin());
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        for (var holder : ModBlockEntities.allEngines()) {
            event.registerBlockEntityRenderer(holder.get(), TurbineEngineRenderer::new);
        }
    }

    @SubscribeEvent
    public static void registerClientExtensions(RegisterClientExtensionsEvent event) {
        event.registerFluidType(KeroseneFluidType.createClientExtensions(), ModFluids.KEROSENE_TYPE.get());
    }
}
