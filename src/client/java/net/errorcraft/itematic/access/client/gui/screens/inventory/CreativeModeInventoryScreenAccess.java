package net.errorcraft.itematic.access.client.gui.screens.inventory;

import java.util.function.IntConsumer;

public interface CreativeModeInventoryScreenAccess {
    interface ItemPickerMenuAccess {
        default void itematic$setStartIndexConsumer(IntConsumer startIndexConsumer) {}
    }
}
