package net.errorcraft.itematic.data.server;

import net.errorcraft.itematic.core.dispenser.ItematicDispenseBehaviors;
import net.errorcraft.itematic.core.registries.ItematicRegistries;
import net.errorcraft.itematic.world.item.component.ItematicBlockTransformers;
import net.errorcraft.itematic.world.level.storage.loot.providers.number.floats.ItematicContextFloatProviders;
import net.errorcraft.itematic.world.level.storage.loot.providers.number.ints.ItematicContextIntProviders;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricDynamicRegistryProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.BlockTransformer;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.storage.loot.providers.number.floats.ContextFloatProvider;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProvider;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class ItematicDynamicRegistryProvider extends FabricDynamicRegistryProvider {
    public ItematicDynamicRegistryProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(output, registriesFuture);
    }

    @Override
    protected void configure(HolderLookup.Provider registries, Entries entries) {
        addAll(entries, registries.lookupOrThrow(Registries.ITEM));
        addAll(entries, registries.lookupOrThrow(ItematicRegistries.ITEM_GROUP_ENTRY_PROVIDER));
        addAll(entries, registries.lookupOrThrow(ItematicRegistries.ACTION));
        HolderLookup.RegistryLookup<List<DispenseBehavior>> dispenseBehaviors = registries.lookupOrThrow(Registries.DISPENSE_BEHAVIOR);
        entries.add(dispenseBehaviors.getOrThrow(ItematicDispenseBehaviors.BRUSH_ARMADILLO));
        entries.add(dispenseBehaviors.getOrThrow(ItematicDispenseBehaviors.CHARGE_RESPAWN_ANCHOR));
        entries.add(dispenseBehaviors.getOrThrow(ItematicDispenseBehaviors.EQUIP_CHEST));
        entries.add(dispenseBehaviors.getOrThrow(ItematicDispenseBehaviors.EQUIP_ENTITY));
        entries.add(dispenseBehaviors.getOrThrow(ItematicDispenseBehaviors.EQUIP_ENTITY_HEAD));
        entries.add(dispenseBehaviors.getOrThrow(ItematicDispenseBehaviors.FILL_GLASS_BOTTLE));
        entries.add(dispenseBehaviors.getOrThrow(ItematicDispenseBehaviors.PLACE_BLOCK_FROM_ITEM));
        entries.add(dispenseBehaviors.getOrThrow(ItematicDispenseBehaviors.PLACE_CARVED_PUMPKIN));
        entries.add(dispenseBehaviors.getOrThrow(ItematicDispenseBehaviors.SHEAR));
        entries.add(dispenseBehaviors.getOrThrow(ItematicDispenseBehaviors.SHOOT_BOTTLE));
        entries.add(dispenseBehaviors.getOrThrow(ItematicDispenseBehaviors.SHOOT_CHARGE));
        entries.add(dispenseBehaviors.getOrThrow(ItematicDispenseBehaviors.SHOOT_FIREWORK_ROCKET));
        entries.add(dispenseBehaviors.getOrThrow(ItematicDispenseBehaviors.SHOOT_PROJECTILE));
        entries.add(dispenseBehaviors.getOrThrow(ItematicDispenseBehaviors.SPAWN_ENTITY_FROM_ITEM));
        entries.add(dispenseBehaviors.getOrThrow(ItematicDispenseBehaviors.SPAWN_TNT));
        entries.add(dispenseBehaviors.getOrThrow(ItematicDispenseBehaviors.USE_BUCKET));
        entries.add(dispenseBehaviors.getOrThrow(ItematicDispenseBehaviors.USE_ITEM_ON_BLOCK));
        entries.add(dispenseBehaviors.getOrThrow(ItematicDispenseBehaviors.USE_ITEM_ON_BLOCK_OR_DISPENSE_ITEM));
        entries.add(dispenseBehaviors.getOrThrow(ItematicDispenseBehaviors.WAX_BLOCK));
        addAll(entries, registries.lookupOrThrow(ItematicRegistries.ENTITY_SPAWN_RULE_SET));
        addAll(entries, registries.lookupOrThrow(ItematicRegistries.ITEM_GROUP));
        HolderLookup.RegistryLookup<ContextIntProvider> contextIntProviders = registries.lookupOrThrow(Registries.CONTEXT_INT_PROVIDER);
        entries.add(contextIntProviders.getOrThrow(ItematicContextIntProviders.CONSUMABLE_OMINOUS_BOTTLE_AMPLIFIER));
        entries.add(contextIntProviders.getOrThrow(ItematicContextIntProviders.FISHING_EXPERIENCE));
        HolderLookup.RegistryLookup<ContextFloatProvider> contextFloatProviders = registries.lookupOrThrow(Registries.CONTEXT_FLOAT_PROVIDER);
        entries.add(contextFloatProviders.getOrThrow(ItematicContextFloatProviders.GLIDER_FIREWORK_ROCKET_CONSTANTLY_ADDED_SPEED));
        entries.add(contextFloatProviders.getOrThrow(ItematicContextFloatProviders.GLIDER_FIREWORK_ROCKET_TARGET_SPEED));
        entries.add(contextFloatProviders.getOrThrow(ItematicContextFloatProviders.GLIDER_FIREWORK_ROCKET_TARGET_SPEED_FACTOR));
        HolderLookup.RegistryLookup<BlockTransformer> blockTransformers = registries.lookupOrThrow(Registries.BLOCK_TRANSFORMER);
        entries.add(blockTransformers.getOrThrow(ItematicBlockTransformers.FILL_END_PORTAL_FRAME));
    }

    @Override
    public String getName() {
        return "Itematic Dynamic Registries";
    }

    private static <T> void addAll(Entries entries, HolderLookup.RegistryLookup<T> registry) {
        registry.listElementIds().forEach(key -> entries.add(registry, key));
    }
}
