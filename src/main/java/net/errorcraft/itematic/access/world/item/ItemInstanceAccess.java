package net.errorcraft.itematic.access.world.item;

import net.errorcraft.itematic.world.action.context.ActionContext;
import net.errorcraft.itematic.world.action.event.EventEntry;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import org.jspecify.annotations.Nullable;

public interface ItemInstanceAccess {
    default void itematic$setEvents(DataComponentPatch events) {}
    default DataComponentPatch itematic$events() {
        throw new AssertionError("Implemented via mixin");
    }
    default <T extends EventEntry> boolean itematic$invokeEvent(DataComponentType<T> event, ActionContext context) {
        T eventEntry = this.itematic$getEvent(event);
        if (eventEntry == null) {
            return false;
        }

        return eventEntry.execute(this, context);
    }
    @Nullable
    default <T> T itematic$getEvent(DataComponentType<T> event) {
        throw new AssertionError("Implemented via mixin");
    }
    default <T> boolean itematic$hasEventListener(DataComponentType<T> event) {
        return false;
    }
}
