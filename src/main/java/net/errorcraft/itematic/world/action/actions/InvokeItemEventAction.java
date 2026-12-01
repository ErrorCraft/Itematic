package net.errorcraft.itematic.world.action.actions;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.errorcraft.itematic.world.action.Action;
import net.errorcraft.itematic.world.action.ActionType;
import net.errorcraft.itematic.world.action.context.ActionContext;
import net.errorcraft.itematic.world.action.event.EventEntry;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

public record InvokeItemEventAction(DataComponentType<?> event) implements Action<InvokeItemEventAction> {
    public static final MapCodec<InvokeItemEventAction> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        EventEntry.COMPONENT_CODEC.fieldOf("event").forGetter(InvokeItemEventAction::event)
    ).apply(instance, InvokeItemEventAction::new));

    public static <T extends EventEntry> InvokeItemEventAction of(DataComponentType<T> event) {
        DataComponentPatch.builder()
            .build();
        return new InvokeItemEventAction(event);
    }

    @Override
    public ActionType<InvokeItemEventAction> type() {
        return ActionType.INVOKE_ITEM_EVENT;
    }

    @Override
    @SuppressWarnings("unchecked")
    public boolean execute(ActionContext context) {
        return context.getOrDefault(LootContextParams.TOOL, ItemStack.EMPTY)
            .itematic$invokeEvent((DataComponentType<? extends EventEntry>) this.event, context);
    }
}
