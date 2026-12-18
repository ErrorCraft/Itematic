package net.errorcraft.itematic.world.item.weapon.melee.behavior;

import com.mojang.serialization.Codec;
import net.errorcraft.itematic.core.registries.ItematicBuiltInRegistries;
import net.errorcraft.itematic.world.item.weapon.melee.behavior.component.DisablesBlockingMeleeWeapon;
import net.errorcraft.itematic.world.item.weapon.melee.behavior.component.KineticMeleeWeapon;
import net.errorcraft.itematic.world.item.weapon.melee.behavior.component.PiercingMeleeWeapon;
import net.errorcraft.itematic.world.item.weapon.melee.behavior.component.SmashingMeleeWeapon;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentType;

import java.util.function.UnaryOperator;

public class MeleeWeaponComponents {
    public static final Codec<DataComponentType<?>> COMPONENT_CODEC = Codec.lazyInitialized(ItematicBuiltInRegistries.MELEE_WEAPON_COMPONENT_TYPE::byNameCodec);
    public static final Codec<DataComponentMap> CODEC = DataComponentMap.makeCodec(COMPONENT_CODEC);
    public static final DataComponentType<SmashingMeleeWeapon> SMASHING = create(builder -> builder.persistent(SmashingMeleeWeapon.CODEC));
    public static final DataComponentType<KineticMeleeWeapon> KINETIC = create(builder -> builder.persistent(KineticMeleeWeapon.CODEC));
    public static final DataComponentType<PiercingMeleeWeapon> PIERCING = create(builder -> builder.persistent(PiercingMeleeWeapon.CODEC));
    public static final DataComponentType<DisablesBlockingMeleeWeapon> DISABLES_BLOCKING = create(builder -> builder.persistent(DisablesBlockingMeleeWeapon.CODEC));

    private MeleeWeaponComponents() {}

    private static <T> DataComponentType<T> create(UnaryOperator<DataComponentType.Builder<T>> builder) {
        return builder.apply(DataComponentType.builder()).build();
    }

    public static void bootstrap(WritableRegistry<DataComponentType<?>> registry) {
        Registry.register(registry, "smashing", SMASHING);
        Registry.register(registry, "kinetic", KINETIC);
        Registry.register(registry, "piercing", PIERCING);
        Registry.register(registry, "disables_blocking", DISABLES_BLOCKING);
    }
}
