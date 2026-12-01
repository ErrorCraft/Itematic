package net.errorcraft.itematic.world.item.group;

import net.errorcraft.itematic.core.registries.ItematicRegistries;
import net.errorcraft.itematic.mixin.world.item.CreativeModeTabsAccessor;
import net.errorcraft.itematic.tags.ItemGroupTags;
import net.errorcraft.itematic.world.item.group.entry.ItemGroupEntryProvider;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackLinkedSet;
import org.jspecify.annotations.Nullable;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

public class CreativeModeTabsCache {
    public static final int DISPLAY_TAB_ON_EVERY_PAGE = -1;
    private static final CreativeModeTab EMPTY = CreativeModeTab.builder(CreativeModeTab.Row.TOP, 0).build();
    private final Map<Holder<ItemGroup>, CreativeModeTab> tabs = new LinkedHashMap<>();
    @Nullable
    private CreativeModeTab firstTab;
    @Nullable
    private CreativeModeTab search;

    public Stream<CreativeModeTab> streamTabs() {
        return this.tabs.values().stream();
    }

    public CreativeModeTab firstTab() {
        if (this.firstTab == null) {
            return EMPTY;
        }

        return this.firstTab;
    }

    public CreativeModeTab search() {
        if (this.search == null) {
            return EMPTY;
        }

        return this.search;
    }

    public void refresh(HolderLookup.Provider lookup, CreativeModeTab.ItemDisplayParameters parameters) {
        this.tabs.clear();
        this.search = null;
        HolderLookup.RegistryLookup<ItemGroup> itemGroups = lookup.lookupOrThrow(ItematicRegistries.ITEM_GROUP);
        itemGroups.get(ItemGroupTags.CREATIVE_MODE_GROUPS)
            .stream()
            .flatMap(HolderSet.ListBacked::stream)
            .forEach(itemGroup -> {
                CreativeModeTab tab = this.createTabWithContents(itemGroup);
                this.tabs.put(itemGroup, tab);
                if (this.firstTab == null) {
                    this.firstTab = tab;
                }
            });
        itemGroups.get(ItemGroups.OP_BLOCKS)
            .ifPresent(itemGroup -> this.tabs.put(itemGroup, this.createSpecialItemsTab(itemGroup)));
        itemGroups.get(ItemGroups.SEARCH)
            .ifPresent(itemGroup -> {
                CreativeModeTab tab = this.createSearchTab(itemGroup);
                this.tabs.put(itemGroup, tab);
                this.search = tab;
            });
        itemGroups.get(ItemGroups.HOTBAR)
            .ifPresent(itemGroup -> this.tabs.put(itemGroup, this.createHotbarTab(itemGroup)));
        itemGroups.get(ItemGroups.INVENTORY)
            .ifPresent(itemGroup -> this.tabs.put(itemGroup, this.createInventoryTab(itemGroup)));
        this.tabs.values().forEach(tab -> tab.buildContents(parameters));
        int index = 0;
        for (CreativeModeTab tab : this.tabs.values()) {
            if (tab.itematic$place(index)) {
                index++;
            }
        }
    }

    public boolean contains(Holder<ItemGroup> itemGroup, ItemStack stack) {
        CreativeModeTab tab = this.tabs.get(itemGroup);
        if (tab == null) {
            return false;
        }

        return tab.contains(stack);
    }

    @SuppressWarnings("DataFlowIssue")
    private CreativeModeTab createTabWithContents(Holder<ItemGroup> itemGroup) {
        return CreativeModeTab.builder(null, 0)
            .title(itemGroup.value().name())
            .icon(() -> itemGroup.value().icon().create())
            .displayItems(contentDisplayItemsGenerator(itemGroup))
            .build()
            .itematic$setItemGroup(itemGroup);
    }

    private CreativeModeTab createHotbarTab(Holder<ItemGroup> itemGroup) {
        return builderOnEveryPage(itemGroup, CreativeModeTab.Row.TOP, 5)
            .type(CreativeModeTab.Type.HOTBAR)
            .build()
            .itematic$setItemGroup(itemGroup);
    }

    private CreativeModeTab createSearchTab(Holder<ItemGroup> itemGroup) {
        return builderOnEveryPage(itemGroup, CreativeModeTab.Row.TOP, 6)
            .displayItems(this::searchDisplayItemsGenerator)
            .type(CreativeModeTab.Type.SEARCH)
            .backgroundTexture(CreativeModeTabsAccessor.searchBackground())
            .build()
            .itematic$setItemGroup(itemGroup);
    }

    private CreativeModeTab createSpecialItemsTab(Holder<ItemGroup> itemGroup) {
        return builderOnEveryPage(itemGroup, CreativeModeTab.Row.BOTTOM, 5)
            .displayItems(contentDisplayItemsGenerator(itemGroup))
            .build()
            .itematic$setItemGroup(itemGroup);
    }

    private CreativeModeTab createInventoryTab(Holder<ItemGroup> itemGroup) {
        return builderOnEveryPage(itemGroup, CreativeModeTab.Row.BOTTOM, 6)
            .type(CreativeModeTab.Type.INVENTORY)
            .backgroundTexture(CreativeModeTabsAccessor.inventoryBackground())
            .hideTitle()
            .noScrollBar()
            .build()
            .itematic$setItemGroup(itemGroup);
    }

    private CreativeModeTab.Builder builderOnEveryPage(Holder<ItemGroup> itemGroup, CreativeModeTab.Row row, int column) {
        return CreativeModeTab.builder(row, column)
            .title(itemGroup.value().name())
            .icon(() -> itemGroup.value().icon().create())
            .alignedRight();
    }

    private CreativeModeTab.DisplayItemsGenerator contentDisplayItemsGenerator(Holder<ItemGroup> itemGroup) {
        return (parameters, output) -> {
            for (Holder<ItemGroupEntryProvider> entry : itemGroup.value().entries()) {
                entry.value().collectEntries(parameters, output);
            }
        };
    }

    private void searchDisplayItemsGenerator(CreativeModeTab.ItemDisplayParameters parameters, CreativeModeTab.Output output) {
        Set<ItemStack> stacks = ItemStackLinkedSet.createTypeAndComponentsSet();
        for (CreativeModeTab tab : this.tabs.values()) {
            if (tab.getType() != CreativeModeTab.Type.CATEGORY) {
                continue;
            }

            stacks.addAll(tab.getSearchTabDisplayItems());
        }

        output.acceptAll(stacks);
    }
}
