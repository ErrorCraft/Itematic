package net.errorcraft.itematic.mixin.client.gui.screens.inventory;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import net.errorcraft.itematic.access.client.gui.screens.inventory.CreativeModeInventoryScreenAccess;
import net.errorcraft.itematic.world.item.group.ClientCreativeModeTabs;
import net.errorcraft.itematic.world.item.group.CreativeModeTabsCache;
import net.fabricmc.fabric.api.client.creativetab.v1.FabricCreativeModeInventoryScreen;
import net.fabricmc.fabric.impl.creativetab.FabricCreativeModeTabImpl;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeInventoryListener;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.core.DefaultedRegistry;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.references.ItemIds;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import org.jspecify.annotations.Nullable;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Dynamic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;
import java.util.stream.Stream;

@Mixin(value = CreativeModeInventoryScreen.class, priority = 1100)
public abstract class CreativeModeInventoryScreenExtender extends AbstractContainerScreen<CreativeModeInventoryScreen.ItemPickerMenu> implements FabricCreativeModeInventoryScreen {
    @Shadow
    @Nullable
    private static CreativeModeTab selectedTab;

    @Shadow
    @Nullable
    private CreativeInventoryListener listener;

    @Shadow
    @Dynamic("Provided by Fabric API")
    private static int currentPage;

    @Unique
    private int startIndex;

    public CreativeModeInventoryScreenExtender(CreativeModeInventoryScreen.ItemPickerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @ModifyReturnValue(
        method = "tryRebuildTabContents",
        at = @At("TAIL")
    )
    private boolean setSelectedTabToFirst(boolean original) {
        currentPage = 0;
        selectedTab = ClientCreativeModeTabs.CACHE.firstTab();
        System.out.println("refresh tabs");
        if (this.listener != null) {
            System.out.println("- not null");
            this.listener.itematic$setSelectedTab(null);
        }

        return original;
    }

    @Definition(id = "getHotbarManager", method = "Lnet/minecraft/client/Minecraft;getHotbarManager()Lnet/minecraft/client/HotbarManager;")
    @Expression("? = ?.getHotbarManager()")
    @Inject(
        method = "selectTab",
        at = @At(
            value = "MIXINEXTRAS:EXPRESSION",
            shift = At.Shift.AFTER
        )
    )
    @SuppressWarnings("ConstantConditions")
    private void storePaperItem(CreativeModeTab tab, CallbackInfo info, @Share("paper") LocalRef<Holder<Item>> paper) {
        paper.set(this.minecraft.level.itematic$getItem(ItemIds.PAPER));
    }

    @Redirect(
        method = "selectTab",
        at = @At(
            value = "NEW",
            target = "(Lnet/minecraft/world/level/ItemLike;)Lnet/minecraft/world/item/ItemStack;"
        )
    )
    private ItemStack newItemStackForPaperUseHolder(ItemLike item, @Share("paper") LocalRef<Holder<Item>> paper) {
        return new ItemStack(paper.get());
    }

    @Redirect(
        method = "updateVisibleTags",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/core/DefaultedRegistry;getTags()Ljava/util/stream/Stream;"
        )
    )
    @SuppressWarnings("ConstantConditions")
    private Stream<HolderSet.Named<Item>> streamTagsUseDynamicRegistry(DefaultedRegistry<Item> instance) {
        return this.minecraft.level.registryAccess()
            .lookupOrThrow(Registries.ITEM)
            .getTags();
    }

    @Override
    @SuppressWarnings("UnstableApiUsage")
    public int getPage(CreativeModeTab creativeModeTab) {
        int page = ((FabricCreativeModeTabImpl) creativeModeTab).fabric_getPage();
        if (page == CreativeModeTabsCache.DISPLAY_TAB_ON_EVERY_PAGE) {
            return this.getCurrentPage();
        }

        return page;
    }

