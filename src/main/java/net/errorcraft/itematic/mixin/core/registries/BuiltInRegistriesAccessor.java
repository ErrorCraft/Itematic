package net.errorcraft.itematic.mixin.core.registries;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.BuiltinRegistryBuilder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(BuiltInRegistries.class)
public interface BuiltInRegistriesAccessor {
    @Accessor("BUILDER")
    static BuiltinRegistryBuilder builder() {
        throw new AssertionError();
    }
}
