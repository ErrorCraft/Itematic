package net.errorcraft.itematic.core.registries;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.errorcraft.itematic.advancements.predicates.entity.ItematicEntitySubPredicates;
import net.errorcraft.itematic.core.component.ItematicDataComponents;
import net.errorcraft.itematic.core.component.provider.number.floats.FloatProvider;
import net.errorcraft.itematic.core.component.provider.number.floats.FloatProviders;
import net.errorcraft.itematic.core.component.provider.number.ints.IntProvider;
import net.errorcraft.itematic.core.component.provider.number.ints.IntProviders;
import net.errorcraft.itematic.core.dispenser.ItematicDispenseBehaviorTypes;
import net.errorcraft.itematic.mixin.core.registries.BuiltInRegistriesAccessor;
import net.errorcraft.itematic.util.context.ItematicContextKeySets;
import net.errorcraft.itematic.world.action.Action;
import net.errorcraft.itematic.world.action.ActionTypes;
import net.errorcraft.itematic.world.action.sequence.handler.SequenceHandler;
import net.errorcraft.itematic.world.action.sequence.handler.SequenceHandlerTypes;
import net.errorcraft.itematic.world.entity.spawn.rule.EntitySpawnRule;
import net.errorcraft.itematic.world.entity.spawn.rule.EntitySpawnRuleTypes;
import net.errorcraft.itematic.world.item.ItemEvent;
import net.errorcraft.itematic.world.item.ItemEvents;
import net.errorcraft.itematic.world.item.behavior.ItemBehavior;
import net.errorcraft.itematic.world.item.behavior.ItemBehaviorTypes;
import net.errorcraft.itematic.world.item.group.entry.ItemGroupEntry;
import net.errorcraft.itematic.world.item.group.entry.ItemGroupEntryTypes;
import net.errorcraft.itematic.world.item.holder.rule.ItemHolderRule;
import net.errorcraft.itematic.world.item.holder.rule.ItemHolderRuleTypes;
import net.errorcraft.itematic.world.item.placement.block.picker.BlockPicker;
import net.errorcraft.itematic.world.item.placement.block.picker.BlockPickerTypes;
import net.errorcraft.itematic.world.item.use.duration.provider.UseDurationProvider;
import net.errorcraft.itematic.world.item.use.duration.provider.UseDurationProviderTypes;
import net.errorcraft.itematic.world.item.weapon.melee.behavior.MeleeWeaponComponents;
import net.errorcraft.itematic.world.item.weapon.shooter.method.ShooterMethod;
import net.errorcraft.itematic.world.item.weapon.shooter.method.ShooterMethods;
import net.errorcraft.itematic.world.level.levelgen.blockpredicates.ItematicBlockPredicateTypes;
import net.errorcraft.itematic.world.level.levelgen.feature.stateproviders.ItematicBlockStateProviderTypes;
import net.errorcraft.itematic.world.level.modification.WorldModification;
import net.errorcraft.itematic.world.level.modification.WorldModificationTypes;
import net.errorcraft.itematic.world.level.storage.loot.functions.ItematicItemModifiers;
import net.errorcraft.itematic.world.level.storage.loot.predicates.ItematicPredicates;
import net.errorcraft.itematic.world.level.storage.loot.providers.number.floats.ItematicContextFloatProviderTypes;
import net.errorcraft.itematic.world.level.storage.loot.providers.number.ints.ItematicContextIntProviderTypes;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.BuiltinRegistryBuilder;

