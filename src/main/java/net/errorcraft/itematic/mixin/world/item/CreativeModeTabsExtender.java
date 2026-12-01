package net.errorcraft.itematic.mixin.world.item;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.errorcraft.itematic.world.item.group.ClientCreativeModeTabs;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.stream.Stream;

@Mixin(CreativeModeTabs.class)
public class CreativeModeTabsExtender {
    @WrapMethod(
        method = "streamAllTabs"
    )
    private static Stream<CreativeModeTab> streamCachedTabsFromDataDrivenRegistry(Operation<Stream<CreativeModeTab>> original) {
        return ClientCreativeModeTabs.CACHE.streamTabs();
    }

    @WrapMethod(
        method = "getDefaultTab"
    )
    private static CreativeModeTab useCachedTabFromDataDrivenRegistry(Operation<CreativeModeTab> original) {
        return ClientCreativeModeTabs.CACHE.firstTab();
    }

    @WrapMethod(
        method = "searchTab"
    )
    private static CreativeModeTab useCachedSearchTabFromDataDrivenRegistry(Operation<CreativeModeTab> original) {
        return ClientCreativeModeTabs.CACHE.search();
    }

    @WrapOperation(
        method = "tryRebuildTabContents",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/item/CreativeModeTabs;buildAllTabContents(Lnet/minecraft/world/item/CreativeModeTab$ItemDisplayParameters;)V"
        )
    )
    private static void cacheCreativeModeTabsFromDataDrivenRegistryAndDoNotTriggerFabricApiValidation(CreativeModeTab.ItemDisplayParameters parameters, Operation<Void> original, @Local(name = "lookup", argsOnly = true) HolderLookup.Provider lookup) {
        ClientCreativeModeTabs.CACHE.refresh(lookup, parameters);
    }
}
