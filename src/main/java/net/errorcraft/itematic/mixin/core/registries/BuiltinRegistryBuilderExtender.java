package net.errorcraft.itematic.mixin.core.registries;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.core.registries.BuiltinRegistryBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import org.spongepowered.asm.mixin.Mixin;

import java.util.Objects;

@Mixin(BuiltinRegistryBuilder.class)
public class BuiltinRegistryBuilderExtender {
    @WrapMethod(
        method = "internalRegister"
    )
    private <T, R extends WritableRegistry<T>> R doNotAddDataDrivenRegistries(ResourceKey<? extends Registry<T>> name, R registry, BuiltinRegistryBuilder.RegistryBootstrap<T> loader, Operation<R> original) {
        if (Objects.equals(name, Registries.ITEM)) {
            return registry;
        }

        return original.call(name, registry, loader);
    }
}
