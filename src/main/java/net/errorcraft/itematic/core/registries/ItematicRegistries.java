package net.errorcraft.itematic.core.registries;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.errorcraft.itematic.core.component.provider.number.floats.FloatProvider;
import net.errorcraft.itematic.core.component.provider.number.ints.IntProvider;
import net.errorcraft.itematic.core.dispenser.behavior.DispenseBehavior;
import net.errorcraft.itematic.world.action.Action;
import net.errorcraft.itematic.world.action.ActionEntry;
import net.errorcraft.itematic.world.action.sequence.handler.SequenceHandler;
import net.errorcraft.itematic.world.entity.spawn.rule.EntitySpawnRule;
import net.errorcraft.itematic.world.entity.spawn.rule.EntitySpawnRuleSet;
import net.errorcraft.itematic.world.item.ItemEvent;
import net.errorcraft.itematic.world.item.behavior.ItemBehavior;
import net.errorcraft.itematic.world.item.group.ItemGroup;
import net.errorcraft.itematic.world.item.group.entry.ItemGroupEntry;
import net.errorcraft.itematic.world.item.group.entry.ItemGroupEntryProvider;
import net.errorcraft.itematic.world.item.holder.rule.ItemHolderRule;
import net.errorcraft.itematic.world.item.placement.block.picker.BlockPicker;
import net.errorcraft.itematic.world.item.use.duration.provider.UseDurationProvider;
import net.errorcraft.itematic.world.item.weapon.shooter.method.ShooterMethod;
import net.errorcraft.itematic.world.level.modification.WorldModification;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

public class ItematicRegistries {
    public static final ResourceKey<Registry<Codec<? extends ItemBehavior>>> ITEM_BEHAVIOR_TYPE = createKey("item_behavior_type");
    public static final ResourceKey<Registry<DispenseBehavior>> DISPENSE_BEHAVIOR = createKey("dispense_behavior");
    public static final ResourceKey<Registry<ItemEvent>> ITEM_EVENT = createKey("item_event");
    public static final ResourceKey<Registry<MapCodec<? extends Action<? extends Action<?>>>>> ACTION_TYPE = createKey("action_type");
    public static final ResourceKey<Registry<ItemGroupEntryProvider>> ITEM_GROUP_ENTRY_PROVIDER = createKey("item_group_entry_provider");
    public static final ResourceKey<Registry<ActionEntry>> ACTION = createKey("action");
    public static final ResourceKey<Registry<MapCodec<? extends SequenceHandler<? extends SequenceHandler<?>>>>> SEQUENCE_HANDLER_TYPE = createKey("sequence_handler_type");
    public static final ResourceKey<Registry<BlockPicker.Type<? extends BlockPicker<?>>>> BLOCK_PICKER_TYPE = createKey("block_picker_type");
    public static final ResourceKey<Registry<UseDurationProvider.Type<? extends UseDurationProvider>>> USE_DURATION_PROVIDER_TYPE = createKey("use_duration_provider_type");
    public static final ResourceKey<Registry<ItemHolderRule.Type<? extends ItemHolderRule>>> ITEM_HOLDER_RULE_TYPE = createKey("item_holder_rule_type");
    public static final ResourceKey<Registry<ShooterMethod<? extends ShooterMethod<?>>>> SHOOTER_METHOD = createKey("shooter_method");
    public static final ResourceKey<Registry<WorldModification.Type<? extends WorldModification>>> WORLD_MODIFICATION_TYPE = createKey("world_modification_type");
    public static final ResourceKey<Registry<MapCodec<? extends EntitySpawnRule<? extends EntitySpawnRule<?>>>>> ENTITY_SPAWN_RULE_TYPE = createKey("entity_spawn_rule_type");
    public static final ResourceKey<Registry<DataComponentType<? extends Object>>> MELEE_WEAPON_COMPONENT_TYPE = createKey("melee_weapon_component_type");
    public static final ResourceKey<Registry<MapCodec<? extends ItemGroupEntry<? extends ItemGroupEntry<?>>>>> ITEM_GROUP_ENTRY_TYPE = createKey("item_group_entry_type");
    public static final ResourceKey<Registry<EntitySpawnRuleSet>> ENTITY_SPAWN_RULE_SET = createKey("entity_spawn_rule_set");
    public static final ResourceKey<Registry<ItemGroup>> ITEM_GROUP = createKey("item_group");
    public static final ResourceKey<Registry<IntProvider.Type<? extends IntProvider<?, ?>, ? extends Object>>> DATA_COMPONENT_CONTEXT_INT_PROVIDER_TYPE = createKey("data_component_context_int_provider_type");
    public static final ResourceKey<Registry<FloatProvider.Type<? extends FloatProvider<?, ?>, ? extends Object>>> DATA_COMPONENT_CONTEXT_FLOAT_PROVIDER_TYPE = createKey("data_component_context_float_provider_type");

    private ItematicRegistries() {}

    private static <T> ResourceKey<Registry<T>> createKey(String name) {
        return ResourceKey.createRegistryKey(Identifier.withDefaultNamespace(name));
    }
}
