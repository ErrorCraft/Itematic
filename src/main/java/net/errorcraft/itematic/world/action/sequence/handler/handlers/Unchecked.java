package net.errorcraft.itematic.world.action.sequence.handler.handlers;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.errorcraft.itematic.world.action.ActionEntry;
import net.errorcraft.itematic.world.action.context.ActionContext;
import net.errorcraft.itematic.world.action.sequence.handler.SequenceHandler;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public record Unchecked(HolderSet<ActionEntry> entries) implements SequenceHandler<Unchecked> {
    public static final Codec<Unchecked> INLINE_CODEC = ActionEntry.LIST_CODEC.xmap(
        Unchecked::new,
        Unchecked::entries
    );
    public static final MapCodec<Unchecked> CODEC = SequenceHandler.entriesCodec(INLINE_CODEC);

    public static Builder builder() {
        return new Builder();
    }

    @Override
    public MapCodec<Unchecked> codec() {
        return CODEC;
    }

    @Override
    public boolean handle(ActionContext context) {
        boolean result = false;
        for (Holder<ActionEntry> entry : this.entries) {
            result |= entry.value().execute(context).orElse(false);
        }

        return result;
    }

    @Override
    public Stream<Holder<ActionEntry>> streamEntries() {
        return this.entries.stream();
    }

    public static class Builder implements SequenceHandler.Builder<Unchecked, Builder> {
        private final List<Holder<ActionEntry>> entries = new ArrayList<>();

        @Override
        public Unchecked build() {
            return new Unchecked(HolderSet.direct(this.entries));
        }

        @Override
        public Builder add(Holder<ActionEntry> entry) {
            this.entries.add(entry);
            return this;
        }
    }
}
