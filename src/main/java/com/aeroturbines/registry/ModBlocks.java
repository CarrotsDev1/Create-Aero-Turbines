package com.aeroturbines.registry;

import com.aeroturbines.AeroTurbinesMod;
import com.aeroturbines.content.engine.AbstractTurbineBlock;
import com.aeroturbines.content.engine.EngineSize;
import com.aeroturbines.content.engine.EngineType;
import com.aeroturbines.content.engine.TurbineStructuralBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.EnumMap;
import java.util.Map;

public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(AeroTurbinesMod.MOD_ID);

    public static final DeferredBlock<LiquidBlock> KEROSENE_BLOCK = BLOCKS.register("kerosene",
            () -> new LiquidBlock(ModFluids.SOURCE_KEROSENE.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.WATER)));

    public static final DeferredBlock<TurbineStructuralBlock> TURBINE_STRUCTURAL = BLOCKS.register("turbine_structural",
            () -> new TurbineStructuralBlock(turbineProps().noLootTable()));

    public static final Map<EngineType, Map<EngineSize, DeferredBlock<AbstractTurbineBlock>>> ENGINES =
            new EnumMap<>(EngineType.class);

    static {
        for (EngineType type : EngineType.values()) {
            Map<EngineSize, DeferredBlock<AbstractTurbineBlock>> sizeMap = new EnumMap<>(EngineSize.class);
            for (EngineSize size : EngineSize.values()) {
                String name = type.getId() + "_" + size.getSuffix();
                DeferredBlock<AbstractTurbineBlock> block = BLOCKS.register(name, () ->
                        new AbstractTurbineBlock(turbineProps(), type, size, ModBlockEntities.getFor(type, size)));
                sizeMap.put(size, block);
            }
            ENGINES.put(type, sizeMap);
        }
    }

    private static BlockBehaviour.Properties turbineProps() {
        return BlockBehaviour.Properties.of()
                .strength(4.5f, 8.0f)
                .sound(SoundType.METAL)
                .noOcclusion()
                .requiresCorrectToolForDrops();
    }

    public static DeferredBlock<AbstractTurbineBlock> getEngine(EngineType type, EngineSize size) {
        return ENGINES.get(type).get(size);
    }

    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
    }
}
