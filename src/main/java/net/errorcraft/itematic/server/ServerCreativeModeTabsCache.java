package net.errorcraft.itematic.server;

import net.errorcraft.itematic.world.item.group.CreativeModeTabsCache;
import net.errorcraft.itematic.world.item.group.ItemGroup;
import net.errorcraft.itematic.world.item.group.ItemGroups;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

public class ServerCreativeModeTabsCache {
    // TODO: Rename to ServerCreativeModeTabs to match the client one
    // TODO: only use one cache and define operator-ness on item group-level? -> yes
    // TODO: Remove operator boolean from item group entry provider entries!!! And put this boolean on the item groups instead!!!
    private final CreativeModeTabsCache cache = new CreativeModeTabsCache();

    public void refresh(FeatureFlagSet enabledFeatures, HolderLookup.Provider registries) {
        CreativeModeTab.ItemDisplayParameters parameters = new CreativeModeTab.ItemDisplayParameters(
            enabledFeatures,
            // TODO: set to false
            true,
            registries
        );
        this.cache.refresh(registries, parameters);
    }

    public boolean isValidStackForItemGroup(Holder<ItemGroup> itemGroup, ItemStack stack) {
        if (itemGroup.is(ItemGroups.HOTBAR)) {
            return true;
        }

        return this.cache.contains(itemGroup, stack);
    }
}
