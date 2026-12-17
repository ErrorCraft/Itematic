package net.errorcraft.itematic.access.client.gui.screens;

import net.minecraft.core.HolderGetter;
import net.minecraft.world.item.Item;

public interface CreateFlatWorldScreenAccess {
    default HolderGetter<Item> itematic$items() {
        throw new AssertionError("Implemented via mixin");
    }
    default void itematic$setItems(HolderGetter<Item> items) {}

    interface DetailsListAccess {
        default HolderGetter<Item> itematic$items() {
            throw new AssertionError("Implemented via mixin");
        }
    }
}
