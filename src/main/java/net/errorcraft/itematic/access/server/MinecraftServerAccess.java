package net.errorcraft.itematic.access.server;

import net.errorcraft.itematic.server.ServerCreativeModeTabsCache;

public interface MinecraftServerAccess {
    default ServerCreativeModeTabsCache itematic$creativeModeTabs() {
        throw new AssertionError("Implemented via mixin");
    }
}
