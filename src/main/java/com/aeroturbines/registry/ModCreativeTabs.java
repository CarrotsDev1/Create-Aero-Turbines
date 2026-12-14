package com.aeroturbines.registry;

import com.aeroturbines.AeroTurbinesMod;
import com.aeroturbines.content.engine.EngineSize;
import com.aeroturbines.content.engine.EngineType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, AeroTurbinesMod.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN_TAB =
            TABS.register("main", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.aeroturbines.main"))
                    .icon(() -> new ItemStack(ModBlocks.getEngine(EngineType.TURBOFAN, EngineSize.COMPACT_1X1).get()))
                    .displayItems((params, output) -> {
                        output.accept(ModItems.KEROSENE_BUCKET.get());
                        for (EngineType type : EngineType.values()) {
                            for (EngineSize size : EngineSize.values()) {
                                output.accept(ModBlocks.getEngine(type, size).get());
                            }
                        }
                    })
                    .build());

    public static void register(IEventBus bus) {
        TABS.register(bus);
    }
}
