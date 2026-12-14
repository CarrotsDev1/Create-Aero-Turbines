package com.aeroturbines.content.engine;

import com.aeroturbines.config.AeroTurbinesConfig;

import java.util.function.Supplier;

public enum EngineType {
    TURBOFAN("turbofan", () -> AeroTurbinesConfig.SERVER.turbofan, 0.20, 0.80, false),
    TURBOJET("turbojet", () -> AeroTurbinesConfig.SERVER.turbojet, 0.30, 0.70, false),
    TURBOPROP("turboprop", () -> AeroTurbinesConfig.SERVER.turboprop, 0.25, 0.75, false),
    TURBOSHAFT("turboshaft", () -> AeroTurbinesConfig.SERVER.turboshaft, 0.25, 0.75, true);

    private final String id;
    private final Supplier<AeroTurbinesConfig.EngineProfile> configSupplier;
    private final double idleBurnFraction;
    private final double loadBurnFraction;
    private final boolean verticalOutput;

    EngineType(String id, Supplier<AeroTurbinesConfig.EngineProfile> configSupplier,
               double idleBurnFraction, double loadBurnFraction, boolean verticalOutput) {
        this.id = id;
        this.configSupplier = configSupplier;
        this.idleBurnFraction = idleBurnFraction;
        this.loadBurnFraction = loadBurnFraction;
        this.verticalOutput = verticalOutput;
    }

    public String getId() {
        return id;
    }

    public AeroTurbinesConfig.EngineProfile getConfig() {
        return configSupplier.get();
    }

    public double getIdleBurnFraction() {
        return idleBurnFraction;
    }

    public double getLoadBurnFraction() {
        return loadBurnFraction;
    }

    public boolean hasVerticalOutput() {
        return verticalOutput;
    }
}
