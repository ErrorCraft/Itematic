package net.errorcraft.itematic.mixin.client.gui.screens.inventory;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.errorcraft.itematic.access.client.gui.screens.inventory.CreativeInventoryListenerAccess;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.CreativeInventoryListener;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(CreativeInventoryListener.class)
public class CreativeInventoryListenerExtender implements CreativeInventoryListenerAccess {
    @Shadow
    @Final
    private Minecraft minecraft;

    @Unique
    @Nullable
    private CreativeModeTab selectedTab = null;

    @WrapOperation(
        method = "slotChanged",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;handleCreativeModeItemAdd(Lnet/minecraft/world/item/ItemStack;I)V"
        )
    )
    @SuppressWarnings("DataFlowIssue")
    private void sendIndex(MultiPlayerGameMode instance, ItemStack clicked, int slot, Operation<Void> original) {
        // TODO: also check whether the tab is hotbar items
        //  - selectedTab != null: creative mode add
        //  - otherwise: do nothing (should use survival stuff)
        System.out.println("send: stack: " + clicked + ", selected tab: " + this.selectedTab);
        if (this.selectedTab == null) {
            original.call(instance, clicked, slot);
            return;
        }

        this.minecraft.gameMode.itematic$handleInfiniteItemAdd(slot, clicked, this.selectedTab);
        this.selectedTab = null;
    }

    @Override
    public void itematic$setSelectedTab(@Nullable CreativeModeTab selectedTab) {
        if (selectedTab == null) {
            System.out.println("set to null");
            System.out.println("current: " + this.selectedTab);
        }

        this.selectedTab = selectedTab;
    }
}
