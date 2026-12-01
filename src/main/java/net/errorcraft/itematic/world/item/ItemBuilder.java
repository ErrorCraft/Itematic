package net.errorcraft.itematic.world.item;

import com.mojang.serialization.Codec;
import net.errorcraft.itematic.world.action.ActionEntry;
import net.errorcraft.itematic.world.action.ActionEventMap;
import net.errorcraft.itematic.world.action.event.CancellableEventEntry;
import net.errorcraft.itematic.world.action.event.NormalEventEntry;
import net.errorcraft.itematic.world.item.behavior.ItemBehavior;
import net.errorcraft.itematic.world.item.behavior.ItemBehaviorSet;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.SwingAnimation;

import java.util.function.BiConsumer;
import java.util.function.UnaryOperator;

public class ItemBuilder {
    private final ResourceKey<Item> item;
    private final BiConsumer<ResourceKey<Item>, Item> bootstrapper;
    private final ItemDisplay.Builder display = ItemDisplay.builder();
    private final ItemAttributeModifiers.Builder attributeModifiers = ItemAttributeModifiers.builder();
    private final ItemBehaviorSet.Builder behavior = ItemBehaviorSet.builder();
    private final ActionEventMap.Builder events = ActionEventMap.builder();

    private ItemBuilder(ResourceKey<Item> item, BiConsumer<ResourceKey<Item>, Item> bootstrapper) {
        this.item = item;
        this.bootstrapper = bootstrapper;
    }

    public static ItemBuilder create(ResourceKey<Item> item, BootstrapContext<Item> registerable) {
        return new ItemBuilder(item, registerable::register);
    }

    public void register() {
        this.bootstrapper.accept(
            this.item,
            Items.create(
                this.display.build(this.item),
                this.attributeModifiers.build(),
                SwingAnimation.DEFAULT,
                this.behavior.build(),
                this.events.build()
            )
        );
    }

    public ItemBuilder display(UnaryOperator<ItemDisplay.Builder> display) {
        display.apply(this.display);
        return this;
    }

    public ItemBuilder attributeModifiers(UnaryOperator<ItemAttributeModifiers.Builder> attributeModifiers) {
        attributeModifiers.apply(this.attributeModifiers);
        return this;
    }

    public <T extends ItemBehavior> ItemBuilder behavior(Codec<T> codec, T behavior) {
        this.behavior.set(codec, behavior);
        return this;
    }

    public ItemBuilder event(DataComponentType<NormalEventEntry> event, ActionEntry action) {
        this.events.add(event, action);
        return this;
    }

    public ItemBuilder event(DataComponentType<NormalEventEntry> event, Holder<ActionEntry> action) {
        this.events.add(event, action);
        return this;
    }

    public ItemBuilder cancellableEvent(DataComponentType<CancellableEventEntry> event, ActionEntry action) {
        this.events.addCancellable(event, action);
        return this;
    }
}
