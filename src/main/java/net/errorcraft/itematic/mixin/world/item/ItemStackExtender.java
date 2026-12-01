package net.errorcraft.itematic.mixin.world.item;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.errorcraft.itematic.access.world.item.ItemInstanceAccess;
import net.errorcraft.itematic.access.world.item.ItemStackAccess;
import net.errorcraft.itematic.core.component.ItematicDataComponents;
import net.errorcraft.itematic.util.ItematicUtil;
import net.errorcraft.itematic.util.context.ItematicContextKeys;
import net.errorcraft.itematic.world.action.context.ActionContext;
import net.errorcraft.itematic.world.action.context.ItemStackExchanger;
import net.errorcraft.itematic.world.item.ItemEvents;
import net.errorcraft.itematic.world.item.ItemInstances;
import net.errorcraft.itematic.world.item.ItemStacks;
import net.errorcraft.itematic.world.item.component.BlockPlacerComponent;
import net.errorcraft.itematic.world.item.component.UseCooldownMoment;
import net.errorcraft.itematic.world.item.holder.rule.ItemHolderRules;
import net.errorcraft.itematic.world.item.use.duration.UseDuration;
import net.errorcraft.itematic.world.item.weapon.melee.SmashingWeapon;
import net.errorcraft.itematic.world.item.weapon.shooter.method.ShooterMethod;
import net.errorcraft.itematic.world.item.weapon.shooter.method.methods.Chargeable;
import net.fabricmc.fabric.api.item.v1.EnchantingContext;
import net.fabricmc.fabric.api.item.v1.FabricItemStack;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.DefaultedRegistry;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentHolder;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.PatchedDataComponentMap;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.references.BlockItemIds;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stat;
import net.minecraft.stats.StatType;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.component.TooltipProvider;
import net.minecraft.world.item.component.UseCooldown;
import net.minecraft.world.item.component.Weapon;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import org.apache.commons.lang3.math.Fraction;
import org.jspecify.annotations.Nullable;
import org.objectweb.asm.Opcodes;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

@Mixin(ItemStack.class)
public abstract class ItemStackExtender implements DataComponentHolder, ItemInstance, ItemStackAccess, ItemInstanceAccess, FabricItemStack {
    @Shadow
    @Final
    private static Logger LOGGER;

    @Shadow
    @Final
    public static ItemStack EMPTY;

    @Shadow
    private int count;

    @Shadow
    @Final
    private @Nullable Holder<Item> item;

    @Shadow
    @Final
    private PatchedDataComponentMap components;

    @Unique
    private PatchedDataComponentMap events = new PatchedDataComponentMap(DataComponentMap.EMPTY);

    @Shadow
    public abstract boolean isEmpty();

    @Shadow
    public abstract void hurtAndBreak(int amount, ServerLevel level, @Nullable ServerPlayer player, Consumer<ItemStack> onBreak);

    @Shadow
    public abstract int getMaxDamage();

    @Shadow
    public abstract <T extends TooltipProvider> void addToTooltip(DataComponentType<T> type, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> consumer, TooltipFlag flag);

    @Shadow
    public abstract void shrink(int amount);

    @Shadow
    public abstract int getCount();

    @Shadow
    public abstract int getDamageValue();

    @Unique
    private static final Component FAILED_TO_LOAD_NAME = Component.translatable("item.failed_to_load")
        .withStyle(ChatFormatting.RED);

    @Unique
    private static final Component FAILED_TO_LOAD_DESCRIPTION_RETAINED_INFORMATION = Component.translatable("item.failed_to_load.retained_information")
        .withStyle(ChatFormatting.GRAY);

    @Unique
    private static final Component FAILED_TO_LOAD_DESCRIPTION_UPDATE_DATA_PACKS = Component.translatable("item.failed_to_load.update_data_packs")
        .withStyle(ChatFormatting.GRAY);

    @Unique
    private static final ScopedValue<ActionContext> ACTION_CONTEXT = ScopedValue.newInstance();

    @Unique
    @Nullable
    private ResourceKey<Item> failedKey;

    @ModifyExpressionValue(
        method = "lambda$static$0",
        at = @At(
            value = "INVOKE",
            target = "Lcom/mojang/serialization/codecs/RecordCodecBuilder;mapCodec(Ljava/util/function/Function;)Lcom/mojang/serialization/MapCodec;"
        )
    )
    private static MapCodec<ItemStack> addExtraMapCodecFields(MapCodec<ItemStack> original) {
        return RecordCodecBuilder.mapCodec(instance -> instance.group(
            original.forGetter(Function.identity()),
            DataComponentPatch.CODEC.optionalFieldOf(ItemInstances.FIELD_EVENTS, DataComponentPatch.EMPTY).forGetter(ItemStack::itematic$events)
        ).apply(instance, ItemStackExtender::setEvents));
    }

