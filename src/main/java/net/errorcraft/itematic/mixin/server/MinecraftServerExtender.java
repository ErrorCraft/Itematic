package net.errorcraft.itematic.mixin.server;

import net.errorcraft.itematic.access.server.MinecraftServerAccess;
import net.errorcraft.itematic.server.ServerCreativeModeTabsCache;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.WorldData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftServer.class)
public abstract class MinecraftServerExtender implements MinecraftServerAccess {
    @Shadow
    public abstract WorldData getWorldData();

    @Shadow
    public abstract RegistryAccess.Frozen registryAccess();

    @Unique
    private final ServerCreativeModeTabsCache creativeModeTabs = new ServerCreativeModeTabsCache();

    @Inject(
        method = {
            "<init>",
            "lambda$reloadResources$4"
        },
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/item/crafting/RecipeManager;finalizeRecipeLoading(Lnet/minecraft/world/flag/FeatureFlagSet;)V"
        )
    )
    private void refreshCreativeModeTabs(CallbackInfo info) {
        this.creativeModeTabs.refresh(
            this.getWorldData().enabledFeatures(),
            this.registryAccess()
        );
    }

    @Override
    public ServerCreativeModeTabsCache itematic$creativeModeTabs() {
        return this.creativeModeTabs;
    }
}