    @ModifyExpressionValue(
        method = "handleHotbarLoadOrSave",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/player/inventory/Hotbar;load(Lnet/minecraft/core/HolderLookup$Provider;)Ljava/util/List;"
        )
    )
    private static List<ItemStack> removeUnsuccessfullyLoadedItemsOnLoad(List<ItemStack> original) {
        List<ItemStack> modified = new ArrayList<>(original);
        for (int i = 0; i < modified.size(); i++) {
            if (!modified.get(i).itematic$isSuccessfullyLoaded()) {
                modified.set(i, ItemStack.EMPTY);
            }
        }

        return modified;
    }

    @ModifyExpressionValue(
        method = "<init>",
        at = @At(
            value = "FIELD",
            target = "Lnet/minecraft/client/gui/screens/inventory/CreativeModeInventoryScreen;menu:Lnet/minecraft/world/inventory/AbstractContainerMenu;",
            opcode = Opcodes.GETFIELD
        )
    )
    private AbstractContainerMenu setStartIndexConsumer(AbstractContainerMenu original) {
        // TODO: remove, is useless
        ((CreativeModeInventoryScreen.ItemPickerMenu) original).itematic$setStartIndexConsumer(this::setStartIndex);
        return original;
    }

    @Inject(
        method = "slotClicked",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/player/Inventory;setItem(ILnet/minecraft/world/item/ItemStack;)V",
            ordinal = 0
        ),
        slice = @Slice(
            from = @At(
                value = "FIELD",
                target = "Lnet/minecraft/world/inventory/ContainerInput;SWAP:Lnet/minecraft/world/inventory/ContainerInput;",
                opcode = Opcodes.GETSTATIC
            )
        )
    )
    private void setSelectedItemStackIndexBeforeSwappingInfiniteItem(Slot slot, int slotId, int buttonNum, ContainerInput containerInput, CallbackInfo info) {
        this.listener.itematic$setSelectedTab(CreativeModeInventoryScreenAccessor.selectedTab());
    }

    @Inject(
        method = "slotClicked",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/screens/inventory/CreativeModeInventoryScreen$ItemPickerMenu;setCarried(Lnet/minecraft/world/item/ItemStack;)V",
            ordinal = 0
        ),
        slice = @Slice(
            from = @At(
                value = "FIELD",
                target = "Lnet/minecraft/world/inventory/ContainerInput;CLONE:Lnet/minecraft/world/inventory/ContainerInput;",
                opcode = Opcodes.GETSTATIC
            )
        )
    )
    private void setSelectedItemStackIndexBeforeCloningInfiniteItem(Slot slot, int slotId, int buttonNum, ContainerInput containerInput, CallbackInfo info) {
        this.listener.itematic$setSelectedTab(CreativeModeInventoryScreenAccessor.selectedTab());
    }

    @Inject(
        method = "slotClicked",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/player/LocalPlayer;drop(Lnet/minecraft/world/item/ItemStack;ZLnet/minecraft/util/Prediction;)Lnet/minecraft/world/entity/item/ItemEntity;",
            ordinal = 0
        ),
        slice = @Slice(
            from = @At(
                value = "FIELD",
                target = "Lnet/minecraft/client/gui/screens/inventory/CreativeModeInventoryScreen;CONTAINER:Lnet/minecraft/world/SimpleContainer;",
                opcode = Opcodes.GETSTATIC
            )
        )
    )
    private void setSelectedItemStackIndexBeforeDroppingInfiniteItem(Slot slot, int slotId, int buttonNum, ContainerInput containerInput, CallbackInfo info) {
        // TODO: redirect the dropped item by using the index instead! CURRENTLY KEEPS THE INDEX!
        this.listener.itematic$setSelectedTab(CreativeModeInventoryScreenAccessor.selectedTab());
    }

    @Inject(
        method = "slotClicked",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/item/ItemStack;shrink(I)V",
            shift = At.Shift.AFTER,
            ordinal = 0
        )
    )
    private void resetSelectedItemStackIndexAfterShrinkingStackWhenClickedOnSameStack(Slot slot, int slotId, int buttonNum, ContainerInput containerInput, CallbackInfo info, @Local(name = "carried") ItemStack carried) {
        if (carried.isEmpty()) {
            this.listener.itematic$setSelectedTab(null);
        }
    }

    @Definition(id = "ItemPickerMenu", type = CreativeModeInventoryScreen.ItemPickerMenu.class)
    @Definition(id = "menu", field = "Lnet/minecraft/client/gui/screens/inventory/CreativeModeInventoryScreen;menu:Lnet/minecraft/world/inventory/AbstractContainerMenu;")
    @Definition(id = "setCarried", method = "Lnet/minecraft/client/gui/screens/inventory/CreativeModeInventoryScreen$ItemPickerMenu;setCarried(Lnet/minecraft/world/item/ItemStack;)V")
    @Definition(id = "clicked", local = @Local(type = ItemStack.class, name = "clicked"))
    @Definition(id = "copyWithCount", method = "Lnet/minecraft/world/item/ItemStack;copyWithCount(I)Lnet/minecraft/world/item/ItemStack;")
    @Definition(id = "count", local = @Local(type = int.class, name = "count"))
    @Expression("((ItemPickerMenu) this.menu).setCarried(clicked.copyWithCount(count))")
    @Inject(
        method = "slotClicked",
        at = @At(
            value = "MIXINEXTRAS:EXPRESSION",
            ordinal = 0,
            shift = At.Shift.AFTER
        )
    )
    private void setSelectedItemStackIndexBeforeCopyingInfiniteItem(Slot slot, int slotId, int buttonNum, ContainerInput containerInput, CallbackInfo info) {
        this.listener.itematic$setSelectedTab(CreativeModeInventoryScreenAccessor.selectedTab());
    }

    @Definition(id = "ItemPickerMenu", type = CreativeModeInventoryScreen.ItemPickerMenu.class)
    @Definition(id = "menu", field = "Lnet/minecraft/client/gui/screens/inventory/CreativeModeInventoryScreen;menu:Lnet/minecraft/world/inventory/AbstractContainerMenu;")
    @Definition(id = "setCarried", method = "Lnet/minecraft/client/gui/screens/inventory/CreativeModeInventoryScreen$ItemPickerMenu;setCarried(Lnet/minecraft/world/item/ItemStack;)V")
    @Definition(id = "EMPTY", field = "Lnet/minecraft/world/item/ItemStack;EMPTY:Lnet/minecraft/world/item/ItemStack;")
    @Expression("((ItemPickerMenu) this.menu).setCarried(EMPTY)")
    @Inject(
        method = "slotClicked",
        at = @At(
            value = "MIXINEXTRAS:EXPRESSION",
            ordinal = 0,
            shift = At.Shift.AFTER
        ),
        slice = @Slice(
            from = @At(
                value = "FIELD",
                target = "Lnet/minecraft/client/gui/screens/inventory/CreativeModeInventoryScreen;CONTAINER:Lnet/minecraft/world/SimpleContainer;",
                opcode = Opcodes.GETSTATIC
            )
        )
    )
    private void resetSelectedItemStackIndexForEmptyStack(Slot slot, int slotId, int buttonNum, ContainerInput containerInput, CallbackInfo info) {
        this.listener.itematic$setSelectedTab(null);
    }

    @Definition(id = "ItemPickerMenu", type = CreativeModeInventoryScreen.ItemPickerMenu.class)
    @Definition(id = "menu", field = "Lnet/minecraft/client/gui/screens/inventory/CreativeModeInventoryScreen;menu:Lnet/minecraft/world/inventory/AbstractContainerMenu;")
    @Definition(id = "getCarried", method = "Lnet/minecraft/client/gui/screens/inventory/CreativeModeInventoryScreen$ItemPickerMenu;getCarried()Lnet/minecraft/world/item/ItemStack;")
    @Definition(id = "shrink", method = "Lnet/minecraft/world/item/ItemStack;shrink(I)V")
    @Expression("((ItemPickerMenu) this.menu).getCarried().shrink(1)")
    @Inject(
        method = "slotClicked",
        at = @At(
            value = "MIXINEXTRAS:EXPRESSION",
            ordinal = 0,
            shift = At.Shift.AFTER
        )
    )
    private void resetSelectedItemStackIndexAfterShrinkingStackWhenClickedOnEmptyStack(Slot slot, int slotId, int buttonNum, ContainerInput containerInput, CallbackInfo info) {
        if (this.menu.getCarried().isEmpty()) {
            this.listener.itematic$setSelectedTab(null);
        }
    }

    @Unique
    private void setStartIndex(int startIndex) {
        this.startIndex = startIndex;
    }

    @Mixin(CreativeModeInventoryScreen.ItemPickerMenu.class)
    public static class ItemPickerMenu implements CreativeModeInventoryScreenAccess.ItemPickerMenuAccess {
        @Unique
        @Nullable
        private IntConsumer startIndexConsumer;

        @ModifyExpressionValue(
            method = "scrollTo",
            at = @At(
                value = "INVOKE",
                target = "Lnet/minecraft/client/gui/screens/inventory/CreativeModeInventoryScreen$ItemPickerMenu;getRowIndexForScroll(F)I"
            )
        )
        private int store(int original) {
            if (this.startIndexConsumer != null) {
                this.startIndexConsumer.accept(original * 9);
            }

            return original;
        }

        @Override
        public void itematic$setStartIndexConsumer(IntConsumer startIndexConsumer) {
            this.startIndexConsumer = startIndexConsumer;
        }
    }
}
