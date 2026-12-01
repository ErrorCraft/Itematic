package net.errorcraft.itematic.world.action;

import net.errorcraft.itematic.world.action.event.CancellableEventEntry;
import net.errorcraft.itematic.world.action.event.EventEntry;
import net.errorcraft.itematic.world.action.event.NormalEventEntry;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentType;

public class ActionEventMap {
    private ActionEventMap() {}

    // TODO: Move elsewhere... but where? -> inline in ItemBuilder!
    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private final DataComponentMap.Builder events = DataComponentMap.builder();

        private Builder() {}

        public DataComponentMap build() {
            return this.events.build();
        }

        public Builder add(DataComponentType<NormalEventEntry> event, ActionEntry action) {
            return this.add(event, Holder.direct(action));
        }

        public Builder addCancellable(DataComponentType<CancellableEventEntry> event, ActionEntry action) {
            return this.addCancellable(event, Holder.direct(action));
        }

        public Builder add(DataComponentType<NormalEventEntry> event, Holder<ActionEntry> entry) {
            return this.add(event, new NormalEventEntry(entry));
        }

        public Builder addCancellable(DataComponentType<CancellableEventEntry> event, Holder<ActionEntry> entry) {
            return this.add(event, new CancellableEventEntry(entry, true));
        }

        public <T extends EventEntry> Builder add(DataComponentType<T> event, T entry) {
            this.events.set(event, entry);
            return this;
        }
    }
}
