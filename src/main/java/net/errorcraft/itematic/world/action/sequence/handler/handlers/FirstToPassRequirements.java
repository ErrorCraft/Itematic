package net.errorcraft.itematic.world.action.sequence.handler.handlers;

import com.mojang.serialization.MapCodec;
import net.errorcraft.itematic.world.action.ActionEntry;
import net.errorcraft.itematic.world.action.context.ActionContext;
import net.errorcraft.itematic.world.action.sequence.handler.SequenceHandler;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

public record FirstToPassRequirements(HolderSet<ActionEntry> entries) implements SequenceHandler<FirstToPassRequirements> {
    public static final MapCodec<FirstToPassRequirements> CODEC = SequenceHandler.entriesCodec(
        ActionEntry.LIST_CODEC.xmap(
            FirstToPassRequirements::new,
            FirstToPassRequirements::entries
        )
    );

    public static Builder builder() {
        return new Builder();
    }

    public static FirstToPassRequirements of(HolderSet<ActionEntry> entries) {
        return new FirstToPassRequirements(entries);
    }

    @Override
    public MapCodec<FirstToPassRequirements> codec() {
        return CODEC;
    }

    @Override
    public boolean handle(ActionContext context) {
        for (Holder<ActionEntry> entry : this.entries) {
            Optional<Boolean> result = entry.value().execute(context);
            if (result.isPresent()) {
                return result.get();
            }
        }

        return false;
    }

    @Override
    public Stream<Holder<ActionEntry>> streamEntries() {
        return this.entries.stream();
    }

    public static class Builder implements SequenceHandler.Builder<FirstToPassRequirements, Builder> {
        private final List<Holder<ActionEntry>> entries = new ArrayList<>();

        private Builder() {}

        @Override
        public FirstToPassRequirements build() {
            return new FirstToPassRequirements(HolderSet.direct(this.entries));
        }

        @Override
        public Builder add(Holder<ActionEntry> entry) {
            this.entries.add(entry);
            return this;
        }
    }
}
