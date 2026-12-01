package net.errorcraft.itematic.mixin.client.multiplayer;

import net.errorcraft.itematic.access.client.multiplayer.MultiPlayerGameModeAccess;
import net.errorcraft.itematic.network.protocol.game.ServerboundSetInfiniteItemSlotPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(MultiPlayerGameMode.class)
public class MultiPlayerGameModeExtender implements MultiPlayerGameModeAccess {
    @Shadow
    @Final
    private Minecraft minecraft;

    @Shadow
    @Final
    private ClientPacketListener connection;

    @Override
    @SuppressWarnings("DataFlowIssue")
    public void itematic$handleInfiniteItemAdd(int slot, ItemStack stack, CreativeModeTab origin) {
        if (!this.minecraft.player.hasInfiniteMaterials()) {
            return;
        }

        // TODO: use existing packet lol
        this.connection.send(new ServerboundSetInfiniteItemSlotPacket(slot, origin.itematic$itemGroup(), stack));
    }
}
