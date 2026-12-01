package net.errorcraft.itematic.world.action.event;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.errorcraft.itematic.util.ItematicCodecs;
import net.errorcraft.itematic.world.action.ActionEntry;
import net.minecraft.core.Holder;

public record CancellableEventEntry(Holder<ActionEntry> entry, boolean cancelOriginalCallOnSuccess) implements EventEntry {
    private static final Codec<CancellableEventEntry> FULL_CODEC = RecordCodecBuilder.create(instance -> instance.group(
        ActionEntry.CODEC.fieldOf("entry").forGetter(CancellableEventEntry::entry),
        Codec.BOOL.fieldOf("cancel_original_call_on_success").forGetter(CancellableEventEntry::cancelOriginalCallOnSuccess)
    ).apply(instance, CancellableEventEntry::new));
    public static final Codec<CancellableEventEntry> CODEC = ItematicCodecs.withAlternative(
        FULL_CODEC,
        ActionEntry.CODEC,
        CancellableEventEntry::new,
        CancellableEventEntry::wrap
    );

    private CancellableEventEntry(Holder<ActionEntry> entry) {
        this(entry, false);
    }

    @Override
    public boolean finalize(boolean result) {
        return result && this.cancelOriginalCallOnSuccess;
    }

    private static Either<CancellableEventEntry, Holder<ActionEntry>> wrap(CancellableEventEntry cancellableEventEntry) {
        if (cancellableEventEntry.cancelOriginalCallOnSuccess) {
            return Either.left(cancellableEventEntry);
        }

        return Either.right(cancellableEventEntry.entry);
    }
}