    @WrapOperation(
        method = {
            "<clinit>",
            "lenientOptionalFieldOf"
        },
        at = @At(
            value = "FIELD",
            target = "Lnet/minecraft/world/item/ItemStack;CODEC:Lcom/mojang/serialization/Codec;",
            opcode = Opcodes.GETSTATIC
        )
    )
    private static Codec<ItemStack> useFailableItemStackCodec(Operation<Codec<ItemStack>> original) {
        return ItemStacks.POSSIBLY_FAILED_CODEC;
    }

    @ModifyArg(
        method = {
            "<init>(Lnet/minecraft/world/level/ItemLike;)V",
            "<init>(Lnet/minecraft/world/level/ItemLike;I)V"
        },
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/item/ItemStack;<init>(Lnet/minecraft/core/Holder;I)V"
        )
    )
    @Nullable
    private static Holder<Item> useNullForDirectItemsAndLogWarning(Holder<Item> item) {
        LOGGER.warn(ItematicUtil.stackTraceMessage("Tried to create an item stack from an item or item-like value directly. This is no longer supported and should be modified to use a holder instead."));
        return null;
    }

    @WrapOperation(
        method = {
            "<init>(Lnet/minecraft/core/Holder;I)V",
            "<init>(Lnet/minecraft/core/Holder;ILnet/minecraft/core/component/DataComponentPatch;)V"
        },
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/core/Holder;components()Lnet/minecraft/core/component/DataComponentMap;"
        )
    )
    @Nullable
    private static DataComponentMap doNotGetComponentsToPreventNullPointerException(Holder<Item> instance, Operation<DataComponentMap> original) {
        return null;
    }

    @ModifyArg(
        method = "<init>(Lnet/minecraft/core/Holder;I)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/core/component/PatchedDataComponentMap;<init>(Lnet/minecraft/core/component/DataComponentMap;)V"
        )
    )
    private static DataComponentMap checkNullAndUnboundHolderForConstructor(DataComponentMap prototype, @Local(name = "item", argsOnly = true) @Nullable Holder<Item> item) {
        if (item == null || !item.isBound()) {
            return DataComponentMap.EMPTY;
        }

        return item.value().components();
    }

    @ModifyArg(
        method = "<init>(Lnet/minecraft/core/Holder;ILnet/minecraft/core/component/DataComponentPatch;)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/core/component/PatchedDataComponentMap;fromPatch(Lnet/minecraft/core/component/DataComponentMap;Lnet/minecraft/core/component/DataComponentPatch;)Lnet/minecraft/core/component/PatchedDataComponentMap;"
        )
    )
    private static DataComponentMap checkNullAndUnboundHolderForFromPatch(DataComponentMap prototype, @Local(name = "item", argsOnly = true) @Nullable Holder<Item> item) {
        if (item == null || !item.isBound()) {
            return DataComponentMap.EMPTY;
        }

        return item.value().components();
    }

    @Inject(
        method = "<init>(Lnet/minecraft/core/Holder;ILnet/minecraft/core/component/PatchedDataComponentMap;)V",
        at = @At("TAIL")
    )
    private void setEvents(Holder<Item> item, int count, PatchedDataComponentMap components, CallbackInfo info) {
        this.itematic$setEvents(DataComponentPatch.EMPTY);
    }

    @ModifyExpressionValue(
        method = "validateComponents",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/core/component/DataComponentMap;get(Lnet/minecraft/core/component/DataComponentType;)Ljava/lang/Object;",
            ordinal = 0
        ),
        slice = @Slice(
            from = @At(
                value = "FIELD",
                target = "Lnet/minecraft/core/component/DataComponents;BUNDLE_CONTENTS:Lnet/minecraft/core/component/DataComponentType;",
                opcode = Opcodes.GETSTATIC
            )
        )
    )
    @Nullable
    private static Object alsoGetItemHolderRulesDataComponent(Object original, DataComponentMap components, @Share("itemHolderRules") LocalRef<ItemHolderRules> itemHolderRulesReference) {
        ItemHolderRules itemHolderRules = components.get(ItematicDataComponents.ITEM_HOLDER_RULES);
        if (itemHolderRules == null) {
            return null;
        }

        itemHolderRulesReference.set(itemHolderRules);
        return original;
    }

    @WrapOperation(
        method = "validateComponents",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/item/component/BundleContents;weight()Lcom/mojang/serialization/DataResult;"
        )
    )
    private static DataResult<Fraction> useItemHolderRulesDataComponent(BundleContents instance, Operation<DataResult<Fraction>> original, @Share("itemHolderRules") LocalRef<ItemHolderRules> itemHolderRulesReference) {
        return instance.itematic$occupancy(itemHolderRulesReference.get());
    }

    @WrapMethod(
        method = "use"
    )
    private InteractionResult checkInteractableStackForUse(Level level, Player player, InteractionHand hand, Operation<InteractionResult> original) {
        if (this.itematic$cannotBeInteractedWith()) {
            return InteractionResult.PASS;
        }

        return original.call(level, player, hand);
    }

    @ModifyExpressionValue(
        method = "use",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/item/Item;use(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/InteractionResult;"
        )
    )
    private InteractionResult checkUseCooldownMoment(InteractionResult original, @Local(name = "player", argsOnly = true) Player player, @Local(name = "stackBeforeUse") ItemStack stackBeforeUse) {
        UseCooldownMoment useCooldownMoment = stackBeforeUse.getOrDefault(ItematicDataComponents.USE_COOLDOWN_MOMENT, UseCooldownMoment.DEFAULT);
        if (useCooldownMoment != UseCooldownMoment.ON_START) {
            return original;
        }

        UseCooldown useCooldown = stackBeforeUse.get(DataComponents.USE_COOLDOWN);
        if (useCooldown != null) {
            useCooldown.apply(stackBeforeUse, player);
        }

        return original;
    }

    @WrapWithCondition(
        method = "applyAfterUseComponentSideEffects",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/item/component/UseCooldown;apply(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/LivingEntity;)V"
        )
    )
    private boolean checkUseCooldownMoment(UseCooldown instance, ItemStack stack, LivingEntity user) {
        return stack.getOrDefault(ItematicDataComponents.USE_COOLDOWN_MOMENT, UseCooldownMoment.DEFAULT) == UseCooldownMoment.ON_END;
    }

    @WrapMethod(
        method = "useOn"
    )
    private InteractionResult checkInteractableStackForUseOn(UseOnContext context, Operation<InteractionResult> original) {
        if (this.itematic$cannotBeInteractedWith()) {
            return InteractionResult.PASS;
        }

        return original.call(context);
    }

    @WrapMethod(
        method = "hurtEnemy"
    )
    private boolean checkInteractableStackForHurtEnemy(LivingEntity mob, LivingEntity attacker, Operation<Boolean> original) {
        if (this.itematic$cannotBeInteractedWith()) {
            return false;
        }

        SmashingWeapon smashingWeapon = this.get(ItematicDataComponents.SMASHING_WEAPON);
        if (smashingWeapon != null) {
            smashingWeapon.hurtEnemy((ItemStack)(Object) this, mob, attacker);
        }

        return original.call(mob, attacker);
    }

    @Inject(
        method = "postHurtEnemy",
        at = @At("HEAD")
    )
    private void useDataComponents(LivingEntity mob, LivingEntity attacker, CallbackInfo info) {
        SmashingWeapon smashingWeapon = this.get(ItematicDataComponents.SMASHING_WEAPON);
        if (smashingWeapon != null) {
            smashingWeapon.postHurtEnemy((ItemStack)(Object) this, mob, attacker);
        }
    }

    @WrapMethod(
        method = "postHurtEnemy"
    )
    private void invokeHitEntityItemEventAndStoreActionContext(LivingEntity mob, LivingEntity attacker, Operation<Void> original, @Share("context") LocalRef<ActionContext> contextReference) {
        ItemStack thisStack = (ItemStack)(Object) this;
        ItemStackExchanger stackExchanger = ItemStackExchanger.forEntity(attacker, thisStack);
        InteractionHand usedHand = attacker.getUsedItemHand();
        ActionContext context = ActionContext.builder(attacker.level())
            .stackExchanger(stackExchanger)
            .add(LootContextParams.THIS_ENTITY, attacker)
            .add(LootContextParams.ATTACKING_ENTITY, attacker)
            .add(LootContextParams.ORIGIN, attacker.position())
            .add(LootContextParams.TARGET_ENTITY, mob)
            .add(ItematicContextKeys.INTERACTED_POSITION, mob.position())
            .add(LootContextParams.TOOL, thisStack)
            .add(ItematicContextKeys.HAND, usedHand)
            .add(ItematicContextKeys.EQUIPMENT_SLOT, usedHand.asEquipmentSlot())
            .build();
        contextReference.set(context);
        original.call(mob, attacker);
        this.itematic$invokeEvent(ItemEvents.HIT_ENTITY, context);
        tryUpdateItemStack(attacker, usedHand, thisStack, stackExchanger);
    }

    @WrapOperation(
        method = "postHurtEnemy",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/item/ItemStack;hurtAndBreak(ILnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/EquipmentSlot;)V"
        )
    )
    private void invokeUseWeaponItemEventAndUseActionContext(ItemStack instance, int amount, LivingEntity owner, EquipmentSlot slot, Operation<Void> original, @Local(name = "weapon") Weapon weapon, @Share("context") LocalRef<ActionContext> contextReference) {
        this.itematic$invokeEvent(ItemEvents.USE_WEAPON, contextReference.get());
        this.itematic$damage(weapon.itemDamagePerAttack(), contextReference.get());
    }

    @WrapMethod(
        method = "interactLivingEntity"
    )
    private InteractionResult checkInteractableStackForInteractLivingEntity(Player player, LivingEntity target, InteractionHand hand, Operation<InteractionResult> original) {
        if (this.itematic$cannotBeInteractedWith()) {
            return InteractionResult.PASS;
        }

        return original.call(player, target, hand);
    }

    @ModifyExpressionValue(
        method = "copy",
        at = @At(
            value = "NEW",
            target = "(Lnet/minecraft/core/Holder;ILnet/minecraft/core/component/PatchedDataComponentMap;)Lnet/minecraft/world/item/ItemStack;"
        )
    )
    private ItemStack setExtraFields(ItemStack original) {
        original.itematic$setEvents(this.itematic$events());
        if (this.failedKey != null) {
            original.itematic$setFailedKey(this.failedKey);
        }

        return original;
    }

    @WrapMethod(
        method = "canDestroyBlock"
    )
    private boolean checkSuccessfullyLoaded(BlockState state, Level level, BlockPos pos, Player player, Operation<Boolean> original) {
        if (!this.itematic$isSuccessfullyLoaded()) {
            return false;
        }

        return original.call(state, level, pos, player);
    }

    @Inject(
        method = "onDestroyed",
        at = @At("HEAD")
    )
    private void onDestroyedUseDataComponents(ItemEntity itemEntity, CallbackInfo info) {
        BlockPlacerComponent blockPlacer = this.get(ItematicDataComponents.BLOCK_PLACER);
        if (blockPlacer != null) {
            blockPlacer.onDestroyed(itemEntity);
        }

        BundleContents bundleContents = this.get(DataComponents.BUNDLE_CONTENTS);
        if (bundleContents != null) {
            bundleContents.itematic$onDestroyed(itemEntity);
        }
    }

    @WrapMethod(
        method = "onUseTick"
    )
    private void checkInteractableStackForOnUseTickAndUseDataComponents(Level level, LivingEntity livingEntity, int ticksRemaining, Operation<Void> original) {
        if (this.itematic$cannotBeInteractedWith()) {
            return;
        }

        int usedTicks = livingEntity.itematic$usedItemTicks();
        UseDuration useDuration = this.get(ItematicDataComponents.USE_DURATION);
        if (useDuration != null) {
            useDuration.using((ItemStack)(Object) this, usedTicks, ticksRemaining, livingEntity);
        }

        original.call(level, livingEntity, ticksRemaining);
    }

    @WrapOperation(
        method = "onUseTick",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/item/ItemStack;get(Lnet/minecraft/core/component/DataComponentType;)Ljava/lang/Object;"
        )
    )
    @Nullable
    private Object doNotUseConsumableDataComponent(ItemStack instance, DataComponentType<Consumable> componentType, Operation<Object> original) {
        return null;
    }

    @ModifyArg(
        method = "onUseTick",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/item/component/KineticWeapon;damageEntities(Lnet/minecraft/world/item/ItemStack;ILnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/EquipmentSlot;)V"
        )
    )
    private int passUsedTicksInstead(int ticksRemaining, @Local(name = "livingEntity", argsOnly = true) LivingEntity livingEntity) {
        return livingEntity.itematic$usedItemTicks();
    }

    @WrapMethod(
        method = "releaseUsing"
    )
    private void checkInteractableStackForReleaseUsing(Level level, LivingEntity entity, int remainingTime, Operation<Void> original) {
        if (this.itematic$cannotBeInteractedWith()) {
            return;
        }

        original.call(level, entity, remainingTime);
    }

    @WrapMethod(
        method = "mineBlock"
    )
    private void checkInteractableStackForMineBlock(Level level, BlockState state, BlockPos pos, Player owner, Operation<Void> original) {
        if (this.itematic$cannotBeInteractedWith()) {
            return;
        }

        original.call(level, state, pos, owner);
    }

    @WrapOperation(
        method = "inventoryTick",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/item/Item;inventoryTick(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/EquipmentSlot;)V"
        )
    )
    private void checkFailed(Item instance, ItemStack itemStack, ServerLevel level, Entity owner, EquipmentSlot slot, Operation<Void> original) {
        if (!this.itematic$isSuccessfullyLoaded()) {
            return;
        }

        original.call(instance, itemStack, level, owner, slot);
    }

    @WrapMethod(
        method = "onCraftedBy"
    )
    private void checkInteractableStackForOnCraftedBy(Player player, int craftCount, Operation<Void> original) {
        if (this.itematic$cannotBeInteractedWith()) {
            return;
        }

        original.call(player, craftCount);
    }

    @WrapOperation(
        method = "typeHolder",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/item/Item;builtInRegistryHolder()Lnet/minecraft/core/Holder$Reference;"
        )
    )
    private Holder.@Nullable Reference<Item> useNull(Item instance, Operation<Holder.Reference<Item>> original) {
        return null;
    }

    @WrapMethod(
        method = "getItem"
    )
    private Item checkInteractableStackForGetItem(Operation<Item> original) {
        if (this.itematic$cannotBeInteractedWith()) {
            return Items.AIR;
        }

        return original.call();
    }

    @WrapOperation(
        method = "isEmpty",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/core/Holder;value()Ljava/lang/Object;"
        )
    )
    @Nullable
    private <T> T checkNull(@Nullable Holder<T> instance, Operation<T> original) {
        if (instance == null) {
            return null;
        }

        return original.call(instance);
    }

    @ModifyReturnValue(
        method = "isEmpty",
        at = @At("TAIL")
    )
    private boolean checkNullForEmptyStack(boolean original) {
        return original || (this.failedKey == null && (this.item == null || this.item.is(BlockItemIds.AIR.item())));
    }

    @ModifyReturnValue(
        method = "isItemEnabled",
        at = @At("RETURN")
    )
    private boolean checkSuccessfullyLoaded(boolean original) {
        return original && this.itematic$isSuccessfullyLoaded();
    }

    @WrapMethod(
        method = "is(Ljava/util/function/Predicate;)Z"
    )
    public boolean checkInteractableStackForIsPredicate(Predicate<Holder<Item>> item, Operation<Boolean> original) {
        if (this.itematic$cannotBeInteractedWith()) {
            return false;
        }

        return original.call(item);
    }

    @WrapMethod(
        method = {
            "isSameItem",
            "isSameItemSameComponents"
        }
    )
    private static boolean checkEmptyStacksPrematurely(ItemStack a, ItemStack b, Operation<Boolean> original) {
        if (a.isEmpty() && b.isEmpty()) {
            return true;
        }

        return original.call(a, b);
    }

    @WrapOperation(
        method = {
            "isSameItem",
            "isSameItemSameComponents"
        },
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/item/ItemStack;is(Ljava/lang/Object;)Z"
        )
    )
    private static boolean checkSuccessfullyLoadedAndHolder(ItemStack instance, Object o, Operation<Boolean> original, @Local(name = "b", argsOnly = true) ItemStack b) {
        if (!instance.itematic$isSuccessfullyLoaded() || !b.itematic$isSuccessfullyLoaded()) {
            return instance.itematic$key() == b.itematic$key();
        }

        return instance.is(b.typeHolder());
    }

    @WrapMethod(
        method = "useOnRelease"
    )
    private boolean alsoCheckShooterMethodDataComponent(Operation<Boolean> original) {
        ShooterMethod<?> method = this.get(ItematicDataComponents.SHOOTER_METHOD);
        if (method == Chargeable.INSTANCE) {
            return true;
        }

        return original.call();
    }

    @WrapMethod(
        method = {
            "getHoverName",
            "getDisplayName"
        }
    )
    private Component checkSuccessfullyLoaded(Operation<Component> original) {
        if (!this.itematic$isSuccessfullyLoaded()) {
            return FAILED_TO_LOAD_NAME;
        }

        return original.call();
    }

    @WrapMethod(
        method = "getItemName"
    )
    private Component checkInteractableStackForGetItemName(Operation<Component> original) {
        if (this.itematic$cannotBeInteractedWith()) {
            return Component.empty();
        }

        return original.call();
    }

    @WrapMethod(
        method = "addDetailsToTooltip"
    )
    private void checkSuccessfullyLoaded(Item.TooltipContext context, TooltipDisplay display, @Nullable Player player, TooltipFlag tooltipFlag, Consumer<Component> builder, Operation<Void> original) {
        if (this.itematic$isSuccessfullyLoaded()) {
            original.call(context, display, player, tooltipFlag, builder);
            return;
        }

        builder.accept(
            Component.translatable(
                "item.failed_to_load.could_not_find_item",
                Component.translationArg(this.itematic$key().identifier())
            ).withStyle(ChatFormatting.GRAY)
        );
        builder.accept(FAILED_TO_LOAD_DESCRIPTION_RETAINED_INFORMATION);
        builder.accept(FAILED_TO_LOAD_DESCRIPTION_UPDATE_DATA_PACKS);
    }

    @WrapOperation(
        method = "addDetailsToTooltip",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/item/Item;appendHoverText(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/Item$TooltipContext;Lnet/minecraft/world/item/component/TooltipDisplay;Ljava/util/function/Consumer;Lnet/minecraft/world/item/TooltipFlag;)V"
        )
    )
    private void addStaticTooltip(Item instance, ItemStack itemStack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> builder, TooltipFlag tooltipFlag, Operation<Void> original) {
        instance.itematic$display().tooltip().ifPresent(tooltip -> tooltip.forEach(builder));
    }

    @Inject(
        method = "addDetailsToTooltip",
        at = @At(
            value = "FIELD",
            target = "Lnet/minecraft/core/component/DataComponents;ENTITY_DATA:Lnet/minecraft/core/component/DataComponentType;",
            opcode = Opcodes.GETSTATIC
        )
    )
    private void addEntityPlacerTooltip(Item.TooltipContext context, TooltipDisplay display, @Nullable Player player, TooltipFlag tooltipFlag, Consumer<Component> builder, CallbackInfo info) {
        this.addToTooltip(ItematicDataComponents.ENTITY_PLACER, context, display, builder, tooltipFlag);
    }

    @WrapOperation(
        method = "addDetailsToTooltip",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/core/DefaultedRegistry;getKey(Ljava/lang/Object;)Lnet/minecraft/resources/Identifier;"
        )
    )
    private <T> Identifier getIdHolder(DefaultedRegistry<Item> instance, T t, Operation<Identifier> original) {
        return this.itematic$key().identifier();
    }

    @WrapMethod(
        method = "overrideStackedOnOther"
    )
    private boolean checkInteractableStackForOverrideStackedOnOther(Slot slot, ClickAction clickAction, Player player, Operation<Boolean> original) {
        if (this.itematic$cannotBeInteractedWith() || !slot.getItem().itematic$isSuccessfullyLoaded()) {
            return false;
        }

        return original.call(slot, clickAction, player);
    }

    @WrapMethod(
        method = "overrideOtherStackedOnMe"
    )
    private boolean checkInteractableStackForOverrideOtherStackedOnMe(ItemStack other, Slot slot, ClickAction clickAction, Player player, SlotAccess carriedItem, Operation<Boolean> original) {
        if (this.itematic$cannotBeInteractedWith() || !slot.getItem().itematic$isSuccessfullyLoaded()) {
            return false;
        }

        return original.call(other, slot, clickAction, player, carriedItem);
    }

    @ModifyArg(
        method = "hurtAndBreak(ILnet/minecraft/server/level/ServerLevel;Lnet/minecraft/server/level/ServerPlayer;Ljava/util/function/Consumer;)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/item/ItemStack;applyDamage(ILnet/minecraft/server/level/ServerPlayer;Ljava/util/function/Consumer;)V"
        )
    )
    private int limitDamageApplied(int newDamage) {
        return Math.min(newDamage, this.itematic$trueMaxDamage());
    }

    @Inject(
        method = "applyDamage",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/item/ItemStack;setDamageValue(I)V",
            shift = At.Shift.AFTER
        )
    )
    private void invokeDamageItemEvent(int newDamage, @Nullable ServerPlayer player, Consumer<Item> onBreak, CallbackInfo info) {
        if (!ACTION_CONTEXT.isBound()) {
            return;
        }

        this.itematic$invokeEvent(ItemEvents.DAMAGE_ITEM, ACTION_CONTEXT.get());
    }

    @Inject(
        method = "applyDamage",
        at = @At(
            value = "INVOKE",
            target = "Ljava/util/function/Consumer;accept(Ljava/lang/Object;)V"
        )
    )
    private void invokeBreakItemEvent(int newDamage, @Nullable ServerPlayer player, Consumer<Item> onBreak, CallbackInfo info) {
        if (!ACTION_CONTEXT.isBound()) {
            return;
        }

        this.itematic$invokeEvent(ItemEvents.BREAK_ITEM, ACTION_CONTEXT.get());
    }

    @WrapOperation(
        method = {
            "useOn",
            "hurtEnemy",
            "mineBlock",
            "onCraftedBy"
        },
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/stats/StatType;get(Ljava/lang/Object;)Lnet/minecraft/stats/Stat;"
        )
    )
    @SuppressWarnings("DataFlowIssue")
    private <T> Stat<Item> getStatUseHolder(StatType<Item> instance, T argument, Operation<Stat<T>> original) {
        return instance.itematic$get(this.item);
    }

    @WrapOperation(
        method = "lambda$getDamageSource$1",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/item/Item;getItemDamageSource(Lnet/minecraft/world/entity/LivingEntity;)Lnet/minecraft/world/damagesource/DamageSource;"
        )
    )
    @Nullable
    private DamageSource getDamageSourceUseDataComponent(Item instance, LivingEntity attacker, Operation<DamageSource> original) {
        SmashingWeapon smashingWeapon = this.get(ItematicDataComponents.SMASHING_WEAPON);
        if (smashingWeapon != null) {
            return smashingWeapon.damageSource(attacker);
        }

        return null;
    }

    @WrapMethod(
        method = "toString"
    )
    public String toStringUseHolder(Operation<String> original) {
        return this.count + " " + this.itematic$key().identifier();
    }

    @WrapMethod(
        method = "hashItemAndComponents"
    )
    private static int checkInteractableStackForHashItemAndComponents(@Nullable ItemStack item, Operation<Integer> original) {
        if (item != null && (item.itematic$cannotBeInteractedWith() || !item.typeHolder().isBound())) {
            return 0;
        }

        return original.call(item);
    }

    @Override
    public int getMaxStackSize() {
        if (this.itematic$isSuccessfullyLoaded()) {
            return ItemInstance.super.getMaxStackSize();
        }

        return this.count;
    }

    @Override
    public boolean canBeEnchantedWith(Holder<Enchantment> enchantment, EnchantingContext context) {
        // Use the original implementation again
        return enchantment.value().canEnchant((ItemStack)(Object) this);
    }

    @Override
    public DataComponentPatch itematic$events() {
        return this.events.asPatch();
    }

    @Override
    public void itematic$setEvents(DataComponentPatch events) {
        DataComponentMap prototype = this.item != null && this.item.isBound()
            ? this.item.value().itematic$events()
            : DataComponentMap.EMPTY;
        this.events = PatchedDataComponentMap.fromPatch(prototype, events);
    }

    @Override
    public boolean itematic$isSuccessfullyLoaded() {
        return this.failedKey == null;
    }

    @Override
    public boolean itematic$cannotBeInteractedWith() {
        return !this.itematic$isSuccessfullyLoaded() || this.isEmpty();
    }

    @Override
    public void itematic$setFailedKey(ResourceKey<Item> failedKey) {
        this.failedKey = failedKey;
    }

    @Override
    public ResourceKey<Item> itematic$key() {
        if (this.failedKey != null) {
            return this.failedKey;
        }

        if (this.item == null) {
            return BlockItemIds.AIR.item();
        }

        return this.item.unwrapKey().orElse(BlockItemIds.AIR.item());
    }

    @Override
    public int itematic$tryDecrement(int amount) {
        int actualAmount = Math.min(amount, this.getCount());
        this.shrink(actualAmount);
        return actualAmount;
    }

    @Override
    public ItemStack itematic$transmuteCopy(Holder<Item> item) {
        return this.itematic$transmuteCopy(item, this.count);
    }

    @Override
    public ItemStack itematic$transmuteCopy(Holder<Item> item, int count) {
        if (this.isEmpty()) {
            return EMPTY;
        }

        return this.transmuteCopyIgnoreEmpty(item, count);
    }

    @Override
    public int itematic$trueMaxDamage() {
        int maxDamage = this.getMaxDamage();
        if (this.has(ItematicDataComponents.PRESERVE_DAMAGED_ITEM)) {
            return maxDamage - 1;
        }

        return maxDamage;
    }

    @Override
    public boolean itematic$canUseWithCurrentDamage() {
        return this.getDamageValue() < this.itematic$trueMaxDamage();
    }

    @Override
    public void itematic$damage(int amount, ActionContext context) {
        if (!(context.level() instanceof ServerLevel level)) {
            return;
        }

        ScopedValue.where(ACTION_CONTEXT, context)
            .run(() -> {
                LivingEntity entity = context.get(LootContextParams.THIS_ENTITY, LivingEntity.class);
                this.hurtAndBreak(
                    amount,
                    level,
                    entity instanceof ServerPlayer player ? player : null,
                    stack -> this.onItemBroken(stack, entity, context)
                );
            });
    }

    @Override
    public @Nullable <T> T itematic$getEvent(DataComponentType<T> event) {
        if (this.itematic$cannotBeInteractedWith()) {
            return null;
        }

        return this.events.get(event);
    }

    @Override
    public <T> boolean itematic$hasEventListener(DataComponentType<T> event) {
        if (this.itematic$cannotBeInteractedWith()) {
            return false;
        }

        return this.events.has(event);
    }

    @Override
    public boolean itematic$canFitInsideContainerItems() {
        BlockPlacerComponent blockPlacer = this.get(ItematicDataComponents.BLOCK_PLACER);
        if (blockPlacer != null) {
            return blockPlacer.canFitInsideContainerItems();
        }

        return true;
    }

    @Override
    public double itematic$attackSpeedMultiplier() {
        return this.getOrDefault(ItematicDataComponents.ATTACK_SPEED_MULTIPLIER, 1.0d);
    }

    @Override
    public float itematic$attackDamageBonus(Entity victim, float damage, DamageSource damageSource) {
        SmashingWeapon smashingWeapon = this.get(ItematicDataComponents.SMASHING_WEAPON);
        if (smashingWeapon != null) {
            return smashingWeapon.attackDamageBonus(victim, damage, damageSource);
        }

        return 0.0f;
    }

    @Unique
    private ItemStack transmuteCopyIgnoreEmpty(Holder<Item> item, int count) {
        ItemStack stack = new ItemStack(item, count, this.components.asPatch());
        stack.itematic$setEvents(this.itematic$events());
        return stack;
    }

    @Unique
    private void onItemBroken(ItemStack stack, @Nullable LivingEntity entity, ActionContext context) {
        EquipmentSlot slot = context.get(ItematicContextKeys.EQUIPMENT_SLOT);
        if (slot != null && entity != null) {
            entity.onEquippedItemBroken(stack, slot);
        }

        this.itematic$invokeEvent(ItemEvents.BREAK_ITEM, context);
    }

    @Unique
    private static void tryUpdateItemStack(@Nullable LivingEntity target, InteractionHand hand, ItemStack stack, ItemStackExchanger stackExchanger) {
        if (target == null) {
            return;
        }

        ItemStack newStack = stackExchanger.result();
        if (stack == newStack) {
            return;
        }

        target.setItemInHand(hand, newStack);
    }

    @Unique
    private static ItemStack setEvents(ItemStack stack, DataComponentPatch events) {
        stack.itematic$setEvents(events);
        return stack;
    }

    @Mixin(targets = "net/minecraft/world/item/ItemStack$1")
    public static class StreamCodecExtender {
        @Shadow
        @Final
        StreamCodec<RegistryFriendlyByteBuf, DataComponentPatch> val$patchCodec;

        // yoo hoo HERE
        @WrapMethod(
            method = "decode(Lnet/minecraft/network/RegistryFriendlyByteBuf;)Lnet/minecraft/world/item/ItemStack;"
        )
        private ItemStack checkForFailed(RegistryFriendlyByteBuf input, Operation<ItemStack> original) {
            if (input.readBoolean()) {
                return original.call(input);
            }

            ResourceKey<Item> item = input.readResourceKey(Registries.ITEM);
            int count = input.readVarInt();
            return ItemStacks.createFailed(item, count, DataComponentPatch.EMPTY, DataComponentPatch.EMPTY);
        }

        @ModifyExpressionValue(
            method = "decode(Lnet/minecraft/network/RegistryFriendlyByteBuf;)Lnet/minecraft/world/item/ItemStack;",
            at = @At(
                value = "NEW",
                target = "(Lnet/minecraft/core/Holder;ILnet/minecraft/core/component/DataComponentPatch;)Lnet/minecraft/world/item/ItemStack;"
            )
        )
        private ItemStack decodeExtraStreamCodecEntries(ItemStack original, RegistryFriendlyByteBuf input) {
            original.itematic$setEvents(this.val$patchCodec.decode(input));
            return original;
        }

        @WrapMethod(
            method = "encode(Lnet/minecraft/network/RegistryFriendlyByteBuf;Lnet/minecraft/world/item/ItemStack;)V"
        )
        private void checkForFailed(RegistryFriendlyByteBuf output, ItemStack itemStack, Operation<Void> original) {
            if (itemStack.itematic$isSuccessfullyLoaded()) {
                output.writeBoolean(true);
                original.call(output, itemStack);
                return;
            }

            output.writeBoolean(false);
            output.writeResourceKey(itemStack.itematic$key());
            output.writeVarInt(itemStack.count());
        }

        @Inject(
            method = "encode(Lnet/minecraft/network/RegistryFriendlyByteBuf;Lnet/minecraft/world/item/ItemStack;)V",
            at = @At(
                value = "INVOKE",
                target = "Lnet/minecraft/network/codec/StreamCodec;encode(Ljava/lang/Object;Ljava/lang/Object;)V",
                shift = At.Shift.AFTER
            )
        )
        private void encodeExtraStreamCodecEntries(RegistryFriendlyByteBuf output, ItemStack itemStack, CallbackInfo info) {
            this.val$patchCodec.encode(output, itemStack.itematic$events());
        }
    }

    @Mixin(targets = "net/minecraft/world/item/ItemStack$3")
    public static class ValidatedStreamCodecExtender {
        @WrapOperation(
            method = "decode(Lnet/minecraft/network/RegistryFriendlyByteBuf;)Lnet/minecraft/world/item/ItemStack;",
            at = @At(
                value = "FIELD",
                target = "Lnet/minecraft/world/item/ItemStack;CODEC:Lcom/mojang/serialization/Codec;",
                opcode = Opcodes.GETSTATIC
            )
        )
        private Codec<ItemStack> useFailableItemStackCodec(Operation<Codec<ItemStack>> original) {
            return ItemStacks.POSSIBLY_FAILED_CODEC;
        }
    }
}
