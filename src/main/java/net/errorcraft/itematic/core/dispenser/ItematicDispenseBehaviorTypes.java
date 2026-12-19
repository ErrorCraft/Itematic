package net.errorcraft.itematic.core.dispenser;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;
import net.minecraft.core.dispenser.DispenseBehavior;

public class ItematicDispenseBehaviorTypes {
    private ItematicDispenseBehaviorTypes() {}

    public static void bootstrap(Registry<MapCodec<? extends DispenseBehavior>> registry) {
        Registry.register(registry, "action", ActionDispenseBehavior.MAP_CODEC);
    }
}
