package com.aeroturbines.registry;

import com.aeroturbines.AeroTurbinesMod;
import com.aeroturbines.content.engine.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.EnumMap;
import java.util.Map;

public final class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, AeroTurbinesMod.MOD_ID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TurbineStructuralBlockEntity>> TURBINE_STRUCTURAL =
            BLOCK_ENTITIES.register("turbine_structural", () ->
                    BlockEntityType.Builder.of(
                            (pos, state) -> new TurbineStructuralBlockEntity(ModBlockEntities.TURBINE_STRUCTURAL.get(), pos, state),
                            ModBlocks.TURBINE_STRUCTURAL.get()
                    ).build(null));

    private static final Map<EngineType, Map<EngineSize, DeferredHolder<BlockEntityType<?>, BlockEntityType<? extends AbstractTurbineBlockEntity>>>> ENGINE_BES =
            new EnumMap<>(EngineType.class);

    static {
        for (EngineType type : EngineType.values()) {
            Map<EngineSize, DeferredHolder<BlockEntityType<?>, BlockEntityType<? extends AbstractTurbineBlockEntity>>> sizeMap =
                    new EnumMap<>(EngineSize.class);
            for (EngineSize size : EngineSize.values()) {
                String name = type.getId() + "_" + size.getSuffix();
                DeferredHolder<BlockEntityType<?>, BlockEntityType<? extends AbstractTurbineBlockEntity>> holder =
                        BLOCK_ENTITIES.register(name, () -> BlockEntityType.Builder.of(
                                (pos, state) -> createEngineBe(type, size, pos, state),
                                ModBlocks.getEngine(type, size).get()
                        ).build(null));
                sizeMap.put(size, holder);
            }
            ENGINE_BES.put(type, sizeMap);
        }
    }

    private static AbstractTurbineBlockEntity createEngineBe(EngineType type, EngineSize size, BlockPos pos, BlockState state) {
        BlockEntityType<?> beType = getFor(type, size).get();
        return switch (type) {
            case TURBOFAN -> new TurbofanBlockEntity(beType, pos, state, size);
            case TURBOJET -> new TurbojetBlockEntity(beType, pos, state, size);
            case TURBOPROP -> new TurbopropBlockEntity(beType, pos, state, size);
            case TURBOSHAFT -> new TurboshaftBlockEntity(beType, pos, state, size);
        };
    }

    public static DeferredHolder<BlockEntityType<?>, BlockEntityType<? extends AbstractTurbineBlockEntity>> getFor(
            EngineType type, EngineSize size) {
        return ENGINE_BES.get(type).get(size);
    }

    public static Iterable<DeferredHolder<BlockEntityType<?>, BlockEntityType<? extends AbstractTurbineBlockEntity>>> allEngines() {
        return ENGINE_BES.values().stream().flatMap(m -> m.values().stream()).toList();
    }

    public static void register(IEventBus bus) {
        BLOCK_ENTITIES.register(bus);
    }
}
