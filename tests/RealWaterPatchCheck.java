import aces.realwater.AircraftWaterFilter;
import aces.realwater.PatchRealWaterUpdate;
import aces.realwater.PatchScopedVehicleList;
import java.lang.instrument.ClassDefinition;
import java.lang.instrument.Instrumentation;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.bytebuddy.ByteBuddy;
import net.bytebuddy.asm.Advice;
import net.bytebuddy.matcher.ElementMatchers;
import zombie.iso.IsoCell;
import zombie.network.GameClient;
import zombie.network.GameServer;
import zombie.scripting.objects.ScriptModule;
import zombie.scripting.objects.VehicleScript;
import zombie.vehicles.BaseVehicle;

/** Runs Real Water's actual update with Zombie Buddy's converted advice. */
public final class RealWaterPatchCheck {
    public static Instrumentation instrumentation;

    public static void premain(String arguments, Instrumentation agent) {
        instrumentation = agent;
    }

    private static void check(boolean OK, String message) {
        if (!OK) throw new AssertionError(message);
    }

    private static Field field(Class<?> type, String name) throws Exception {
        Field field = type.getDeclaredField(name);
        field.setAccessible(true);
        return field;
    }

    private static Object allocate(Class<?> type) throws Exception {
        var unsafe = (sun.misc.Unsafe)field(sun.misc.Unsafe.class, "theUnsafe").get(null);
        return unsafe.allocateInstance(type);
    }

    private static BaseVehicle vehicle(String name) throws Exception {
        var vehicle = (BaseVehicle)allocate(BaseVehicle.class);
        var module = new ScriptModule();
        module.name = "Base";
        var script = new VehicleScript();
        script.setModule(module);
        field(VehicleScript.class, "name").set(script, name);
        field(BaseVehicle.class, "script").set(vehicle, script);
        var transform = new zombie.core.physics.Transform();
        transform.basis.zero(); // No horizontal vector, so wet() needs no real map.
        field(BaseVehicle.class, "jniTransform").set(vehicle, transform);
        return vehicle;
    }

    private static byte[] patch(Class<?> target, Class<?> advice, String method) throws Exception {
        var converter = Class.forName("me.zed_0xff.zombie_buddy.PatchTransformer").getDeclaredMethod(
            "transformPatchClass", Class.class, Instrumentation.class, int.class, boolean.class);
        converter.setAccessible(true);
        Class<?> converted = (Class<?>)converter.invoke(null, advice, instrumentation, 0, false);
        return new ByteBuddy().redefine(target)
            .visit(Advice.to(converted).on(ElementMatchers.named(method))).make().getBytes();
    }

    public static void main(String[] args) throws Exception {
        Path game = Path.of(args[0]);
        var fs = zombie.ZomboidFileSystem.instance;
        fs.base.set(game.toFile());
        var workdir = (zombie.ZomboidFileSystem.PZFolder)field(zombie.ZomboidFileSystem.class, "workdir").get(fs);
        workdir.set(game.resolve("media").toFile());
        zombie.Lua.LuaManager.init();
        zombie.SandboxOptions.getInstance();

        var plane = vehicle("Cessna172");
        var rotorcraft = vehicle("UH1BHuey");
        var sparrow = vehicle("AirBuzzSparrow");
        var ftz = vehicle("NyxHellcatLdf");
        var car = vehicle("FixtureCar");
        var custom = vehicle("FixtureAircraft");
        var cell = (IsoCell)allocate(IsoCell.class);
        var other = (IsoCell)allocate(IsoCell.class);
        var protectedVehicles = Set.of(plane, rotorcraft, sparrow, ftz, custom, vehicle("ALifeHeli"), vehicle("ALifeBlackHawk"), vehicle("VSCF16Block40"), vehicle("VSCRafaleB"));
        Set<BaseVehicle> all = new HashSet<>(protectedVehicles);
        all.add(car);
        check(AircraftWaterFilter.register("Base.FixtureAircraft"), "custom opt-in");
        check(!AircraftWaterFilter.register("FixtureAircraft"), "partial ID accepted");
        AircraftWaterFilter.enter(cell);
        check(AircraftWaterFilter.vehicles(other, all) == all, "different cell affected");
        check(AircraftWaterFilter.vehicles(cell, all).equals(Set.of(car)), "aircraft or car classification");
        AircraftWaterFilter.enter(other);
        AircraftWaterFilter.exit();
        check(AircraftWaterFilter.vehicles(cell, all).equals(Set.of(car)), "nested scope lost");
        AircraftWaterFilter.exit();
        check(AircraftWaterFilter.vehicles(cell, all) == all && all.size() == protectedVehicles.size() + 1, "world set altered");

        Class<?> water = Class.forName("com.realwater.RwVehicles");
        // Only the map lookup is stubbed. Real Water still runs its own wet() and altitude checks.
        instrumentation.redefineClasses(new ClassDefinition(BaseVehicle.class,
            new ByteBuddy().redefine(BaseVehicle.class).method(ElementMatchers.named("getSquare"))
                .intercept(net.bytebuddy.implementation.StubMethod.INSTANCE).make().getBytes()));
        // Real Water 1.0.6 classifies boats only after its altitude guard.
        var update = water.getDeclaredMethod("update", IsoCell.class, float.class);
        update.setAccessible(true);
        var boats = (Map<?, ?>)field(water, "boats").get(null);
        float level = field(water, "LEVEL").getFloat(null);
        field(IsoCell.class, "vehicles").set(cell, new HashSet<>(Set.of(plane)));
        GameClient.client = true;
        for (float height : new float[]{0.76f, 0.75f, 0.74f}) {
            boats.clear();
            plane.jniTransform.origin.y = height * level;
            update.invoke(null, cell, .1f);
            check(boats.containsKey("Cessna172") == (height <= .75f), "native threshold " + height);
        }
        plane.jniTransform.origin.y = 0f;
        boats.clear();
        instrumentation.redefineClasses(
            new ClassDefinition(water, patch(water, PatchRealWaterUpdate.class, "update")),
            new ClassDefinition(IsoCell.class, patch(IsoCell.class, PatchScopedVehicleList.class, "getVehicles")));
        field(IsoCell.class, "vehicles").set(cell, new HashSet<>(protectedVehicles));
        @SuppressWarnings("unchecked")
        var state = (Map<BaseVehicle, float[]>)field(water, "state").get(null);
        for (String mode : new String[]{"singleplayer", "client", "dedicated"}) {
            GameClient.client = mode.equals("client");
            GameServer.server = mode.equals("dedicated");
            for (var aircraft : protectedVehicles) state.put(aircraft, new float[15]);
            update.invoke(null, cell, .1f);
            check(boats.isEmpty(), "Real Water classified protected aircraft in " + mode);
            check(state.isEmpty(), "stale Real Water state in " + mode);
            check(cell.getVehicles().equals(protectedVehicles), "world query filtered in " + mode);
        }
        field(IsoCell.class, "vehicles").set(cell, new HashSet<>(Set.of(plane, car)));
        update.invoke(null, cell, .1f);
        check(boats.keySet().equals(Set.of("FixtureCar")), "mixed cell classification");
        try {
            update.invoke(null, null, .1f);
            throw new AssertionError("exception fixture did not throw");
        } catch (InvocationTargetException expected) {
            check(cell.getVehicles().contains(plane), "exception leaked scope");
        }
        System.out.println("PASS Real Water update in SP, MP client and dedicated modes");
    }
}
