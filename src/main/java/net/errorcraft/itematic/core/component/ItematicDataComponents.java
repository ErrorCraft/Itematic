package net.errorcraft.itematic.core.component;

import net.errorcraft.itematic.core.dispenser.behavior.DispenseBehavior;
import net.errorcraft.itematic.network.codec.ItematicStreamCodecs;
import net.errorcraft.itematic.util.ItematicCodecs;
import net.errorcraft.itematic.world.item.Items;
import net.errorcraft.itematic.world.item.behavior.behaviors.ItemHolderItemBehavior;
import net.errorcraft.itematic.world.item.component.BlockBrusher;
import net.errorcraft.itematic.world.item.component.BlockPlacerComponent;
import net.errorcraft.itematic.world.item.component.Bucket;
import net.errorcraft.itematic.world.item.component.Castable;
import net.errorcraft.itematic.world.item.component.ConsumableComponent;
import net.errorcraft.itematic.world.item.component.EntityController;
import net.errorcraft.itematic.world.item.component.EntityPlacerComponent;
import net.errorcraft.itematic.world.item.component.GliderFuel;
import net.errorcraft.itematic.world.item.component.ItemDamageRules;
import net.errorcraft.itematic.world.item.component.ProjectileComponent;
import net.errorcraft.itematic.world.item.component.SuspiciousStewEffectProvider;
import net.errorcraft.itematic.world.item.component.Throwable;
import net.errorcraft.itematic.world.item.component.UseCooldownMoment;
import net.errorcraft.itematic.world.item.component.ZoomFieldOfViewMultiplier;
import net.errorcraft.itematic.world.item.component.ZoomSounds;
import net.errorcraft.itematic.world.item.equipment.Glider;
import net.errorcraft.itematic.world.item.holder.ItemHolderSounds;
import net.errorcraft.itematic.world.item.holder.rule.ItemHolderRules;
import net.errorcraft.itematic.world.item.use.duration.UseDuration;
import net.errorcraft.itematic.world.item.weapon.melee.SmashingWeapon;
import net.errorcraft.itematic.world.item.weapon.melee.WeaponAttackDamage;
import net.errorcraft.itematic.world.item.weapon.shooter.ChargedPowerRules;
import net.errorcraft.itematic.world.item.weapon.shooter.ChargingSounds;
import net.errorcraft.itematic.world.item.weapon.shooter.method.ShooterMethod;
import net.errorcraft.itematic.world.level.block.entity.SignModifier;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Unit;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.ItemUseAnimation;
import org.apache.commons.lang3.math.Fraction;

import java.util.Set;
import java.util.function.UnaryOperator;

