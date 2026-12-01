package net.errorcraft.itematic.access.world.item;

import net.errorcraft.itematic.world.action.ActionEventMap;
import net.errorcraft.itematic.world.action.context.ActionContext;
import net.errorcraft.itematic.world.item.ItemDisplay;
import net.errorcraft.itematic.world.item.ItemEvent;
import net.errorcraft.itematic.world.item.ItemInteractions;
import net.errorcraft.itematic.world.item.behavior.ItemBehaviorSet;
import net.minecraft.world.item.component.ItemAttributeModifiers;

public interface ItemAccess {
    default ItemDisplay itematic$display() {
        throw new AssertionError("Implemented via mixin");
    }
    default void itematic$setDisplay(ItemDisplay display) {}
    default ItemAttributeModifiers itematic$attributeModifiers() {
        throw new AssertionError("Implemented via mixin");
    }
    default void itematic$setAttributeModifiers(ItemAttributeModifiers attributeModifiers) {}
    default ItemInteractions itematic$interactions() {
        throw new AssertionError("Implemented via mixin");
    }
    default void itematic$setInteractions(ItemInteractions interactions) {}
    default ItemBehaviorSet itematic$behavior() {
        throw new AssertionError("Implemented via mixin");
    }
    default void itematic$setBehavior(ItemBehaviorSet components) {}
    default ActionEventMap<ItemEvent> itematic$events() {
        return ActionEventMap.empty();
    }
    default void itematic$setEvents(ActionEventMap<ItemEvent> events) {}
    default boolean itematic$invokeEvent(ItemEvent event, ActionContext context) {
        return false;
    }
    default boolean itematic$hasEventListener(ItemEvent event) {
        return false;
    }
}
