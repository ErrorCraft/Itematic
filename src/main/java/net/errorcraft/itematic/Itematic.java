package net.errorcraft.itematic;

import net.errorcraft.itematic.core.registries.ItematicBuiltInRegistries;
import net.errorcraft.itematic.network.syncher.ItematicEntityDataSerializers;
import net.errorcraft.itematic.util.context.ItematicContextKeys;
import net.fabricmc.api.ModInitializer;

public class Itematic implements ModInitializer {
    @Override
    public void onInitialize() {
        ItematicBuiltInRegistries.bootstrap();
        ItematicContextKeys.bootstrap();
        ItematicEntityDataSerializers.bootstrap();
    }
}