public class ItematicBuiltInRegistries {
    private static final BuiltinRegistryBuilder BUILDER = BuiltInRegistriesAccessor.builder();
    public static final Registry<Codec<? extends ItemBehavior>> ITEM_BEHAVIOR_TYPE = BUILDER.registerSimple(
        ItematicRegistries.ITEM_BEHAVIOR_TYPE,
        ItemBehaviorTypes::bootstrap
    );
    public static final Registry<ItemEvent> ITEM_EVENT = BUILDER.registerSimple(
        ItematicRegistries.ITEM_EVENT,
        ItemEvents::bootstrap
    );
    public static final Registry<MapCodec<? extends Action<?>>> ACTION_TYPE = BUILDER.registerSimple(
        ItematicRegistries.ACTION_TYPE,
        ActionTypes::bootstrap
    );
    public static final Registry<MapCodec<? extends SequenceHandler<?>>> SEQUENCE_HANDLER_TYPE = BUILDER.registerSimple(
        ItematicRegistries.SEQUENCE_HANDLER_TYPE,
        SequenceHandlerTypes::bootstrap
    );
    public static final Registry<BlockPicker.Type<?>> BLOCK_PICKER_TYPE = BUILDER.registerSimple(
        ItematicRegistries.BLOCK_PICKER_TYPE,
        BlockPickerTypes::bootstrap
    );
    public static final Registry<UseDurationProvider.Type<?>> USE_DURATION_PROVIDER_TYPE = BUILDER.registerSimple(
        ItematicRegistries.USE_DURATION_PROVIDER_TYPE,
        UseDurationProviderTypes::bootstrap
    );
    public static final Registry<ItemHolderRule.Type<?>> ITEM_HOLDER_RULE_TYPE = BUILDER.registerSimple(
        ItematicRegistries.ITEM_HOLDER_RULE_TYPE,
        ItemHolderRuleTypes::bootstrap
    );
    public static final Registry<ShooterMethod<?>> SHOOTER_METHOD = BUILDER.registerSimple(
        ItematicRegistries.SHOOTER_METHOD,
        ShooterMethods::bootstrap
    );
    public static final Registry<WorldModification.Type<?>> WORLD_MODIFICATION_TYPE = BUILDER.registerSimple(
        ItematicRegistries.WORLD_MODIFICATION_TYPE,
        WorldModificationTypes::bootstrap
    );
    public static final Registry<MapCodec<? extends EntitySpawnRule<?>>> ENTITY_SPAWN_RULE_TYPE = BUILDER.registerSimple(
        ItematicRegistries.ENTITY_SPAWN_RULE_TYPE,
        EntitySpawnRuleTypes::bootstrap
    );
    public static final Registry<DataComponentType<?>> MELEE_WEAPON_COMPONENT_TYPE = BUILDER.registerSimple(
        ItematicRegistries.MELEE_WEAPON_COMPONENT_TYPE,
        MeleeWeaponComponents::bootstrap
    );
    public static final Registry<MapCodec<? extends ItemGroupEntry<?>>> ITEM_GROUP_ENTRY_TYPE = BUILDER.registerSimple(
        ItematicRegistries.ITEM_GROUP_ENTRY_TYPE,
        ItemGroupEntryTypes::bootstrap
    );
    public static final Registry<IntProvider.Type<?, ?>> DATA_COMPONENT_CONTEXT_INT_PROVIDER_TYPE = BUILDER.registerSimple(
        ItematicRegistries.DATA_COMPONENT_CONTEXT_INT_PROVIDER_TYPE,
        IntProviders::bootstrap
    );
    public static final Registry<FloatProvider.Type<?, ?>> DATA_COMPONENT_CONTEXT_FLOAT_PROVIDER_TYPE = BUILDER.registerSimple(
        ItematicRegistries.DATA_COMPONENT_CONTEXT_FLOAT_PROVIDER_TYPE,
        FloatProviders::bootstrap
    );

    private ItematicBuiltInRegistries() {}

    public static void bootstrap() {
        ItematicContextKeySets.bootstrap(BuiltInRegistries.CONTEXT_KEY_SET);
        ItematicPredicates.bootstrap(BuiltInRegistries.LOOT_CONDITION_TYPE);
        ItematicItemModifiers.bootstrap(BuiltInRegistries.LOOT_FUNCTION_TYPE);
        ItematicContextIntProviderTypes.bootstrap(BuiltInRegistries.CONTEXT_INT_PROVIDER_TYPE);
        ItematicContextFloatProviderTypes.bootstrap(BuiltInRegistries.CONTEXT_FLOAT_PROVIDER_TYPE);
        ItematicDataComponents.bootstrap(BuiltInRegistries.DATA_COMPONENT_TYPE);
        ItematicEntitySubPredicates.bootstrap(BuiltInRegistries.ENTITY_SUB_PREDICATE_TYPE);
        ItematicBlockPredicateTypes.bootstrap(BuiltInRegistries.BLOCK_PREDICATE_TYPE);
        ItematicBlockStateProviderTypes.bootstrap(BuiltInRegistries.BLOCK_STATE_PROVIDER_TYPE);
        ItematicDispenseBehaviorTypes.bootstrap(BuiltInRegistries.DISPENSE_BEHAVIOR_TYPE);
    }
}
