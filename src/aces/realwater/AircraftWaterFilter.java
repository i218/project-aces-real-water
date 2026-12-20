package aces.realwater;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;
import se.krka.kahlua.integration.annotations.LuaMethod;
import zombie.iso.IsoCell;
import zombie.vehicles.BaseVehicle;

public final class AircraftWaterFilter {
    private static final Pattern SCRIPT_ID = Pattern.compile("[a-zA-Z0-9_]+[.][a-zA-Z0-9_.-]+");
    private static final Set<String> aircraft = ConcurrentHashMap.newKeySet();
    private static final ThreadLocal<ArrayDeque<Scope>> updates = new ThreadLocal<>();

    static {
        // Standalone coverage for the Highway catalog when Core is absent.
        aircraft.addAll(Set.of(
            "Base.VSCF16Block40", "Base.VSCRafaleB",
            "Base.Cessna172", "Base.PA18SuperCub", "Base.MidwestHornet", "Base.MiG29",
            "Base.UH1BHuey", "Base.MH92Nightfang", "Base.AH1SuperCobra", "Base.UH1",
            "Base.ALifeHeli", "Base.ALifeBlackHawk",
            "Base.ScrapMinicopter", "Base.Chinook", "Base.BlackHawk", "Base.LittleBird",
            "Base.Gyrocopter", "Base.HomemadeGyro", "Base.LV93BusinessJet", "Base.AirBuzzSparrow",
            "Base.NyxHummingbirdOlive", "Base.NyxHummingbirdDigital", "Base.NyxHummingbirdBlack", "Base.NyxHummingbirdUrban",
            "Base.NyxOrcaHex", "Base.NyxOrcaDigital", "Base.NyxOrcaBlack", "Base.NyxOrcaBlue",
            "Base.NyxHellcatGreen", "Base.NyxHellcatDigital", "Base.NyxHellcatLdf", "Base.NyxHellcatBlack"
        ));
    }

    private record Scope(IsoCell cell) {}

    private AircraftWaterFilter() {}

    @LuaMethod(name="AcesRealWaterRegisterAircraft", global=true)
    public static boolean register(String script) {
        if (script == null || !SCRIPT_ID.matcher(script).matches()) return false;
        aircraft.add(script);
        return true;
    }

    public static void enter(IsoCell cell) {
        ArrayDeque<Scope> stack = updates.get();
        if (stack == null) {
            stack = new ArrayDeque<>();
            updates.set(stack);
        }
        stack.push(new Scope(cell));
    }

    public static void exit() {
        ArrayDeque<Scope> stack = updates.get();
        if (stack == null) return;
        stack.pop();
        if (stack.isEmpty()) updates.remove();
    }

    public static Set<BaseVehicle> vehicles(IsoCell cell, Set<BaseVehicle> original) {
        ArrayDeque<Scope> stack = updates.get();
        if (stack == null || original == null || stack.peek().cell() != cell) return original;
        Set<BaseVehicle> filtered = null;
        for (BaseVehicle vehicle : original) {
            if (vehicle == null) continue;
            var script = vehicle.getScript();
            if (script == null || !aircraft.contains(script.getFullName())) continue;
            if (filtered == null) filtered = new HashSet<>(original);
            filtered.remove(vehicle);
        }
        return filtered == null ? original : filtered;
    }
}
