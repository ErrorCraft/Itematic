package net.errorcraft.itematic.world.action.event;

import com.mojang.serialization.Codec;
import net.errorcraft.itematic.world.action.ActionEntry;
import net.minecraft.core.Holder;

public record NormalEventEntry(Holder<ActionEntry> entry) implements EventEntry {
    public static final Codec<NormalEventEntry> CODEC = ActionEntry.CODEC.xmap(
        NormalEventEntry::new,
        NormalEventEntry::entry
    );

    @Override
    public boolean finalize(boolean result) {
        return result;
    }
}
