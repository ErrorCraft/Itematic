package net.errorcraft.itematic.access.world.item;

import net.errorcraft.itematic.core.component.ComponentRunner;
import net.errorcraft.itematic.world.action.context.ActionContext;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public interface ItemStackAccess {
    default boolean itematic$isSuccessfullyLoaded() {
        return false;
    }
    default boolean itematic$cannotBeInteractedWith() {
        return false;
    }
    default void itematic$setFailedKey(ResourceKey<Item> failedKey) {}
    default ResourceKey<Item> itematic$key() {
        throw new AssertionError("Implemented via mixin");
    }
    default int itematic$tryDecrement(int amount) {
        return 0;
    }
    default ItemStack itematic$transmuteCopy(Holder<Item> item) {
        return ItemStack.EMPTY;
    }
    default ItemStack itematic$transmuteCopy(Holder<Item> item, int count) {
        return ItemStack.EMPTY;
    }
    default int itematic$trueMaxDamage() {
        return 0;
    }
    default boolean itematic$canUseWithCurrentDamage() {
        return false;
    }
    default void itematic$damage(int amount, ActionContext context) {}
    default boolean itematic$canFitInsideContainerItems() {
        return false;
    }
    default double itematic$attackSpeedMultiplier() {
        return 0.0d;
    }
    default float itematic$attackDamageBonus(Entity victim, float damage, DamageSource damageSource) {
        return 0.0f;
    }

    default ComponentRunner<InteractionResult> itematic$runInteractionComponents() {
        throw new AssertionError("Implemented via mixin");
    }
}
