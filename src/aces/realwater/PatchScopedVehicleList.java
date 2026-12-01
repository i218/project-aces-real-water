package aces.realwater;

import java.util.Set;
import me.zed_0xff.zombie_buddy.Patch;
import zombie.iso.IsoCell;
import zombie.vehicles.BaseVehicle;

@Patch(className="zombie.iso.IsoCell", methodName="getVehicles", strictMatch=true)
public final class PatchScopedVehicleList {
    @Patch.OnExit
    public static void exit(@Patch.This IsoCell cell, @Patch.Return(readOnly=false) Set<BaseVehicle> vehicles) {
        vehicles = AircraftWaterFilter.vehicles(cell, vehicles);
    }
}
