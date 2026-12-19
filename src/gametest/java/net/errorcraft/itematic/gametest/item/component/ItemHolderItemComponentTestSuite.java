package net.errorcraft.itematic.gametest.item.component;

import net.errorcraft.itematic.assertion.Assert;
import net.errorcraft.itematic.core.component.ItematicDataComponents;
import net.errorcraft.itematic.util.TestUtil;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.references.ItemIds;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.BundleItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.level.GameType;

import java.util.Objects;

public class ItemHolderItemComponentTestSuite {
    private static final int SLOT = 0;

    @GameTest
    public void leftClickingOnStackWithItemHolderAddsStackToItemHolder(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ServerLevel level = helper.getLevel();
        Inventory inventory = player.getInventory();
        ItemStack bundle = level.itematic$createStack(ItemIds.BUNDLE);
        inventory.add(SLOT, level.itematic$createStack(ItemIds.STICK));
        Slot slot = new Slot(inventory, SLOT, 0, 0, Slot.Section.HOTBAR);
        helper.succeedIf(() -> {
            Assert.isTrue(
                helper,
                bundle.overrideStackedOnOther(slot, ClickAction.PRIMARY, player),
                () -> "Expected left clicking on slot with item holder to be successful"
            );
            Assert.itemStack(helper, inventory.getItem(SLOT))
                .isEmpty();
            BundleItem.toggleSelectedItem(bundle, 0);
            Assert.itemStack(helper, bundle)
                .hasComponent(
                    DataComponents.BUNDLE_CONTENTS,
                    bundleContents -> Assert.itemStack(helper, bundleContents.getSelectedItem())
                        .is(ItemIds.STICK)
                );
        });
    }

    @GameTest
    public void rightClickingOnEmptySlotPlacesLastStackFromItemHolderInSlot(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ServerLevel level = helper.getLevel();
        Inventory inventory = player.getInventory();
        ItemStack bundle = level.itematic$createStack(ItemIds.BUNDLE);
        addToBundleContents(helper, bundle, level.itematic$createStack(ItemIds.STICK));
        Slot slot = new Slot(inventory, SLOT, 0, 0, Slot.Section.HOTBAR);
        helper.succeedIf(() -> {
            Assert.isTrue(
                helper,
                bundle.overrideStackedOnOther(slot, ClickAction.SECONDARY, player),
                () -> "Expected right clicking on slot with item holder to be successful"
            );
            Assert.itemStack(helper, inventory.getItem(SLOT))
                .is(ItemIds.STICK);
            Assert.itemStack(helper, bundle)
                .hasComponent(DataComponents.BUNDLE_CONTENTS, bundleContents -> Assert.isTrue(
                    helper,
                    bundleContents.isEmpty(),
                    () -> "Expected item holder contents to be empty"
                ));
        });
    }

    @GameTest
    public void leftClickingOnItemHolderWithStackAddsStackToItemHolder(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ServerLevel level = helper.getLevel();
        Slot inventorySlot = new Slot(player.getInventory(), SLOT, 0, 0, Slot.Section.HOTBAR);
        inventorySlot.setByPlayer(level.itematic$createStack(ItemIds.BUNDLE));
        SlotAccess carriedSlot = Objects.requireNonNull(player.getSlot(Player.HELD_ITEM_SLOT));
        carriedSlot.set(level.itematic$createStack(ItemIds.STICK));
        helper.succeedIf(() -> {
            Assert.isTrue(
                helper,
                inventorySlot.getItem()
                    .overrideOtherStackedOnMe(carriedSlot.get(), inventorySlot, ClickAction.PRIMARY, player, carriedSlot),
                () -> "Expected left clicking on item holder to be successful"
            );
            Assert.itemStack(helper, carriedSlot.get())
                .isEmpty();
            ItemStack bundle = player.getInventory().getItem(SLOT);
            BundleItem.toggleSelectedItem(bundle, 0);
            Assert.itemStack(helper, bundle)
                .hasComponent(
                    DataComponents.BUNDLE_CONTENTS,
                    bundleContents -> Assert.itemStack(helper, bundleContents.getSelectedItem())
                        .is(ItemIds.STICK)
                );
        });
    }

    @GameTest
    public void rightClickingOnItemHolderWithNoStackRemovesStackFromItemHolder(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ServerLevel level = helper.getLevel();
        ItemStack bundle = level.itematic$createStack(ItemIds.BUNDLE);
        addToBundleContents(helper, bundle, level.itematic$createStack(ItemIds.STICK));
        Slot inventorySlot = new Slot(player.getInventory(), SLOT, 0, 0, Slot.Section.HOTBAR);
        inventorySlot.setByPlayer(bundle);
        SlotAccess carriedSlot = Objects.requireNonNull(player.getSlot(Player.HELD_ITEM_SLOT));
        helper.succeedIf(() -> {
            Assert.isTrue(
                helper,
                inventorySlot.getItem()
                    .overrideOtherStackedOnMe(carriedSlot.get(), inventorySlot, ClickAction.SECONDARY, player, carriedSlot),
                () -> "Expected right clicking on item holder to be successful"
            );
            Assert.itemStack(helper, carriedSlot.get())
                .is(ItemIds.STICK);
            Assert.itemStack(helper, player.getInventory().getItem(SLOT))
                .hasComponent(
                    DataComponents.BUNDLE_CONTENTS,
                    bundleContents -> Assert.isTrue(
                        helper,
                        bundleContents.isEmpty(),
                        () -> "Expected item holder to be empty"
                    )
                );
        });
    }

    @GameTest
    public void rightClickingOnItemHolderWithNoStackInCreativeModeWithSameItemInInventoryDoesNotDeleteStack(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.CREATIVE);
        ServerLevel level = helper.getLevel();
        ResourceKey<Item> itemInInventory = ItemIds.STICK;
        ItemStack bundle = level.itematic$createStack(ItemIds.BUNDLE);
        addToBundleContents(helper, bundle, level.itematic$createStack(itemInInventory));
        Slot inventorySlot = new Slot(player.getInventory(), SLOT, 0, 0, Slot.Section.HOTBAR);
        inventorySlot.setByPlayer(bundle);
        SlotAccess carriedSlot = Objects.requireNonNull(player.getSlot(Player.HELD_ITEM_SLOT));
        player.addItem(level.itematic$createStack(itemInInventory));
        helper.succeedIf(() -> {
            Assert.isTrue(
                helper,
                inventorySlot.getItem()
                    .overrideOtherStackedOnMe(carriedSlot.get(), inventorySlot, ClickAction.SECONDARY, player, carriedSlot),
                () -> "Expected right clicking on item holder to be successful"
            );
            Assert.itemStack(helper, carriedSlot.get())
                .is(ItemIds.STICK);
            Assert.itemStack(helper, player.getInventory().getItem(SLOT))
                .hasComponent(
                    DataComponents.BUNDLE_CONTENTS,
                    bundleContents -> Assert.isTrue(
                        helper,
                        bundleContents.isEmpty(),
                        () -> "Expected item holder to be empty"
                    )
                );
        });
    }

    private static void addToBundleContents(GameTestHelper helper, ItemStack itemHolder, ItemStack stackToAdd) {
        BundleContents.Mutable builder = Objects.requireNonNull(
            TestUtil.getDataComponent(helper, itemHolder, ItematicDataComponents.ITEM_HOLDER_RULES)
                .createBuilder(itemHolder)
        );
        builder.tryInsert(stackToAdd);
        itemHolder.set(DataComponents.BUNDLE_CONTENTS, builder.toImmutable());
    }
}