public class ItematicDataComponents {
    public static final DataComponentType<Identifier> ITEM_BAR_STYLE = create(
        builder -> builder.persistent(Identifier.CODEC)
            .networkSynchronized(Identifier.STREAM_CODEC)
            .cacheEncoding()
    );
    public static final DataComponentType<Unit> PRESERVE_DAMAGED_ITEM = create(
        builder -> builder.persistent(Unit.CODEC)
            .networkSynchronized(Unit.STREAM_CODEC)
    );
    public static final DataComponentType<Holder<Item>> ENCHANT_RESULT_ITEM = create(
        builder -> builder.persistent(Item.CODEC)
            .networkSynchronized(Item.STREAM_CODEC)
    );
    public static final DataComponentType<Holder<Item>> GRIND_RESULT_ITEM = create(
        builder -> builder.persistent(Item.CODEC)
            .networkSynchronized(Item.STREAM_CODEC)
    );
    public static final DataComponentType<Holder<DispenseBehavior>> DISPENSE_BEHAVIOR = create(
        builder -> builder.persistent(DispenseBehavior.CODEC)
            .networkSynchronized(DispenseBehavior.STREAM_CODEC)
    );
    public static final DataComponentType<UseDuration> USE_DURATION = create(
        builder -> builder.persistent(UseDuration.CODEC)
            .networkSynchronized(UseDuration.STREAM_CODEC)
            .cacheEncoding()
    );
    public static final DataComponentType<Set<UseDuration.Pass>> USE_PASSES = create(
        builder -> builder.persistent(UseDuration.Pass.SET_CODEC)
            .networkSynchronized(UseDuration.Pass.SET_STREAM_CODEC)
            .cacheEncoding()
    );
    public static final DataComponentType<Unit> HAS_USE_PARTICLES = create(
        builder -> builder.persistent(Unit.CODEC)
            .networkSynchronized(Unit.STREAM_CODEC)
    );
    public static final DataComponentType<ItemUseAnimation> USE_ANIMATION = create(
        builder -> builder.persistent(ItemUseAnimation.CODEC)
            .networkSynchronized(ItemUseAnimation.STREAM_CODEC)
    );
    public static final DataComponentType<Holder<SoundEvent>> USE_SOUND = create(
        builder -> builder.persistent(SoundEvent.CODEC)
            .networkSynchronized(SoundEvent.STREAM_CODEC)
    );
    public static final DataComponentType<UseCooldownMoment> USE_COOLDOWN_MOMENT = create(
        builder -> builder.persistent(UseCooldownMoment.CODEC)
            .networkSynchronized(UseCooldownMoment.STREAM_CODEC)
    );
    public static final DataComponentType<ConsumableComponent> CONSUMABLE = create(
        builder -> builder.persistent(ConsumableComponent.CODEC)
            .networkSynchronized(ConsumableComponent.STREAM_CODEC)
            .cacheEncoding()
    );
    public static final DataComponentType<WeaponAttackDamage> WEAPON_ATTACK_DAMAGE = create(
        builder -> builder.persistent(WeaponAttackDamage.CODEC)
            .networkSynchronized(WeaponAttackDamage.STREAM_CODEC)
            .cacheEncoding()
    );
    public static final DataComponentType<Double> ATTACK_SPEED_MULTIPLIER = create(
        builder -> builder.persistent(ItematicCodecs.NON_NEGATIVE_DOUBLE)
            .networkSynchronized(ByteBufCodecs.DOUBLE)
            .cacheEncoding()
    );
    public static final DataComponentType<SmashingWeapon> SMASHING_WEAPON = create(
        builder -> builder.persistent(SmashingWeapon.CODEC)
            .networkSynchronized(SmashingWeapon.STREAM_CODEC)
            .cacheEncoding()
    );
    public static final DataComponentType<ShooterMethod<?>> SHOOTER_METHOD = create(
        builder -> builder.persistent(ShooterMethod.CODEC)
            .networkSynchronized(ShooterMethod.STREAM_CODEC)
    );
    public static final DataComponentType<ItemDamageRules> SHOOTER_DAMAGE_RULES = create(
        builder -> builder.persistent(ItemDamageRules.CODEC)
            .networkSynchronized(ItemDamageRules.STREAM_CODEC)
            .cacheEncoding()
    );
    public static final DataComponentType<HolderSet<Item>> SHOOTER_AMMUNITION = create(
        builder -> builder.persistent(Items.LIST_CODEC)
            .networkSynchronized(Items.LIST_STREAM_CODEC)
            .cacheEncoding()
    );
    public static final DataComponentType<HolderSet<Item>> SHOOTER_HELD_AMMUNITION = create(
        builder -> builder.persistent(Items.LIST_CODEC)
            .networkSynchronized(Items.LIST_STREAM_CODEC)
            .cacheEncoding()
    );
    public static final DataComponentType<Integer> SHOOTER_RANGE = create(
        builder -> builder.persistent(ExtraCodecs.POSITIVE_INT)
            .networkSynchronized(ByteBufCodecs.VAR_INT)
    );
    public static final DataComponentType<Holder<SoundEvent>> SHOOTER_SHOOT_SOUND = create(
        builder -> builder.persistent(SoundEvent.CODEC)
            .networkSynchronized(SoundEvent.STREAM_CODEC)
    );
    public static final DataComponentType<Float> SHOOTER_DEFAULT_CHARGE_TIME = create(
        builder -> builder.persistent(ExtraCodecs.NON_NEGATIVE_FLOAT)
            .networkSynchronized(ByteBufCodecs.FLOAT)
            .cacheEncoding()
    );
    public static final DataComponentType<CrossbowItem.ChargingSounds> SHOOTER_DEFAULT_CHARGING_SOUNDS = create(
        builder -> builder.persistent(CrossbowItem.ChargingSounds.CODEC)
            .networkSynchronized(ChargingSounds.STREAM_CODEC)
            .cacheEncoding()
    );
    public static final DataComponentType<ChargedPowerRules> SHOOTER_CHARGED_POWER_RULES = create(
        builder -> builder.persistent(ChargedPowerRules.CODEC)
            .networkSynchronized(ChargedPowerRules.STREAM_CODEC)
    );
    public static final DataComponentType<BlockPlacerComponent> BLOCK_PLACER = create(
        builder -> builder.persistent(BlockPlacerComponent.CODEC)
            .networkSynchronized(BlockPlacerComponent.STREAM_CODEC)
            .cacheEncoding()
    );
    public static final DataComponentType<SignModifier> SIGN_MODIFIER = create(
        builder -> builder.persistent(SignModifier.CODEC)
            .networkSynchronized(SignModifier.STREAM_CODEC)
            .cacheEncoding()
    );
    public static final DataComponentType<BlockBrusher> BLOCK_BRUSHER = create(
        builder -> builder.persistent(BlockBrusher.CODEC)
            .networkSynchronized(BlockBrusher.STREAM_CODEC)
            .cacheEncoding()
    );
    public static final DataComponentType<EntityPlacerComponent> ENTITY_PLACER = create(
        builder -> builder.persistent(EntityPlacerComponent.CODEC)
            .networkSynchronized(EntityPlacerComponent.STREAM_CODEC)
            .cacheEncoding()
    );
    public static final DataComponentType<EntityController> ENTITY_CONTROLLER = create(
        builder -> builder.persistent(EntityController.CODEC)
            .networkSynchronized(EntityController.STREAM_CODEC)
            .cacheEncoding()
    );
    public static final DataComponentType<ProjectileComponent> PROJECTILE = create(
        builder -> builder.persistent(ProjectileComponent.CODEC)
            .networkSynchronized(ProjectileComponent.STREAM_CODEC)
            .cacheEncoding()
    );
    public static final DataComponentType<Throwable> THROWABLE = create(
        builder -> builder.persistent(Throwable.CODEC)
            .networkSynchronized(Throwable.STREAM_CODEC)
            .cacheEncoding()
    );
    public static final DataComponentType<Bucket> BUCKET = create(
        builder -> builder.persistent(Bucket.CODEC)
            .networkSynchronized(Bucket.STREAM_CODEC)
            .cacheEncoding()
    );
    public static final DataComponentType<Glider> GLIDER = create(
        builder -> builder.persistent(Glider.CODEC)
            .networkSynchronized(Glider.STREAM_CODEC)
            .cacheEncoding()
    );
    public static final DataComponentType<GliderFuel> GLIDER_FUEL = create(
        builder -> builder.persistent(GliderFuel.CODEC)
            .networkSynchronized(GliderFuel.STREAM_CODEC)
    );
    public static final DataComponentType<Fraction> ITEM_HOLDER_CAPACITY = create(
        builder -> builder.persistent(ItemHolderItemBehavior.CAPACITY_CODEC)
            .networkSynchronized(ItematicStreamCodecs.FRACTION)
            .cacheEncoding()
    );
    public static final DataComponentType<ItemHolderRules> ITEM_HOLDER_RULES = create(
        builder -> builder.persistent(ItemHolderRules.CODEC)
            .networkSynchronized(ItemHolderRules.STREAM_CODEC)
            .cacheEncoding()
    );
    public static final DataComponentType<ItemHolderSounds> ITEM_HOLDER_SOUNDS = create(
        builder -> builder.persistent(ItemHolderSounds.CODEC)
            .networkSynchronized(ItemHolderSounds.STREAM_CODEC)
            .cacheEncoding()
    );
    public static final DataComponentType<Castable> CASTABLE = create(
        builder -> builder.persistent(Castable.CODEC)
            .networkSynchronized(Castable.STREAM_CODEC)
            .cacheEncoding()
    );
    public static final DataComponentType<ZoomSounds> ZOOM_SOUNDS = create(
        builder -> builder.persistent(ZoomSounds.CODEC)
            .networkSynchronized(ZoomSounds.STREAM_CODEC)
    );
    public static final DataComponentType<ZoomFieldOfViewMultiplier> ZOOM_FIELD_OF_VIEW_MULTIPLIER = create(
        builder -> builder.persistent(ZoomFieldOfViewMultiplier.CODEC)
            .networkSynchronized(ZoomFieldOfViewMultiplier.STREAM_CODEC)
    );
    public static final DataComponentType<Holder<Item>> SIGN_RESULT_ITEM = create(
        builder -> builder.persistent(Item.CODEC)
            .networkSynchronized(Item.STREAM_CODEC)
    );
    public static final DataComponentType<ItemStackTemplate> COOKING_FUEL_REMAINDER = create(
        builder -> builder.persistent(ItemStackTemplate.CODEC)
            .networkSynchronized(ItemStackTemplate.STREAM_CODEC)
    );
    public static final DataComponentType<Identifier> SMITHING_TEMPLATE_DISPLAY = create(
        builder -> builder.persistent(Identifier.CODEC)
            .networkSynchronized(Identifier.STREAM_CODEC)
            .cacheEncoding()
    );
    public static final DataComponentType<SuspiciousStewEffectProvider> PROVIDES_SUSPICIOUS_STEW_EFFECTS = create(
        builder -> builder.persistent(SuspiciousStewEffectProvider.CODEC)
            .networkSynchronized(SuspiciousStewEffectProvider.STREAM_CODEC)
            .cacheEncoding()
    );
    public static final DataComponentType<DyeColor> BANNER_BASE_COLOR = create(
        builder -> builder.persistent(DyeColor.CODEC)
            .networkSynchronized(DyeColor.STREAM_CODEC)
    );

