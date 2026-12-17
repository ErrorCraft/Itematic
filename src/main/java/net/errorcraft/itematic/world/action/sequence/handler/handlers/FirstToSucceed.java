package net.errorcraft.itematic.world.action.sequence.handler.handlers;

import com.mojang.serialization.MapCodec;
import net.errorcraft.itematic.world.action.ActionEntry;
import net.errorcraft.itematic.world.action.context.ActionContext;
import net.errorcraft.itematic.world.action.sequence.handler.SequenceHandler;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public record FirstToSucceed(HolderSet<ActionEntry> entries) implements SequenceHandler<FirstToSucceed> {
    public static final MapCodec<FirstToSucceed> CODEC = SequenceHandler.entriesCodec(
        ActionEntry.LIST_CODEC.xmap(
            FirstToSucceed::new,
            FirstToSucceed::entries
        )
    );

    public static FirstToSucceed of(HolderSet<ActionEntry> entries) {
        return new FirstToSucceed(entries);
    }

    public static Builder builder() {
        return new Builder();
    }

    @Override
    public MapCodec<FirstToSucceed> codec() {
        return CODEC;
    }

    @Override
    public boolean handle(ActionContext context) {
        for (Holder<ActionEntry> entry : this.entries) {
            if (entry.value().execute(context).orElse(false)) {
                return true;
            }
        }

        return false;
    }

    @Override
    public Stream<Holder<ActionEntry>> streamEntries() {
        return this.entries.stream();
    }

    public static class Builder implements SequenceHandler.Builder<FirstToSucceed, FirstToSucceed.Builder> {
        private final List<Holder<ActionEntry>> entries = new ArrayList<>();

        @Override
        public FirstToSucceed build() {
            return new FirstToSucceed(HolderSet.direct(this.entries));
        }

        @Override
        public FirstToSucceed.Builder add(Holder<ActionEntry> entry) {
            this.entries.add(entry);
            return this;
        }
    }
}
