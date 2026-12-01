package aces.realwater;

import me.zed_0xff.zombie_buddy.Patch;
import zombie.iso.IsoCell;

// Compatibility adapter for the Real Water 1.0.5 update signature.
@Patch(className="com.realwater.RwVehicles", methodName="update", strictMatch=true)
public final class PatchRealWaterUpdate {
    @Patch.OnEnter
    public static void enter(@Patch.Argument(0) IsoCell cell, @Patch.Argument(1) float seconds) {
        AircraftWaterFilter.enter(cell);
    }

    @Patch.OnExit(onThrowable=Throwable.class)
    public static void exit() {
        AircraftWaterFilter.exit();
    }
}