    private ItematicDataComponents() {}

    public static void bootstrap(Registry<DataComponentType<?>> registry) {
        // Common item data
        Registry.register(registry, "item_bar_style", ITEM_BAR_STYLE);
        Registry.register(registry, "preserve_damaged_item", PRESERVE_DAMAGED_ITEM);
        Registry.register(registry, "enchant_result_item", ENCHANT_RESULT_ITEM);
        Registry.register(registry, "grind_result_item", GRIND_RESULT_ITEM);
        Registry.register(registry, "dispense_behavior", DISPENSE_BEHAVIOR);
        Registry.register(registry, "use_duration", USE_DURATION);
        Registry.register(registry, "use_passes", USE_PASSES);
        Registry.register(registry, "has_use_particles", HAS_USE_PARTICLES);
        Registry.register(registry, "use_animation", USE_ANIMATION);
        Registry.register(registry, "use_sound", USE_SOUND);
        Registry.register(registry, "use_cooldown_moment", USE_COOLDOWN_MOMENT);
        Registry.register(registry, "consumable", CONSUMABLE);

        // Weapon item interactions
        Registry.register(registry, "weapon_attack_damage", WEAPON_ATTACK_DAMAGE);
        Registry.register(registry, "attack_speed_multiplier", ATTACK_SPEED_MULTIPLIER);
        Registry.register(registry, "smashing_weapon", SMASHING_WEAPON);
        Registry.register(registry, "shooter_method", SHOOTER_METHOD);
        Registry.register(registry, "shooter_damage_rules", SHOOTER_DAMAGE_RULES);
        Registry.register(registry, "shooter_ammunition", SHOOTER_AMMUNITION);
        Registry.register(registry, "shooter_held_ammunition", SHOOTER_HELD_AMMUNITION);
        Registry.register(registry, "shooter_range", SHOOTER_RANGE);
        Registry.register(registry, "shooter_shoot_sound", SHOOTER_SHOOT_SOUND);
        Registry.register(registry, "shooter_default_charge_time", SHOOTER_DEFAULT_CHARGE_TIME);
        Registry.register(registry, "shooter_default_charging_sounds", SHOOTER_DEFAULT_CHARGING_SOUNDS);
        Registry.register(registry, "shooter_charged_power_rules", SHOOTER_CHARGED_POWER_RULES);

        // Block, entity and fluid item interactions
        Registry.register(registry, "block_placer", BLOCK_PLACER);
        Registry.register(registry, "sign_modifier", SIGN_MODIFIER);
        Registry.register(registry, "block_brusher", BLOCK_BRUSHER);
        Registry.register(registry, "entity_placer", ENTITY_PLACER);
        Registry.register(registry, "entity_controller", ENTITY_CONTROLLER);
        Registry.register(registry, "projectile", PROJECTILE);
        Registry.register(registry, "throwable", THROWABLE);
        Registry.register(registry, "bucket", BUCKET);

        // Player item interactions
        Registry.register(registry, "glider", GLIDER);
        Registry.register(registry, "glider_fuel", GLIDER_FUEL);
        Registry.register(registry, "item_holder_capacity", ITEM_HOLDER_CAPACITY);
        Registry.register(registry, "item_holder_rules", ITEM_HOLDER_RULES);
        Registry.register(registry, "item_holder_sounds", ITEM_HOLDER_SOUNDS);
        Registry.register(registry, "castable", CASTABLE);
        Registry.register(registry, "zoom_sounds", ZOOM_SOUNDS);
        Registry.register(registry, "zoom_field_of_view_multiplier", ZOOM_FIELD_OF_VIEW_MULTIPLIER);
        Registry.register(registry, "sign_result_item", SIGN_RESULT_ITEM);

        // World item interactions
        Registry.register(registry, "cooking_fuel_remainder", COOKING_FUEL_REMAINDER);
        Registry.register(registry, "smithing_template_display", SMITHING_TEMPLATE_DISPLAY);
        Registry.register(registry, "provides_suspicious_stew_effects", PROVIDES_SUSPICIOUS_STEW_EFFECTS);
        Registry.register(registry, "banner_base_color", BANNER_BASE_COLOR);
    }

    private static <T> DataComponentType<T> create(UnaryOperator<DataComponentType.Builder<T>> builder) {
        return builder.apply(DataComponentType.builder()).build();
    }
}
