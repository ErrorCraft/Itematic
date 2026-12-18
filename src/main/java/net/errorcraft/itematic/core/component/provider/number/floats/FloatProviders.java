package net.errorcraft.itematic.core.component.provider.number.floats;

import net.errorcraft.itematic.core.component.provider.number.floats.providers.CustomDataProvider;
import net.errorcraft.itematic.core.component.provider.number.floats.providers.CustomModelDataProvider;
import net.errorcraft.itematic.core.component.provider.number.floats.providers.DamageProvider;
import net.errorcraft.itematic.core.component.provider.number.floats.providers.FoodProvider;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;

public class FloatProviders {
    private FloatProviders() {}

    public static void bootstrap(WritableRegistry<FloatProvider.Type<?, ?>> registry) {
        Registry.register(registry, "food", FoodProvider.TYPE);
        Registry.register(registry, "damage", DamageProvider.TYPE);
        Registry.register(registry, "custom_data", CustomDataProvider.TYPE);
        Registry.register(registry, "custom_model_data", CustomModelDataProvider.TYPE);
    }
}
