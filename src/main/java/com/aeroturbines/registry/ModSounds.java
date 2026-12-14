package com.aeroturbines.registry;

import com.aeroturbines.AeroTurbinesMod;
import com.aeroturbines.content.engine.EngineType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(Registries.SOUND_EVENT, AeroTurbinesMod.MOD_ID);

    public static final DeferredHolder<SoundEvent, SoundEvent> TURBINE_STARTUP = register("turbine_startup");
    public static final DeferredHolder<SoundEvent, SoundEvent> TURBINE_SHUTDOWN = register("turbine_shutdown");

    public static final DeferredHolder<SoundEvent, SoundEvent> TURBOFAN_LOOP = register("turbofan_loop");
    public static final DeferredHolder<SoundEvent, SoundEvent> TURBOJET_LOOP = register("turbojet_loop");
    public static final DeferredHolder<SoundEvent, SoundEvent> TURBOPROP_LOOP = register("turboprop_loop");
    public static final DeferredHolder<SoundEvent, SoundEvent> TURBOSHAFT_LOOP = register("turboshaft_loop");

    private static DeferredHolder<SoundEvent, SoundEvent> register(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(
                ResourceLocation.fromNamespaceAndPath(AeroTurbinesMod.MOD_ID, name)));
    }

    public static SoundEvent loopFor(EngineType type) {
        return switch (type) {
            case TURBOFAN -> TURBOFAN_LOOP.get();
            case TURBOJET -> TURBOJET_LOOP.get();
            case TURBOPROP -> TURBOPROP_LOOP.get();
            case TURBOSHAFT -> TURBOSHAFT_LOOP.get();
        };
    }

    public static void register(IEventBus bus) {
        SOUNDS.register(bus);
    }
}
