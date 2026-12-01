package net.errorcraft.itematic.network.protocol.game;

import net.errorcraft.itematic.mixin.network.protocol.game.GamePacketTypesAccessor;
import net.minecraft.network.protocol.PacketType;

public class ItematicGamePacketTypes {
    public static final PacketType<ClientboundTwirlPacket> CLIENTBOUND_TWIRL = GamePacketTypesAccessor.createClientbound("twirl");
    public static final PacketType<ServerboundSetInfiniteItemSlotPacket> SERVERBOUND_SET_INFINITE_ITEM_SLOT = GamePacketTypesAccessor.createServerbound("set_infinite_item_slot");

    private ItematicGamePacketTypes() {}
}
