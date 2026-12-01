package net.errorcraft.itematic.world.action.event;

import com.mojang.serialization.Codec;
import net.errorcraft.itematic.core.registries.ItematicBuiltInRegistries;
import net.errorcraft.itematic.world.action.ActionEntry;
import net.errorcraft.itematic.world.action.context.ActionContext;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentType;

public interface EventEntry {
    // TODO: Move fields to item-related stuff... (ItemEvents class?)
    Codec<DataComponentType<?>> COMPONENT_CODEC = Codec.lazyInitialized(ItematicBuiltInRegistries.ITEM_EVENT::byNameCodec);
    Codec<DataComponentMap> CODEC = DataComponentMap.makeCodec(COMPONENT_CODEC);

    default boolean execute(Object caller, ActionContext context) {
        if (!context.tryMarkEntry(caller, this)) {
            return false;
        }

        boolean result = this.entry().value().execute(context).orElse(false);
        context.unmarkEntry(caller, this);
        return this.finalize(result);
    }
    boolean finalize(boolean result);
    Holder<ActionEntry> entry();
}
