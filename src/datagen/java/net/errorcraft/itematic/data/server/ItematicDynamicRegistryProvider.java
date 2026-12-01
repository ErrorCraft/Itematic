package net.errorcraft.itematic.data.server;

import net.errorcraft.itematic.core.registries.ItematicRegistries;
import net.errorcraft.itematic.world.item.component.ItematicBlockTransformers;
import net.errorcraft.itematic.world.level.storage.loot.providers.number.floats.ItematicContextFloatProviders;
import net.errorcraft.itematic.world.level.storage.loot.providers.number.ints.ItematicContextIntProviders;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricDynamicRegistryProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.BlockTransformer;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.storage.loot.providers.number.floats.ContextFloatProvider;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProvider;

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
        addAll(entries, registries.lookupOrThrow(ItematicRegistries.DISPENSE_BEHAVIOR));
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
        entries.add(blockTransformers.getOrThrow(ItematicBlockTransformers.CHARGE_RESPAWN_ANCHOR));
    }

    @Override
    public String getName() {
        return "Itematic Dynamic Registries";
    }

    private static <T> void addAll(Entries entries, HolderLookup.RegistryLookup<T> registry) {
        registry.listElementIds().forEach(key -> entries.add(registry, key));
    }
}
