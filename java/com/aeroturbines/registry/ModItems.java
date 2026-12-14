package com.aeroturbines.registry;

import com.aeroturbines.AeroTurbinesMod;
import com.aeroturbines.content.engine.EngineSize;
import com.aeroturbines.content.engine.EngineType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(AeroTurbinesMod.MOD_ID);

    public static final DeferredItem<BucketItem> KEROSENE_BUCKET = ITEMS.register("kerosene_bucket",
            () -> new BucketItem(ModFluids.SOURCE_KEROSENE.get(),
                    new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));

    static {
        for (EngineType type : EngineType.values()) {
            for (EngineSize size : EngineSize.values()) {
                String name = type.getId() + "_" + size.getSuffix();
                ITEMS.register(name, () -> new BlockItem(ModBlocks.getEngine(type, size).get(), new Item.Properties()));
            }
        }
    }

    public static void register(IEventBus bus) {
        ITEMS.register(bus);
    }
}
