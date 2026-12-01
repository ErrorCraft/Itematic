package net.errorcraft.itematic.access.world.item;

import net.errorcraft.itematic.world.item.ItemDisplay;
import net.errorcraft.itematic.world.item.behavior.ItemBehaviorSet;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.SwingAnimation;

public interface ItemAccess {
    default ItemDisplay itematic$display() {
        throw new AssertionError("Implemented via mixin");
    }
    default void itematic$setDisplay(ItemDisplay display) {}
    default ItemAttributeModifiers itematic$attributeModifiers() {
        throw new AssertionError("Implemented via mixin");
    }
    default void itematic$setAttributeModifiers(ItemAttributeModifiers attributeModifiers) {}
    default SwingAnimation itematic$interactAnimation() {
        throw new AssertionError("Implemented via mixin");
    }
    default void itematic$setInteractAnimation(SwingAnimation interactAnimation) {}
    default ItemBehaviorSet itematic$behavior() {
        throw new AssertionError("Implemented via mixin");
    }
    default void itematic$setBehavior(ItemBehaviorSet components) {}
    default DataComponentMap itematic$events() {
        return DataComponentMap.EMPTY;
    }
    default void itematic$setEvents(DataComponentMap events) {}
}
