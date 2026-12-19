package net.errorcraft.itematic.world.item;

import net.errorcraft.itematic.core.registries.ItematicBuiltInRegistries;
import net.minecraft.util.Util;

public record ItemEvent() {

    @Override
    public boolean equals(Object obj) {
        return this == obj;
    }

    @Override
    public String toString() {
        return Util.getRegisteredName(ItematicBuiltInRegistries.ITEM_EVENT, this);
    }
}
