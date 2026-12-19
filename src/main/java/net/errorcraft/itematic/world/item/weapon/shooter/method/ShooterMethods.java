package net.errorcraft.itematic.world.item.weapon.shooter.method;

import net.errorcraft.itematic.world.item.weapon.shooter.method.methods.Chargeable;
import net.errorcraft.itematic.world.item.weapon.shooter.method.methods.Direct;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;

public class ShooterMethods {
    private ShooterMethods() {}

    public static void bootstrap(WritableRegistry<ShooterMethod<?>> registry) {
        Registry.register(registry, "direct", Direct.INSTANCE);
        Registry.register(registry, "chargeable", Chargeable.INSTANCE);
    }
}
