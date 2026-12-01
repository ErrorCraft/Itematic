package net.errorcraft.itematic.access.world.item;

import net.errorcraft.itematic.world.item.group.ItemGroup;
import net.minecraft.core.Holder;
import net.minecraft.world.item.CreativeModeTab;

public interface CreativeModeTabAccess {
    default boolean itematic$place(int index) {
        return false;
    }
    default Holder<ItemGroup> itematic$itemGroup() {
        throw new AssertionError("Implemented via mixin");
    }
    default CreativeModeTab itematic$setItemGroup(Holder<ItemGroup> itemGroup) {
        throw new AssertionError("Implemented via mixin");
    }
}
