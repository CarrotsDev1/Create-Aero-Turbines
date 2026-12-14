package com.aeroturbines.client;

import com.aeroturbines.AeroTurbinesMod;
import com.aeroturbines.content.engine.EngineType;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.minecraft.resources.ResourceLocation;

public final class ModPartialModels {
    public static final PartialModel TURBOFAN_BLADES = block("partial/turbofan_blades");
    public static final PartialModel TURBOJET_COMPRESSOR = block("partial/turbojet_compressor");
    public static final PartialModel TURBOPROP_SPINNER = block("partial/turboprop_spinner");
    public static final PartialModel TURBOSHAFT_ROTOR_HUB = block("partial/turboshaft_rotor_hub");

    private static PartialModel block(String path) {
        return PartialModel.of(ResourceLocation.fromNamespaceAndPath(AeroTurbinesMod.MOD_ID, "block/" + path));
    }

    public static PartialModel forType(EngineType type) {
        return switch (type) {
            case TURBOFAN -> TURBOFAN_BLADES;
            case TURBOJET -> TURBOJET_COMPRESSOR;
            case TURBOPROP -> TURBOPROP_SPINNER;
            case TURBOSHAFT -> TURBOSHAFT_ROTOR_HUB;
        };
    }

    public static void init() {
    }
}
