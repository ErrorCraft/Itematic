package net.errorcraft.itematic.access.client.gui.screens.inventory;

import net.minecraft.world.item.CreativeModeTab;
import org.jspecify.annotations.Nullable;

public interface CreativeInventoryListenerAccess {
    default void itematic$setSelectedTab(@Nullable CreativeModeTab selectedTab) {}
}
