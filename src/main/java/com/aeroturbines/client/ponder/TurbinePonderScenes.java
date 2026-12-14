package com.aeroturbines.client.ponder;

import com.aeroturbines.content.engine.AbstractTurbineBlockEntity;
import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

public final class TurbinePonderScenes {

    public static void fuelingAndIgnition(SceneBuilder scene, SceneBuildingUtil util) {
        scene.title("turbine_fueling", "Fueling & Starting a Turbine Engine");
        scene.configureBasePlate(0, 0, 5);
        scene.showBasePlate();
        scene.idle(10);

        BlockPos enginePos = util.grid().at(2, 1, 2);
        BlockPos tankPos = util.grid().at(0, 1, 2);

        scene.world().showSection(util.select().position(enginePos), Direction.DOWN);
        scene.idle(15);

        scene.overlay().showText(70)
                .text("Turbine engines generate high rotational energy (SU) from Kerosene.")
                .pointAt(util.vector().topOf(enginePos))
                .placeNearTarget();
        scene.idle(80);

        scene.world().showSection(util.select().fromTo(0, 1, 2, 1, 1, 2), Direction.EAST);
        scene.idle(15);

        scene.overlay().showText(75)
                .text("Pump Kerosene into any side of the engine—or any structural block on 1x2 and 2x2 models.")
                .pointAt(util.vector().topOf(tankPos))
                .placeNearTarget();
        scene.idle(85);

        scene.overlay().showControls(util.vector().topOf(enginePos), Pointing.DOWN, 40)
                .rightClick();
        scene.idle(10);

        scene.world().modifyBlockEntity(enginePos, AbstractTurbineBlockEntity.class,
                AbstractTurbineBlockEntity::toggleManualIgnition);

        scene.overlay().showText(80)
                .text("Right-click to ignite. Turbines spool up gradually and burn more Kerosene under heavy load.")
                .pointAt(util.vector().topOf(enginePos))
                .placeNearTarget();
        scene.idle(90);

        scene.markAsFinished();
    }

    public static void throttleAndDrivetrain(SceneBuilder scene, SceneBuildingUtil util) {
        scene.title("turbine_throttle", "Throttle Control & Aircraft Drivetrains");
        scene.configureBasePlate(0, 0, 5);
        scene.showBasePlate();
        scene.idle(10);

        BlockPos leverPos = util.grid().at(2, 1, 3);
        BlockPos shaftPos = util.grid().at(2, 1, 1);

        scene.world().showSection(util.select().fromTo(0, 1, 0, 4, 2, 4), Direction.DOWN);
        scene.idle(20);

        scene.overlay().showText(80)
                .text("Redstone signal strength (1-15) controls throttle directly—ideal for cockpit Analog Levers and Redstone Links.")
                .pointAt(util.vector().topOf(leverPos))
                .placeNearTarget();
        scene.idle(90);

        scene.overlay().showText(85)
                .text("Turboprops drive forward shafts for propellers; Turboshafts output vertically for helicopter rotors.")
                .pointAt(util.vector().centerOf(shaftPos))
                .placeNearTarget();
        scene.idle(95);

        scene.markAsFinished();
    }
}
