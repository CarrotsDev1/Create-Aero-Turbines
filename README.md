# Create Aeronautics: Advanced Turbines (`aeroturbines`)

Source project for Minecraft **1.21.1** / **NeoForge 21.1.234+** / **Create 6.0.10** / **Create Aeronautics 1.3.3**.

## How to Build the `.jar`
1. Install **Java 21** (JDK 21).
2. Open a terminal in this folder and run:
   ```bash
   gradle build
   ```
   (Or open the folder in IntelliJ IDEA, let Gradle sync, and run the `build` task.)
3. Your compiled mod JAR will be generated at:
   `build/libs/aeroturbines-0.1.0.jar`

## Optional Polish Assets
- **Audio:** Drop mono `.ogg` files into `src/main/resources/assets/aeroturbines/sounds/` matching `sounds.json` (`turbofan_loop.ogg`, `turbojet_loop.ogg`, `turboprop_loop.ogg`, `turboshaft_loop.ogg`, `turbine_startup.ogg`, `turbine_shutdown.ogg`).
- **Ponder Schematics:** Save `turbine_fueling.nbt` and `turbine_throttle.nbt` into `src/main/resources/assets/aeroturbines/ponder/`.
