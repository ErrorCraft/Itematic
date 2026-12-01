package net.errorcraft.itematic.core.component;

import net.errorcraft.itematic.core.dispenser.behavior.DispenseBehavior;
import net.errorcraft.itematic.network.codec.ItematicStreamCodecs;
import net.errorcraft.itematic.util.ItematicCodecs;
import net.errorcraft.itematic.world.item.ItemInteractions;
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
import net.minecraft.core.registries.BuiltInRegistries;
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
    public static final DataComponentType<UseDuration> USE_DURATION = register(
        "use_duration",
        builder -> builder.persistent(UseDuration.CODEC)
            .networkSynchronized(UseDuration.STREAM_CODEC)
            .cacheEncoding()
    );
    public static final DataComponentType<Set<UseDuration.Pass>> USE_PASSES = register(
        "use_passes",
        builder -> builder.persistent(UseDuration.Pass.SET_CODEC)
            .networkSynchronized(UseDuration.Pass.SET_STREAM_CODEC)
            .cacheEncoding()
    );
    public static final DataComponentType<Unit> HAS_USE_PARTICLES = register(
        "has_use_particles",
        builder -> builder.persistent(Unit.CODEC)
            .networkSynchronized(Unit.STREAM_CODEC)
    );
    public static final DataComponentType<ItemUseAnimation> USE_ANIMATION = register(
        "use_animation",
        builder -> builder.persistent(ItemUseAnimation.CODEC)
            .networkSynchronized(ItemUseAnimation.STREAM_CODEC)
    );
    public static final DataComponentType<Holder<SoundEvent>> USE_SOUND = register(
        "use_sound",
        builder -> builder.persistent(SoundEvent.CODEC)
            .networkSynchronized(SoundEvent.STREAM_CODEC)
    );
    public static final DataComponentType<UseCooldownMoment> USE_COOLDOWN_MOMENT = register(
        "use_cooldown_moment",
        builder -> builder.persistent(UseCooldownMoment.CODEC)
            .networkSynchronized(UseCooldownMoment.STREAM_CODEC)
    );
    public static final DataComponentType<ConsumableComponent> CONSUMABLE = register(
        "consumable",
        builder -> builder.persistent(ConsumableComponent.CODEC)
            .networkSynchronized(ConsumableComponent.STREAM_CODEC)
            .cacheEncoding()
    );
    public static final DataComponentType<HolderSet<Item>> SHOOTER_AMMUNITION = register(
        "shooter_ammunition",
        builder -> builder.persistent(Items.LIST_CODEC)
            .networkSynchronized(Items.LIST_STREAM_CODEC)
            .cacheEncoding()
    );
    public static final DataComponentType<HolderSet<Item>> SHOOTER_HELD_AMMUNITION = register(
        "shooter_held_ammunition",
        builder -> builder.persistent(Items.LIST_CODEC)
            .networkSynchronized(Items.LIST_STREAM_CODEC)
            .cacheEncoding()
    );
    public static final DataComponentType<Double> ATTACK_SPEED_MULTIPLIER = register(
        "attack_speed_multiplier",
        builder -> builder.persistent(ItematicCodecs.NON_NEGATIVE_DOUBLE)
            .networkSynchronized(ByteBufCodecs.DOUBLE)
            .cacheEncoding()
    );
    public static final DataComponentType<WeaponAttackDamage> WEAPON_ATTACK_DAMAGE = register(
        "weapon_attack_damage",
        builder -> builder.persistent(WeaponAttackDamage.CODEC)
            .networkSynchronized(WeaponAttackDamage.STREAM_CODEC)
            .cacheEncoding()
    );
    public static final DataComponentType<Identifier> ITEM_BAR_STYLE = register(
        "item_bar_style",
        builder -> builder.persistent(Identifier.CODEC)
            .networkSynchronized(Identifier.STREAM_CODEC)
            .cacheEncoding()
    );
    public static final DataComponentType<Identifier> SMITHING_TEMPLATE_DISPLAY = register(
        "smithing_template_display",
        builder -> builder.persistent(Identifier.CODEC)
            .networkSynchronized(Identifier.STREAM_CODEC)
            .cacheEncoding()
    );
    public static final DataComponentType<Fraction> ITEM_HOLDER_CAPACITY = register(
        "item_holder_capacity",
        builder -> builder.persistent(ItemHolderItemBehavior.CAPACITY_CODEC)
            .networkSynchronized(ItematicStreamCodecs.FRACTION)
            .cacheEncoding()
    );
    public static final DataComponentType<ItemHolderRules> ITEM_HOLDER_RULES = register(
        "item_holder_rules",
        builder -> builder.persistent(ItemHolderRules.CODEC)
            .networkSynchronized(ItemHolderRules.STREAM_CODEC)
            .cacheEncoding()
    );
    public static final DataComponentType<ItemHolderSounds> ITEM_HOLDER_SOUNDS = register(
        "item_holder_sounds",
        builder -> builder.persistent(ItemHolderSounds.CODEC)
            .networkSynchronized(ItemHolderSounds.STREAM_CODEC)
            .cacheEncoding()
    );
    public static final DataComponentType<ShooterMethod<?>> SHOOTER_METHOD = register(
        "shooter_method",
        builder -> builder.persistent(ShooterMethod.CODEC)
            .networkSynchronized(ShooterMethod.STREAM_CODEC)
    );
    public static final DataComponentType<ItemDamageRules> SHOOTER_DAMAGE_RULES = register(
        "shooter_damage_rules",
        builder -> builder.persistent(ItemDamageRules.CODEC)
            .networkSynchronized(ItemDamageRules.STREAM_CODEC)
            .cacheEncoding()
    );
    public static final DataComponentType<Integer> SHOOTER_RANGE = register(
        "shooter_range",
        builder -> builder.persistent(ExtraCodecs.POSITIVE_INT)
            .networkSynchronized(ByteBufCodecs.VAR_INT)
    );
    public static final DataComponentType<Float> SHOOTER_DEFAULT_CHARGE_TIME = register(
        "shooter_default_charge_time",
        builder -> builder.persistent(ExtraCodecs.NON_NEGATIVE_FLOAT)
            .networkSynchronized(ByteBufCodecs.FLOAT)
            .cacheEncoding()
    );
    public static final DataComponentType<CrossbowItem.ChargingSounds> SHOOTER_DEFAULT_CHARGING_SOUNDS = register(
        "shooter_default_charging_sounds",
        builder -> builder.persistent(CrossbowItem.ChargingSounds.CODEC)
            .networkSynchronized(ChargingSounds.STREAM_CODEC)
            .cacheEncoding()
    );
    public static final DataComponentType<ChargedPowerRules> SHOOTER_CHARGED_POWER_RULES = register(
        "shooter_charged_power_rules",
        builder -> builder.persistent(ChargedPowerRules.CODEC)
            .networkSynchronized(ChargedPowerRules.STREAM_CODEC)
    );
    public static final DataComponentType<Holder<SoundEvent>> SHOOTER_SHOOT_SOUND = register(
        "shooter_shoot_sound",
        builder -> builder.persistent(SoundEvent.CODEC)
            .networkSynchronized(SoundEvent.STREAM_CODEC)
    );
    public static final DataComponentType<Glider> GLIDER = register(
        "glider",
        builder -> builder.persistent(Glider.CODEC)
            .networkSynchronized(Glider.STREAM_CODEC)
            .cacheEncoding()
    );
    public static final DataComponentType<GliderFuel> GLIDER_FUEL = register(
        "glider_fuel",
        builder -> builder.persistent(GliderFuel.CODEC)
            .networkSynchronized(GliderFuel.STREAM_CODEC)
    );
    public static final DataComponentType<SmashingWeapon> SMASHING_WEAPON = register(
        "smashing_weapon",
        builder -> builder.persistent(SmashingWeapon.CODEC)
            .networkSynchronized(SmashingWeapon.STREAM_CODEC)
            .cacheEncoding()
    );
    public static final DataComponentType<ItemStackTemplate> COOKING_FUEL_REMAINDER = register(
        "cooking_fuel_remainder",
        builder -> builder.persistent(ItemStackTemplate.CODEC)
            .networkSynchronized(ItemStackTemplate.STREAM_CODEC)
    );
    public static final DataComponentType<Holder<DispenseBehavior>> DISPENSE_BEHAVIOR = register(
        "dispense_behavior",
        builder -> builder.persistent(DispenseBehavior.CODEC)
            .networkSynchronized(DispenseBehavior.STREAM_CODEC)
    );
    public static final DataComponentType<EntityPlacerComponent> ENTITY_PLACER = register(
        "entity_placer",
        builder -> builder.persistent(EntityPlacerComponent.CODEC)
            .networkSynchronized(EntityPlacerComponent.STREAM_CODEC)
            .cacheEncoding()
    );
    public static final DataComponentType<BlockPlacerComponent> BLOCK_PLACER = register(
        "block_placer",
        builder -> builder.persistent(BlockPlacerComponent.CODEC)
            .networkSynchronized(BlockPlacerComponent.STREAM_CODEC)
            .cacheEncoding()
    );
    public static final DataComponentType<BlockBrusher> BLOCK_BRUSHER = register(
        "block_brusher",
        builder -> builder.persistent(BlockBrusher.CODEC)
            .networkSynchronized(BlockBrusher.STREAM_CODEC)
            .cacheEncoding()
    );
    public static final DataComponentType<Bucket> BUCKET = register(
        "bucket",
        builder -> builder.persistent(Bucket.CODEC)
            .networkSynchronized(Bucket.STREAM_CODEC)
            .cacheEncoding()
    );
    public static final DataComponentType<ZoomFieldOfViewMultiplier> ZOOM_FIELD_OF_VIEW_MULTIPLIER = register(
        "zoom_field_of_view_multiplier",
        builder -> builder.persistent(ZoomFieldOfViewMultiplier.CODEC)
            .networkSynchronized(ZoomFieldOfViewMultiplier.STREAM_CODEC)
    );
    public static final DataComponentType<ZoomSounds> ZOOM_SOUNDS = register(
        "zoom_sounds",
        builder -> builder.persistent(ZoomSounds.CODEC)
            .networkSynchronized(ZoomSounds.STREAM_CODEC)
    );
    public static final DataComponentType<ProjectileComponent> PROJECTILE = register(
        "projectile",
        builder -> builder.persistent(ProjectileComponent.CODEC)
            .networkSynchronized(ProjectileComponent.STREAM_CODEC)
            .cacheEncoding()
    );
    public static final DataComponentType<Throwable> THROWABLE = register(
        "throwable",
        builder -> builder.persistent(Throwable.CODEC)
            .networkSynchronized(Throwable.STREAM_CODEC)
            .cacheEncoding()
    );
    public static final DataComponentType<Holder<Item>> ENCHANT_RESULT_ITEM = register(
        "enchant_result_item",
        builder -> builder.persistent(Item.CODEC)
            .networkSynchronized(Item.STREAM_CODEC)
    );
    public static final DataComponentType<Holder<Item>> GRIND_RESULT_ITEM = register(
        "grind_result_item",
        builder -> builder.persistent(Item.CODEC)
            .networkSynchronized(Item.STREAM_CODEC)
    );
    public static final DataComponentType<EntityController> ENTITY_CONTROLLER = register(
        "entity_controller",
        builder -> builder.persistent(EntityController.CODEC)
            .networkSynchronized(EntityController.STREAM_CODEC)
            .cacheEncoding()
    );
    public static final DataComponentType<Holder<Item>> SIGN_RESULT_ITEM = register(
        "sign_result_item",
        builder -> builder.persistent(Item.CODEC)
            .networkSynchronized(Item.STREAM_CODEC)
    );
    public static final DataComponentType<SuspiciousStewEffectProvider> PROVIDES_SUSPICIOUS_STEW_EFFECTS = register(
        "provides_suspicious_stew_effects",
        builder -> builder.persistent(SuspiciousStewEffectProvider.CODEC)
            .networkSynchronized(SuspiciousStewEffectProvider.STREAM_CODEC)
            .cacheEncoding()
    );
    public static final DataComponentType<SignModifier> SIGN_MODIFIER = register(
        "sign_modifier",
        builder -> builder.persistent(SignModifier.CODEC)
            .networkSynchronized(SignModifier.STREAM_CODEC)
            .cacheEncoding()
    );
    public static final DataComponentType<Castable> CASTABLE = register(
        "castable",
        builder -> builder.persistent(Castable.CODEC)
            .networkSynchronized(Castable.STREAM_CODEC)
            .cacheEncoding()
    );
    public static final DataComponentType<DyeColor> BANNER_BASE_COLOR = register(
        "banner_base_color",
        builder -> builder.persistent(DyeColor.CODEC)
            .networkSynchronized(DyeColor.STREAM_CODEC)
    );
    public static final DataComponentType<Unit> PRESERVE_DAMAGED_ITEM = register(
        "preserve_damaged_item",
        builder -> builder.persistent(Unit.CODEC)
            .networkSynchronized(Unit.STREAM_CODEC)
    );
    public static final DataComponentType<ItemInteractions.Moment> BLOCK_ITEM_INTERACTION_MOMENT = register(
        "block_item_interaction_moment",
        builder -> builder.persistent(ItemInteractions.Moment.CODEC)
            .networkSynchronized(ItemInteractions.Moment.STREAM_CODEC)
    );

    private ItematicDataComponents() {}

    public static void init() {}

    private static <T> DataComponentType<T> register(String id, UnaryOperator<DataComponentType.Builder<T>> builder) {
        return Registry.register(
            BuiltInRegistries.DATA_COMPONENT_TYPE,
            id,
            builder.apply(DataComponentType.builder()).build()
        );
    }
}
