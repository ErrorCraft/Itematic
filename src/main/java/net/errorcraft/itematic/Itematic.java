package net.errorcraft.itematic;

import net.errorcraft.itematic.advancements.predicates.entity.ItematicEntitySubPredicates;
import net.errorcraft.itematic.core.component.ItematicDataComponents;
import net.errorcraft.itematic.core.component.provider.number.floats.FloatProviders;
import net.errorcraft.itematic.core.component.provider.number.ints.IntProviders;
import net.errorcraft.itematic.core.registries.ItematicBuiltInRegistries;
import net.errorcraft.itematic.network.syncher.ItematicEntityDataSerializers;
import net.errorcraft.itematic.util.context.ItematicContextKeySets;
import net.errorcraft.itematic.util.context.ItematicContextKeys;
import net.errorcraft.itematic.world.action.ActionType;
import net.errorcraft.itematic.world.action.sequence.handler.SequenceHandlerType;
import net.errorcraft.itematic.world.entity.spawn.rule.EntitySpawnRuleTypes;
import net.errorcraft.itematic.world.item.ItemEvent;
import net.errorcraft.itematic.world.item.behavior.ItemBehaviorTypes;
import net.errorcraft.itematic.world.item.group.entry.ItemGroupEntryTypes;
import net.errorcraft.itematic.world.item.holder.rule.ItemHolderRuleType;
import net.errorcraft.itematic.world.item.placement.block.picker.BlockPickerType;
import net.errorcraft.itematic.world.item.use.duration.provider.UseDurationProviderTypes;
import net.errorcraft.itematic.world.item.weapon.melee.behavior.MeleeWeaponComponents;
import net.errorcraft.itematic.world.item.weapon.shooter.method.ShooterMethods;
import net.errorcraft.itematic.world.level.levelgen.blockpredicates.ItematicBlockPredicateTypes;
import net.errorcraft.itematic.world.level.levelgen.feature.stateproviders.ItematicBlockStateProviderTypes;
import net.errorcraft.itematic.world.level.modification.WorldModificationTypes;
import net.errorcraft.itematic.world.level.storage.loot.functions.ItematicItemModifiers;
import net.errorcraft.itematic.world.level.storage.loot.predicates.ItematicPredicates;
import net.errorcraft.itematic.world.level.storage.loot.providers.number.floats.ItematicContextFloatProviderTypes;
import net.errorcraft.itematic.world.level.storage.loot.providers.number.ints.ItematicContextIntProviderTypes;
import net.fabricmc.api.ModInitializer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.InteractionResult;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

public class Itematic implements ModInitializer {
    @Override
    public void onInitialize() {
        ItemBehaviorTypes.bootstrap(ItematicBuiltInRegistries.ITEM_BEHAVIOR_TYPE);
        ItemEvent.init();
        ActionType.init();
        SequenceHandlerType.init();
        ItematicPredicates.bootstrap(BuiltInRegistries.LOOT_CONDITION_TYPE);
        ItematicContextKeys.init();
        ItematicContextKeySets.bootstrap(BuiltInRegistries.CONTEXT_KEY_SET);
        BlockPickerType.init();
        ItematicItemModifiers.bootstrap(BuiltInRegistries.LOOT_FUNCTION_TYPE);
        ItematicDataComponents.init();
        UseDurationProviderTypes.bootstrap(ItematicBuiltInRegistries.USE_DURATION_PROVIDER_TYPE);
        ItemHolderRuleType.init();
        ShooterMethods.bootstrap(ItematicBuiltInRegistries.SHOOTER_METHOD);
        WorldModificationTypes.bootstrap(ItematicBuiltInRegistries.WORLD_MODIFICATION_TYPE);
        EntitySpawnRuleTypes.bootstrap(ItematicBuiltInRegistries.ENTITY_SPAWN_RULE_TYPE);
        MeleeWeaponComponents.init();
        ItematicEntitySubPredicates.bootstrap(BuiltInRegistries.ENTITY_SUB_PREDICATE_TYPE);
        ItematicBlockStateProviderTypes.bootstrap(BuiltInRegistries.BLOCK_STATE_PROVIDER_TYPE);
        ItematicBlockPredicateTypes.bootstrap(BuiltInRegistries.BLOCK_PREDICATE_TYPE);
        IntProviders.bootstrap(ItematicBuiltInRegistries.DATA_COMPONENT_CONTEXT_INT_PROVIDER_TYPE);
        ItematicContextIntProviderTypes.bootstrap(BuiltInRegistries.CONTEXT_INT_PROVIDER_TYPE);
        FloatProviders.bootstrap(ItematicBuiltInRegistries.DATA_COMPONENT_CONTEXT_FLOAT_PROVIDER_TYPE);
        ItematicContextFloatProviderTypes.bootstrap(BuiltInRegistries.CONTEXT_FLOAT_PROVIDER_TYPE);
        ItematicEntityDataSerializers.bootstrap();
        ItemGroupEntryTypes.bootstrap(ItematicBuiltInRegistries.ITEM_GROUP_ENTRY_TYPE);

        // TODO: remove lol
//        Map<InteractionResult, String> results = new LinkedHashMap<>();
//        results.put(InteractionResult.FAIL, "FAIL");
//        results.put(InteractionResult.PASS, "PASS");
//        results.put(InteractionResult.TRY_WITH_EMPTY_HAND, "EMPT");
//        results.put(InteractionResult.SUCCESS, "SUCC");
//
//        System.out.println("====== Result Merges ======");
//        System.out.println("# Equivalents");
//        for (Map.Entry<InteractionResult, String> entry : results.entrySet()) {
//            InteractionResult merged = entry.getKey().itematic$merge(entry.getKey());
//            write(entry.getValue(), entry.getValue(), results.get(merged));
//        }
//        System.out.println();
//        System.out.println("# Non-equivalents");
//        Set<Comparison> comparisons = new HashSet<>();
//        for (Map.Entry<InteractionResult, String> first : results.entrySet()) {
//            for (Map.Entry<InteractionResult, String> second : results.entrySet()) {
//                yeah(comparisons, first, second, results);
//                yeah(comparisons, second, first, results);
//            }
//
//            System.out.println();
//        }
//        System.out.println("======");
    }

//    private static void yeah(Set<Comparison> comparisons, Map.Entry<InteractionResult, String> first, Map.Entry<InteractionResult, String> second, Map<InteractionResult, String> results) {
//        if (first.getKey() == second.getKey()) {
//            return;
//        }
//
//        Comparison comparison = new Comparison(first.getKey(), second.getKey());
//        if (comparisons.contains(comparison)) {
//            return;
//        }
//
//        comparisons.add(comparison);
//
//        InteractionResult merged = first.getKey().itematic$merge(second.getKey());
//        write(first.getValue(), second.getValue(), results.get(merged));
//    }
//
//    record Comparison(InteractionResult left, InteractionResult right) {
//    }
//
//    private static void write(String left, String right, String result) {
//        System.out.println(left + " + " + right + " = " + result);
//    }
}
