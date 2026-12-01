package net.errorcraft.itematic.access.network.protocol.game;

import net.errorcraft.itematic.network.protocol.game.ServerboundSetInfiniteItemSlotPacket;

public interface ServerGamePacketListenerAccess {
    default void itematic$handleSetInfiniteItemSlotPacket(ServerboundSetInfiniteItemSlotPacket packet) {}
}
