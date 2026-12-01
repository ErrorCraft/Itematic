package net.errorcraft.itematic.mixin.world.item;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.errorcraft.itematic.access.world.item.ItemInstanceAccess;
import net.errorcraft.itematic.util.ItematicUtil;
import net.errorcraft.itematic.world.item.ItemInstances;
import net.errorcraft.itematic.world.item.ItemStackTemplates;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStackTemplate;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Function;

@Mixin(ItemStackTemplate.class)
public class ItemStackTemplateExtender implements ItemInstanceAccess {
    @Shadow
    @Final
    private static Logger LOGGER;

    @Shadow
    @Final
    private Holder<Item> item;

    @Unique
    private DataComponentPatch events = DataComponentPatch.EMPTY;

    @ModifyExpressionValue(
        method = "<clinit>",
        at = @At(
            value = "INVOKE",
            target = "Lcom/mojang/serialization/codecs/RecordCodecBuilder;mapCodec(Ljava/util/function/Function;)Lcom/mojang/serialization/MapCodec;"
        )
    )
    private static MapCodec<ItemStackTemplate> addExtraMapCodecFields(MapCodec<ItemStackTemplate> original) {
        return RecordCodecBuilder.mapCodec(instance -> instance.group(
            original.forGetter(Function.identity()),
            DataComponentPatch.CODEC.optionalFieldOf(ItemInstances.FIELD_EVENTS, DataComponentPatch.EMPTY).forGetter(ItemStackTemplate::itematic$events)
        ).apply(instance, ItemStackTemplateExtender::setEvents));
    }

    @ModifyArg(
        method = "<clinit>",
        at = @At(
            value = "INVOKE",
            target = "Lcom/mojang/serialization/Codec;withAlternative(Lcom/mojang/serialization/Codec;Lcom/mojang/serialization/Codec;Ljava/util/function/Function;)Lcom/mojang/serialization/Codec;"
        )
    )
    private static Function<Holder<Item>, ItemStackTemplate> useHolderConstructor(Function<Holder<Item>, ItemStackTemplate> converter) {
        return ItemStackTemplates::of;
    }

    @WrapOperation(
        method = "lambda$static$1",
        at = @At(
            value = "NEW",
            target = "(Lnet/minecraft/world/item/Item;)Lnet/minecraft/world/item/ItemStackTemplate;"
        )
    )
    private static ItemStackTemplate newItemStackTemplateUseHolder(Item item, Operation<ItemStackTemplate> original, Holder<Item> itemHolder) {
        return ItemStackTemplates.of(itemHolder);
    }

    @ModifyExpressionValue(
        method = "<clinit>",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/network/codec/StreamCodec;composite(Lnet/minecraft/network/codec/StreamCodec;Ljava/util/function/Function;Lnet/minecraft/network/codec/StreamCodec;Ljava/util/function/Function;Lnet/minecraft/network/codec/StreamCodec;Ljava/util/function/Function;Lcom/mojang/datafixers/util/Function3;)Lnet/minecraft/network/codec/StreamCodec;"
        )
    )
    private static StreamCodec<RegistryFriendlyByteBuf, ItemStackTemplate> addExtraCompositeStreamCodecEntries(StreamCodec<RegistryFriendlyByteBuf, ItemStackTemplate> original) {
        return StreamCodec.composite(
            original, Function.identity(),
            DataComponentPatch.STREAM_CODEC, ItemStackTemplate::components,
            ItemStackTemplateExtender::setEvents
        );
    }

    @Inject(
        method = {
            "<init>(Lnet/minecraft/world/item/Item;)V",
            "<init>(Lnet/minecraft/world/item/Item;I)V",
            "<init>(Lnet/minecraft/world/item/Item;Lnet/minecraft/core/component/DataComponentPatch;)V"
        },
        at = @At("TAIL")
    )
    private static void logWarningForDirectItems(CallbackInfo info) {
        LOGGER.warn(ItematicUtil.stackTraceMessage("Tried to create an item stack template from an item value directly. This is no longer supported and should be modified to use a holder instead."));
    }

    @ModifyArg(
        method = "get",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/core/component/DataComponentPatch;get(Lnet/minecraft/core/component/DataComponentGetter;Lnet/minecraft/core/component/DataComponentType;)Ljava/lang/Object;"
        )
    )
    private DataComponentGetter useDataComponentsOnItemInstead(DataComponentGetter prototype) {
        return this.item.value().components();
    }

    @Override
    public DataComponentPatch itematic$events() {
        return this.events;
    }

    @Override
    public void itematic$setEvents(DataComponentPatch events) {
        this.events = events;
    }

    @Override
    public @Nullable <T> T itematic$getEvent(DataComponentType<T> event) {
        return this.events.get(this.item.value().itematic$events(), event);
    }

    @Override
    public <T>  boolean itematic$hasEventListener(DataComponentType<T> event) {
        return this.itematic$getEvent(event) != null;
    }

    @Unique
    private static ItemStackTemplate setEvents(ItemStackTemplate template, DataComponentPatch events) {
        template.itematic$setEvents(events);
        return template;
    }
}
