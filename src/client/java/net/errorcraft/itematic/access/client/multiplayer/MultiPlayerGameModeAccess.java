package net.errorcraft.itematic.access.client.multiplayer;

import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

public interface MultiPlayerGameModeAccess {
    default void itematic$handleInfiniteItemAdd(int slot, ItemStack stack, CreativeModeTab origin) {}
}
