package net.errorcraft.itematic.mixin.client.gui.screens.recipebook;

import net.errorcraft.itematic.access.client.gui.screens.recipebook.RecipeBookComponentAccess;
import net.errorcraft.itematic.world.level.ItemAccess;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.SearchRecipeBookCategory;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.references.ItemIds;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.level.ItemLike;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Optional;

@Mixin(RecipeBookComponent.class)
public class RecipeBookComponentExtender {
    @Redirect(
        method = {
            "lambda$updateTabs$0",
            "lambda$updateTabs$1"
        },
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/screens/recipebook/RecipeBookComponent$TabInfo;primaryIcon()Lnet/minecraft/world/item/ItemStack;"
        )
    )
    private static ItemStack primaryIcon(RecipeBookComponent.TabInfo instance) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return ItemStack.EMPTY;
        }

        return instance.itematic$primaryIconItem(level.itematic$itemAccess());
    }

    @Redirect(
        method = "updateTabs",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/screens/recipebook/RecipeBookComponent$TabInfo;secondaryIcon()Ljava/util/Optional;"
        )
    )
    private Optional<ItemStack> secondaryIcon(RecipeBookComponent.TabInfo instance) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return Optional.empty();
        }

        return instance.itematic$secondaryIconItem(level.itematic$itemAccess());
    }

    @Mixin(RecipeBookComponent.TabInfo.class)
    public static class TabInfoExtender implements RecipeBookComponentAccess.TabInfoAccess {
        @Unique
        private ResourceKey<Item> primaryIconItem;
        @Unique
        private Optional<ResourceKey<Item>> secondaryIconItem;

        @Redirect(
            method = {
                "<init>(Lnet/minecraft/client/gui/screens/recipebook/SearchRecipeBookCategory;)V",
                "<init>(Lnet/minecraft/world/item/Item;Lnet/minecraft/world/item/crafting/RecipeBookCategory;)V",
                "<init>(Lnet/minecraft/world/item/Item;Lnet/minecraft/world/item/Item;Lnet/minecraft/world/item/crafting/RecipeBookCategory;)V"
            },
            at = @At(
                value = "NEW",
                target = "(Lnet/minecraft/world/level/ItemLike;)Lnet/minecraft/world/item/ItemStack;"
            )
        )
        private static ItemStack newItemStackUseEmptyItemStack(ItemLike item) {
            return ItemStack.EMPTY;
        }

        @Inject(
            method = "<init>(Lnet/minecraft/client/gui/screens/recipebook/SearchRecipeBookCategory;)V",
            at = @At("TAIL")
        )
        private void setIcons(SearchRecipeBookCategory category, CallbackInfo info) {
            this.primaryIconItem = ItemIds.COMPASS;
            this.secondaryIconItem = Optional.empty();
        }

        @Inject(
            method = "<init>(Lnet/minecraft/world/item/Item;Lnet/minecraft/world/item/crafting/RecipeBookCategory;)V",
            at = @At("TAIL")
        )
        private void setIcons(Item icon, RecipeBookCategory category, CallbackInfo info) {
            this.primaryIconItem = BuiltInRegistries.ITEM.getResourceKey(icon).orElseThrow();
            this.secondaryIconItem = Optional.empty();
        }

        @Inject(
            method = "<init>(Lnet/minecraft/world/item/Item;Lnet/minecraft/world/item/Item;Lnet/minecraft/world/item/crafting/RecipeBookCategory;)V",
            at = @At("TAIL")
        )
        private void setIcons(Item primaryIcon, Item secondaryIcon, RecipeBookCategory category, CallbackInfo info) {
            this.primaryIconItem = BuiltInRegistries.ITEM.getResourceKey(primaryIcon).orElseThrow();
            this.secondaryIconItem = Optional.of(BuiltInRegistries.ITEM.getResourceKey(secondaryIcon).orElseThrow());
        }

        @Override
        public ItemStack itematic$primaryIconItem(ItemAccess items) {
            return items.get(this.primaryIconItem)
                .map(ItemStack::new)
                .orElse(ItemStack.EMPTY);
        }

        @Override
        public Optional<ItemStack> itematic$secondaryIconItem(ItemAccess items) {
            return this.secondaryIconItem.flatMap(items::get)
                .map(ItemStack::new);
        }
    }
}
