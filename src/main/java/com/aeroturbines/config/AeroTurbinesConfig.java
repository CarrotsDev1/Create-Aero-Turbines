package com.aeroturbines.config;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class AeroTurbinesConfig {
    public static final ModConfigSpec SERVER_SPEC;
    public static final Server SERVER;

    public static final ModConfigSpec CLIENT_SPEC;
    public static final Client CLIENT;

    static {
        ModConfigSpec.Builder serverBuilder = new ModConfigSpec.Builder();
        SERVER = new Server(serverBuilder);
        SERVER_SPEC = serverBuilder.build();

        ModConfigSpec.Builder clientBuilder = new ModConfigSpec.Builder();
        CLIENT = new Client(clientBuilder);
        CLIENT_SPEC = clientBuilder.build();
    }

    public static final class Server {
        public final ModConfigSpec.DoubleValue globalFuelMultiplier;
        public final ModConfigSpec.IntValue overloadTripTicks;

        public final EngineProfile turbofan;
        public final EngineProfile turbojet;
        public final EngineProfile turboprop;
        public final EngineProfile turboshaft;

        Server(ModConfigSpec.Builder b) {
            b.push("general");
            globalFuelMultiplier = b
                    .comment("Global multiplier applied to all turbine kerosene consumption.")
                    .defineInRange("globalFuelMultiplier", 1.0, 0.0, 10.0);
            overloadTripTicks = b
                    .comment("Ticks of continuous overstress before the turbine trips into OVERLOADED state.")
                    .defineInRange("overloadTripTicks", 60, 10, 1200);
            b.pop();

            turbofan = new EngineProfile(b, "turbofan", true, 4096.0, 128.0, 0.65, 60, 0.008, 0.012);
            turbojet = new EngineProfile(b, "turbojet", true, 6144.0, 256.0, 1.35, 45, 0.014, 0.016);
            turboprop = new EngineProfile(b, "turboprop", true, 5120.0, 96.0, 0.80, 50, 0.010, 0.014);
            turboshaft = new EngineProfile(b, "turboshaft", true, 5632.0, 160.0, 0.95, 55, 0.016, 0.018);
        }
    }

    public static final class EngineProfile {
        public final ModConfigSpec.BooleanValue enabled;
        public final ModConfigSpec.DoubleValue baseMaxSu;
        public final ModConfigSpec.DoubleValue maxRpm;
        public final ModConfigSpec.DoubleValue baseFuelMbPerTick;
        public final ModConfigSpec.IntValue startupTicks;
        public final ModConfigSpec.DoubleValue spoolUpRate;
        public final ModConfigSpec.DoubleValue spoolDownRate;

        EngineProfile(ModConfigSpec.Builder b, String name, boolean defaultEnabled,
                      double defaultSu, double defaultRpm, double defaultFuel,
                      int defaultStartupTicks, double defaultSpoolUp, double defaultSpoolDown) {
            b.push(name);
            enabled = b.comment("Whether this engine type can ignite and generate SU.")
                    .define("enabled", defaultEnabled);
            baseMaxSu = b.comment("Maximum SU output for the 1x1 variant (scaled up for 1x2 and 2x2).")
                    .defineInRange("baseMaxSu", defaultSu, 256.0, 1_048_576.0);
            maxRpm = b.comment("Maximum rotational speed (RPM) at 100% throttle.")
                    .defineInRange("maxRpm", defaultRpm, 16.0, 256.0);
            baseFuelMbPerTick = b.comment("Kerosene consumption (mB/tick) at full load for the 1x1 variant.")
                    .defineInRange("baseFuelMbPerTick", defaultFuel, 0.01, 100.0);
            startupTicks = b.comment("Ignition warm-up duration in ticks before spooling begins.")
                    .defineInRange("startupTicks", defaultStartupTicks, 5, 600);
            spoolUpRate = b.comment("Spool fraction gained per tick (0.01 = 100 ticks to full spool).")
                    .defineInRange("spoolUpRate", defaultSpoolUp, 0.001, 0.25);
            spoolDownRate = b.comment("Spool fraction lost per tick when shutting down or starved.")
                    .defineInRange("spoolDownRate", defaultSpoolDown, 0.001, 0.25);
            b.pop();
        }
    }

    public static final class Client {
        public final ModConfigSpec.DoubleValue engineSoundVolume;

        Client(ModConfigSpec.Builder b) {
            b.push("audio");
            engineSoundVolume = b
                    .comment("Master volume multiplier for turbine engine sounds.")
                    .defineInRange("engineSoundVolume", 0.85, 0.0, 2.0);
            b.pop();
        }
    }
}
