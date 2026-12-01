package net.errorcraft.itematic.network.protocol.game;

import net.errorcraft.itematic.core.registries.ItematicRegistries;
import net.errorcraft.itematic.world.item.group.ItemGroup;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.protocol.game.ServerGamePacketListener;
import net.minecraft.world.item.ItemStack;

public record ServerboundSetInfiniteItemSlotPacket(short slot, Holder<ItemGroup> itemGroup, ItemStack stack) implements Packet<ServerGamePacketListener> {
    public static final StreamCodec<RegistryFriendlyByteBuf, ServerboundSetInfiniteItemSlotPacket> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.SHORT, ServerboundSetInfiniteItemSlotPacket::slot,
        ByteBufCodecs.holderRegistry(ItematicRegistries.ITEM_GROUP), ServerboundSetInfiniteItemSlotPacket::itemGroup,
        ItemStack.validatedStreamCodec(ItemStack.OPTIONAL_UNTRUSTED_STREAM_CODEC), ServerboundSetInfiniteItemSlotPacket::stack,
        ServerboundSetInfiniteItemSlotPacket::new
    );

    public ServerboundSetInfiniteItemSlotPacket(int slot, Holder<ItemGroup> itemGroup, ItemStack stack) {
        this((short) slot, itemGroup, stack);
    }

    @Override
    public PacketType<? extends Packet<ServerGamePacketListener>> type() {
        return ItematicGamePacketTypes.SERVERBOUND_SET_INFINITE_ITEM_SLOT;
    }

    @Override
    public void handle(ServerGamePacketListener listener) {
        listener.itematic$handleSetInfiniteItemSlotPacket(this);
    }
}
