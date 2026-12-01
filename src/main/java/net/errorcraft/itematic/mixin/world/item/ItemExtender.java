package net.errorcraft.itematic.mixin.world.item;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.mojang.serialization.Codec;
import net.errorcraft.itematic.access.world.item.ItemAccess;
import net.errorcraft.itematic.core.component.ItematicDataComponents;
import net.errorcraft.itematic.util.context.ItematicContextKeys;
import net.errorcraft.itematic.world.action.ActionEventMap;
import net.errorcraft.itematic.world.action.context.ActionContext;
import net.errorcraft.itematic.world.action.context.ItemStackExchanger;
import net.errorcraft.itematic.world.item.ItemDisplay;
import net.errorcraft.itematic.world.item.ItemEvent;
import net.errorcraft.itematic.world.item.ItemInteractions;
import net.errorcraft.itematic.world.item.behavior.ItemBehaviorSet;
import net.errorcraft.itematic.world.item.component.BlockBrusher;
import net.errorcraft.itematic.world.item.component.BlockPlacerComponent;
import net.errorcraft.itematic.world.item.component.BookContent;
import net.errorcraft.itematic.world.item.component.Bucket;
import net.errorcraft.itematic.world.item.component.Castable;
import net.errorcraft.itematic.world.item.component.EntityController;
import net.errorcraft.itematic.world.item.component.EntityPlacerComponent;
import net.errorcraft.itematic.world.item.component.GliderFuel;
import net.errorcraft.itematic.world.item.component.InventoryTickListener;
import net.errorcraft.itematic.world.item.component.RecipesComponent;
import net.errorcraft.itematic.world.item.component.Throwable;
import net.errorcraft.itematic.world.item.equipment.EquipmentUtil;
import net.errorcraft.itematic.world.item.holder.rule.ItemHolderRules;
import net.errorcraft.itematic.world.item.use.duration.UseDuration;
import net.errorcraft.itematic.world.item.weapon.shooter.method.ShooterMethod;
import net.fabricmc.fabric.api.item.v1.EnchantingContext;
import net.fabricmc.fabric.api.item.v1.FabricItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.DefaultedRegistry;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentInitializers;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.codec.RegistryCodecs;
import net.minecraft.network.chat.Component;
import net.minecraft.references.BlockItemIds;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.component.BlocksAttacks;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.DebugStickState;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.KineticWeapon;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Optional;

@Mixin(Item.class)
public abstract class ItemExtender implements ItemAccess, FabricItem {
    @Unique
    private ItemDisplay display;

    @Unique
    private ItemAttributeModifiers attributeModifiers;

    @Unique
    private ItemInteractions interactions;

    @Unique
    private ItemBehaviorSet behavior;

    @Unique
    private DataComponentMap dataComponents;

    @Unique
    private ActionEventMap<ItemEvent> events;

    @WrapOperation(
        method = "<clinit>",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/core/DefaultedRegistry;holderByNameCodec()Lcom/mojang/serialization/Codec;"
        )
    )
    private static Codec<Holder<Item>> doNotUseStaticRegistry(DefaultedRegistry<Item> instance, Operation<Codec<Holder<Item>>> original) {
        return RegistryCodecs.holder(Registries.ITEM);
    }

    @WrapOperation(
        method = "lambda$static$0",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/core/Holder;is(Lnet/minecraft/core/Holder;)Z"
        )
    )
    private static boolean isAirCheckId(Holder<Item> instance, Holder<Item> holder, Operation<Boolean> original) {
        return instance.is(BlockItemIds.AIR.item());
    }

    @WrapOperation(
        method = "<init>",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/item/Item$Properties;itemIdOrThrow()Lnet/minecraft/resources/ResourceKey;"
        )
    )
    @Nullable
    private ResourceKey<Item> doNotGetItemIdToPreventNullPointerException(Item.Properties instance, Operation<ResourceKey<Item>> original) {
        return null;
    }

    @WrapOperation(
        method = "<init>",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/core/component/DataComponentInitializers;add(Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/core/component/DataComponentInitializers$Initializer;)V"
        )
    )
    private void doNotAddDataComponentInitializer(DataComponentInitializers instance, ResourceKey<Item> key, DataComponentInitializers.Initializer<Item> initializer, Operation<Void> original) {}

    @WrapMethod(
        method = "components"
    )
    private DataComponentMap useFieldInsteadOfIntrusiveHolder(Operation<DataComponentMap> original) {
        return this.dataComponents;
    }

    @WrapMethod(
        method = "use",
        order = 1001
    )
    public InteractionResult invokeItemEvents(Level level, Player player, InteractionHand hand, Operation<InteractionResult> original, @Share("stackExchanger") LocalRef<ItemStackExchanger> stackExchangerReference) {
        ItemStack stack = player.getItemInHand(hand);
        ItemStackExchanger stackExchanger = ItemStackExchanger.forEntity(player, stack);
        stackExchangerReference.set(stackExchanger);
        InteractionResult result = original.call(level, player, hand);
        if (level instanceof ServerLevel serverLevel) {
            ActionContext context = ActionContext.builder(serverLevel)
                .stackExchanger(stackExchanger)
                .add(LootContextParams.THIS_ENTITY, player)
                .add(LootContextParams.ORIGIN, player.position())
                .add(LootContextParams.TOOL, stack)
                .add(ItematicContextKeys.HAND, hand)
                .build();
            if (stack.itematic$invokeEvent(ItemEvent.USE, context) && !result.consumesAction()) {
                result = InteractionResult.CONSUME;
            }
        }

        if (result instanceof InteractionResult.Success success) {
            return success.heldItemTransformedTo(stackExchanger.result());
        }

        return result;
    }

    @WrapMethod(
        method = "use"
    )
    private InteractionResult useDataComponents(Level level, Player player, InteractionHand hand, Operation<InteractionResult> original, @Share("stackExchanger") LocalRef<ItemStackExchanger> stackExchangerReference) {
        ItemStack stack = player.getItemInHand(hand);
        ShooterMethod<?> method = stack.get(ItematicDataComponents.SHOOTER_METHOD);
        if (method != null && method.tryShoot(stack, level, player, hand)) {
            return InteractionResult.CONSUME;
        }

        if (stack.has(DataComponents.RECIPES)) {
            return RecipesComponent.grantRecipes(level, player, hand);
        }

        GliderFuel gliderFuel = stack.get(ItematicDataComponents.GLIDER_FUEL);
        if (gliderFuel != null && gliderFuel.canBoost(player)) {
            return gliderFuel.boost(player, level, stack);
        }

        EntityController entityController = stack.get(ItematicDataComponents.ENTITY_CONTROLLER);
        if (entityController != null && entityController.canControlVehicle(player, level)) {
            return entityController.controlVehicle(level, player, hand, stack);
        }

        Castable castable = stack.get(ItematicDataComponents.CASTABLE);
        if (castable != null) {
            castable.use(level, player, stack, stackExchangerReference.get());
            return InteractionResult.SUCCESS;
        }

        Throwable throwable = stack.get(ItematicDataComponents.THROWABLE);
        if (throwable != null && throwable.tryUseInstantly(level, player, stack, stackExchangerReference.get())) {
            return InteractionResult.SUCCESS;
        }

        UseDuration useDuration = stack.get(ItematicDataComponents.USE_DURATION);
        if (useDuration != null && useDuration.canUse(stack, UseDuration.Pass.NORMAL)) {
            return useDuration.tryStartUsing(level, stack, player, hand);
        }

        BlockPlacerComponent blockPlacer = stack.get(ItematicDataComponents.BLOCK_PLACER);
        if (blockPlacer != null && blockPlacer.canUse(BlockPlacerComponent.Pass.FLUID)) {
            return blockPlacer.use(level, player, hand, stack, stackExchangerReference.get());
        }

        EntityPlacerComponent entityPlacer = stack.get(ItematicDataComponents.ENTITY_PLACER);
        if (entityPlacer != null && entityPlacer.canUse(EntityPlacerComponent.Pass.FLUID)) {
            return entityPlacer.use(level, player, hand, stack, stackExchangerReference.get());
        }

        Bucket bucket = stack.get(ItematicDataComponents.BUCKET);
        if (bucket != null) {
            return bucket.use(level, player, hand, stack, stackExchangerReference.get());
        }

        if (stack.has(DataComponents.WRITABLE_BOOK_CONTENT) || stack.has(DataComponents.WRITTEN_BOOK_CONTENT)) {
            BookContent.open(player, stack, hand);
            return InteractionResult.SUCCESS;
        }

        return original.call(level, player, hand);
    }

    @WrapOperation(
        method = "use",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/item/ItemStack;get(Lnet/minecraft/core/component/DataComponentType;)Ljava/lang/Object;",
            ordinal = 0
        ),
        slice = @Slice(
            from = @At(
                value = "FIELD",
                target = "Lnet/minecraft/core/component/DataComponents;CONSUMABLE:Lnet/minecraft/core/component/DataComponentType;",
                opcode = Opcodes.GETSTATIC
            )
        )
    )
    @Nullable
    private Object doNotUseConsumableDataComponent(ItemStack instance, DataComponentType<Consumable> componentType, Operation<Object> original) {
        return null;
    }

    @WrapOperation(
        method = "use",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/item/equipment/Equippable;swapWithEquipmentSlot(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/player/Player;)Lnet/minecraft/world/InteractionResult;"
        )
    )
    private InteractionResult passActionContext(Equippable instance, ItemStack inHand, Player player, Operation<InteractionResult> original, @Local(name = "hand", argsOnly = true) InteractionHand hand, @Share("stackExchanger") LocalRef<ItemStackExchanger> stackExchangerReference) {
        ActionContext context = ActionContext.builder(player.level())
            .stackExchanger(stackExchangerReference.get())
            .add(LootContextParams.THIS_ENTITY, player)
            .add(LootContextParams.ORIGIN, player.position())
            .add(LootContextParams.TOOL, inHand)
            .add(ItematicContextKeys.HAND, hand)
            .build();
        return ScopedValue.where(EquipmentUtil.ON_EQUIP_ACTION_CONTEXT, context)
            .call(() -> original.call(instance, inHand, player));
    }

    @WrapOperation(
        method = "use",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/item/ItemStack;has(Lnet/minecraft/core/component/DataComponentType;)Z",
            ordinal = 0
        ),
        slice = @Slice(
            from = @At(
                value = "FIELD",
                target = "Lnet/minecraft/core/component/DataComponents;BLOCKS_ATTACKS:Lnet/minecraft/core/component/DataComponentType;",
                opcode = Opcodes.GETSTATIC
            )
        )
    )
    private boolean doNotUseBlocksAttacksDataComponent(ItemStack instance, DataComponentType<BlocksAttacks> componentType, Operation<Object> original) {
        return false;
    }

    @WrapOperation(
        method = "use",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/item/ItemStack;get(Lnet/minecraft/core/component/DataComponentType;)Ljava/lang/Object;",
            ordinal = 0
        ),
        slice = @Slice(
            from = @At(
                value = "FIELD",
                target = "Lnet/minecraft/core/component/DataComponents;KINETIC_WEAPON:Lnet/minecraft/core/component/DataComponentType;",
                opcode = Opcodes.GETSTATIC
            )
        )
    )
    @Nullable
    private Object doNotUseKineticWeaponDataComponent(ItemStack instance, DataComponentType<KineticWeapon> componentType, Operation<Object> original) {
        return null;
    }

    @WrapMethod(
        method = "useOn",
        order = 1001
    )
    public InteractionResult invokeItemEvents(UseOnContext context, Operation<InteractionResult> original, @Share("stackExchanger") LocalRef<ItemStackExchanger> stackExchangerReference) {
        ItemStackExchanger stackExchanger = context.itematic$stackExchanger();
        LivingEntity user = context.getPlayer();
        ItemStack stack = context.getItemInHand();
        InteractionHand hand = context.getHand();
        ActionContext actionContext = ActionContext.builder(context.getLevel())
            .stackExchanger(stackExchanger)
            .addOptional(LootContextParams.THIS_ENTITY, user)
            .addOptional(LootContextParams.ORIGIN, user, Entity::position)
            .add(ItematicContextKeys.INTERACTED_POSITION, Vec3.atCenterOf(context.getClickedPos()))
            .add(LootContextParams.TOOL, stack)
            .add(ItematicContextKeys.HAND, hand)
            .add(ItematicContextKeys.SIDE, context.getClickedFace())
            .build();
        if (stack.itematic$invokeEvent(ItemEvent.BEFORE_USE_ON_BLOCK, actionContext) && this.cancelsOriginalCallOnSuccess(ItemEvent.BEFORE_USE_ON_BLOCK)) {
            tryUpdateItemStack(user, hand, stack, stackExchanger);
            return InteractionResult.CONSUME.heldItemTransformedTo(stackExchanger.result());
        }

        stackExchangerReference.set(stackExchanger);
        InteractionResult result = original.call(context);
        if (stack.itematic$invokeEvent(ItemEvent.USE_ON_BLOCK, actionContext) && !result.consumesAction()) {
            result = InteractionResult.CONSUME;
        }

        tryUpdateItemStack(user, hand, stack, stackExchanger);
        if (result instanceof InteractionResult.Success success) {
            return success.heldItemTransformedTo(stackExchanger.result());
        }

        return result;
    }

//    @WrapMethod(
//        method = "useOn"
//    )
//    private InteractionResult useDataComponents(UseOnContext context, Operation<InteractionResult> original, @Share("stackExchanger") LocalRef<ItemStackExchanger> stackExchangerReference) {
//        InteractionResult result = InteractionResult.PASS;
//        ItemStack stack = context.getItemInHand();
//        UseDuration useDuration = stack.get(ItematicDataComponents.USE_DURATION);
//        if (useDuration != null && useDuration.canUse(stack, UseDuration.Pass.BLOCK) && context.getPlayer() != null) {
//            result = result.itematic$merge(
//                useDuration.tryStartUsing(context.getLevel(), stack, context.getPlayer(), context.getHand())
//            );
//        }
//
//        BlockPlacerComponent blockPlacer = stack.get(ItematicDataComponents.BLOCK_PLACER);
//        if (blockPlacer != null && blockPlacer.canUse(BlockPlacerComponent.Pass.BLOCK)) {
//            result = result.itematic$merge(
//                blockPlacer.useOn(context, stackExchangerReference.get())
//            );
//        }
//
//        EntityPlacerComponent entityPlacer = stack.get(ItematicDataComponents.ENTITY_PLACER);
//        if (entityPlacer != null && entityPlacer.canUse(EntityPlacerComponent.Pass.BLOCK)) {
//            result = result.itematic$merge(
//                entityPlacer.useOn(context, stackExchangerReference.get())
//            );
//        }
//
//        DebugStickState debugStickState = stack.get(DataComponents.DEBUG_STICK_STATE);
//        if (debugStickState != null) {
//            result = result.itematic$merge(
//                debugStickState.itematic$cycleSelectedPropertyValue(context)
//            );
//        }
//
////        return original.call(context);
//        return result;
//    }

    @WrapMethod(
        method = "useOn"
    )
    private InteractionResult useDataComponents(UseOnContext context, Operation<InteractionResult> original, @Share("stackExchanger") LocalRef<ItemStackExchanger> stackExchangerReference) {
        return context.getItemInHand().itematic$runInteractionComponents()
            .run(
                ItematicDataComponents.USE_DURATION,
                useDuration -> useDuration.tryStartUsing(context)
            )
            .run(
                ItematicDataComponents.BLOCK_PLACER,
                blockPlacer -> blockPlacer.useOn(context, stackExchangerReference.get()),
                InteractionResult::consumesAction
            )
            .run(
                ItematicDataComponents.ENTITY_PLACER,
                blockPlacer -> blockPlacer.useOn(context, stackExchangerReference.get()),
                InteractionResult::consumesAction
            )
            .run(
                DataComponents.DEBUG_STICK_STATE,
                debugStickState -> debugStickState.itematic$cycleSelectedPropertyValue(context)
            )
            .run(
                DataComponents.BLOCK_TRANSFORMER,
                blockTransformer -> blockTransformer.value().transformBlock(context),
                InteractionResult::consumesAction
            )
            .result();
    }

    @WrapMethod(
        method = "mineBlock"
    )
    public boolean useDataComponents(ItemStack itemStack, Level level, BlockState state, BlockPos pos, LivingEntity owner, Operation<Boolean> original, @Share("context") LocalRef<ActionContext> contextReference) {
        ItemStackExchanger stackExchanger = ItemStackExchanger.forEntity(owner, itemStack);
        ActionContext context = ActionContext.builder(level)
            .stackExchanger(stackExchanger)
            .add(LootContextParams.THIS_ENTITY, owner)
            .add(LootContextParams.ORIGIN, owner.position())
            .add(ItematicContextKeys.INTERACTED_POSITION, Vec3.atCenterOf(pos))
            .add(LootContextParams.TOOL, itemStack)
            .add(ItematicContextKeys.EQUIPMENT_SLOT, EquipmentSlot.MAINHAND)
            .build();
        contextReference.set(context);
        boolean result = original.call(itemStack, level, state, pos, owner);
        itemStack.itematic$invokeEvent(ItemEvent.BROKE_BLOCK, context);
        tryUpdateItemStack(owner, InteractionHand.MAIN_HAND, itemStack, stackExchanger);
        return result;
    }

    @WrapOperation(
        method = "mineBlock",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/item/ItemStack;hurtAndBreak(ILnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/EquipmentSlot;)V"
        )
    )
    private void invokeUseToolItemEventAndUseActionContext(ItemStack instance, int amount, LivingEntity owner, EquipmentSlot slot, Operation<Void> original, @Share("context") LocalRef<ActionContext> contextReference) {
        instance.itematic$invokeEvent(ItemEvent.USE_TOOL, contextReference.get());
        instance.itematic$damage(amount, contextReference.get());
    }

    @WrapMethod(
        method = "interactLivingEntity",
        order = 1001
    )
    public InteractionResult invokeItemEvents(ItemStack itemStack, Player player, LivingEntity target, InteractionHand type, Operation<InteractionResult> original) {
        ItemStackExchanger stackExchanger = ItemStackExchanger.forEntity(player, itemStack);
        ActionContext context = ActionContext.builder(player.level())
            .stackExchanger(stackExchanger)
            .add(LootContextParams.THIS_ENTITY, player)
            .add(LootContextParams.ORIGIN, player.position())
            .add(LootContextParams.TARGET_ENTITY, target)
            .add(ItematicContextKeys.INTERACTED_POSITION, target.position())
            .add(LootContextParams.TOOL, itemStack)
            .add(ItematicContextKeys.HAND, type)
            .build();
        if (itemStack.itematic$invokeEvent(ItemEvent.BEFORE_USE_ON_ENTITY, context) && this.cancelsOriginalCallOnSuccess(ItemEvent.BEFORE_USE_ON_ENTITY)) {
            tryUpdateItemStack(player, type, itemStack, stackExchanger);
            return InteractionResult.CONSUME.heldItemTransformedTo(stackExchanger.result());
        }

        InteractionResult result = original.call(itemStack, player, target, type);
        if (itemStack.itematic$invokeEvent(ItemEvent.USE_ON_ENTITY, context) && !result.consumesAction()) {
            result = InteractionResult.CONSUME;
        }

        tryUpdateItemStack(player, type, itemStack, stackExchanger);
        if (result instanceof InteractionResult.Success success) {
            return success.heldItemTransformedTo(stackExchanger.result());
        }

        return result;
    }

    @WrapMethod(
        method = "interactLivingEntity"
    )
    private InteractionResult useDataComponents(ItemStack itemStack, Player player, LivingEntity target, InteractionHand type, Operation<InteractionResult> original) {
        UseDuration useDuration = itemStack.get(ItematicDataComponents.USE_DURATION);
        if (useDuration != null && useDuration.canUse(itemStack, UseDuration.Pass.ENTITY)) {
            return useDuration.tryStartUsing(player.level(), itemStack, player, type);
        }

        return original.call(itemStack, player, target, type);
    }

    @Inject(
        method = "onUseTick",
        at = @At("HEAD")
    )
    public void useDataComponents(Level level, LivingEntity livingEntity, ItemStack itemStack, int ticksRemaining, CallbackInfo info) {
        int usedTicks = livingEntity.itematic$usedItemTicks();
        BlockBrusher blockBrusher = itemStack.get(ItematicDataComponents.BLOCK_BRUSHER);
        if (blockBrusher != null) {
            blockBrusher.brush(itemStack, level, livingEntity, usedTicks);
        }

        ItemHolderRules itemHolderRules = itemStack.get(ItematicDataComponents.ITEM_HOLDER_RULES);
        if (itemHolderRules != null) {
            itemHolderRules.tryDrop(itemStack, level, livingEntity, usedTicks);
        }

        ShooterMethod<?> method = itemStack.get(ItematicDataComponents.SHOOTER_METHOD);
        if (method != null) {
            method.hold(itemStack, level, livingEntity, usedTicks);
        }
    }

    @WrapMethod(
        method = "releaseUsing"
    )
    public boolean useDataComponents(ItemStack itemStack, Level level, LivingEntity entity, int remainingTime, Operation<Boolean> original) {
        boolean result = false;
        int usedTicks = entity.itematic$usedItemTicks();
        ItemStackExchanger stackExchanger = ItemStackExchanger.forEntity(entity, itemStack);
        UseDuration useDuration = itemStack.get(ItematicDataComponents.USE_DURATION);
        if (useDuration != null) {
            useDuration.stopUsing(itemStack, level, entity, stackExchanger);
            result = true;
        }

        ShooterMethod<?> method = itemStack.get(ItematicDataComponents.SHOOTER_METHOD);
        if (method != null) {
            result |= method.stop(itemStack, level, entity, usedTicks);
        }

        Throwable throwable = itemStack.get(ItematicDataComponents.THROWABLE);
        if (throwable != null) {
            result |= throwable.stopUsing(itemStack, level, entity, usedTicks, stackExchanger);
        }

        if (level instanceof ServerLevel serverLevel) {
            ActionContext context = ActionContext.builder(serverLevel)
                .stackExchanger(stackExchanger)
                .add(LootContextParams.THIS_ENTITY, entity)
                .add(LootContextParams.ORIGIN, entity.position())
                .add(LootContextParams.TOOL, itemStack)
                .add(ItematicContextKeys.HAND, entity.getUsedItemHand())
                .build();
            itemStack.itematic$invokeEvent(ItemEvent.STOPPED_USING, context);
        }

        tryUpdateItemStack(entity, InteractionHand.MAIN_HAND, itemStack, stackExchanger);
        return result;
    }

    @WrapMethod(
        method = "finishUsingItem"
    )
    public ItemStack useDataComponents(ItemStack itemStack, Level level, LivingEntity entity, Operation<ItemStack> original) {
        ItemStackExchanger stackExchanger = ItemStackExchanger.forEntity(entity, itemStack);
        UseDuration useDuration = itemStack.get(ItematicDataComponents.USE_DURATION);
        if (useDuration != null) {
            useDuration.finishUsing(itemStack, level, entity, stackExchanger);
        }

        if (level instanceof ServerLevel serverLevel) {
            ActionContext context = ActionContext.builder(serverLevel)
                .stackExchanger(stackExchanger)
                .add(LootContextParams.THIS_ENTITY, entity)
                .add(LootContextParams.ORIGIN, entity.position())
                .add(LootContextParams.TOOL, itemStack)
                .add(ItematicContextKeys.HAND, entity.getUsedItemHand())
                .build();
            itemStack.itematic$invokeEvent(ItemEvent.FINISHED_USING, context);
        }

        return stackExchanger.result();
    }

    @Inject(
        method = "inventoryTick",
        at = @At("HEAD")
    )
    public void callInventoryTickListeners(ItemStack itemStack, ServerLevel level, Entity owner, EquipmentSlot slot, CallbackInfo info) {
        itemStack.getAllOfType(InventoryTickListener.class)
            .forEach(inventoryTickListener -> inventoryTickListener.itematic$onInventoryTick(level, itemStack, owner, slot));
    }

    @WrapMethod(
        method = "overrideStackedOnOther"
    )
    public boolean useDataComponents(ItemStack self, Slot slot, ClickAction clickAction, Player player, Operation<Boolean> original) {
        ItemHolderRules itemHolderRules = self.get(ItematicDataComponents.ITEM_HOLDER_RULES);
        if (itemHolderRules == null) {
            return false;
        }

        return itemHolderRules.clickOnSlot(self, slot, clickAction, player);
    }

    @WrapMethod(
        method = "overrideOtherStackedOnMe"
    )
    public boolean useDataComponents(ItemStack self, ItemStack other, Slot slot, ClickAction clickAction, Player player, SlotAccess carriedItem, Operation<Boolean> original) {
        ItemHolderRules itemHolderRules = self.get(ItematicDataComponents.ITEM_HOLDER_RULES);
        if (itemHolderRules == null) {
            return false;
        }

        ItemStackExchanger stackExchanger = ItemStackExchanger.forEntityAlways(player, other);
        if (itemHolderRules.clickedOnWithStack(self, other, slot, clickAction, player, stackExchanger)) {
            carriedItem.set(stackExchanger.result());
            return true;
        }

        return false;
    }

    @Inject(
        method = "onCraftedPostProcess",
        at = @At("HEAD")
    )
    public void useDataComponents(ItemStack itemStack, Level level, CallbackInfo info) {
        Items.FILLED_MAP.onCraftedPostProcess(itemStack, level);
    }

    @WrapMethod(
        method = "canDestroyBlock"
    )
    private boolean useDataComponents(ItemStack itemStack, BlockState state, Level level, BlockPos pos, LivingEntity user, Operation<Boolean> original) {
        DebugStickState debugStickState = itemStack.get(DataComponents.DEBUG_STICK_STATE);
        if (debugStickState != null) {
            debugStickState.itematic$cycleProperty(user, state, level, pos, itemStack);
            return false;
        }

        return original.call(itemStack, state, level, pos, user);
    }

    @WrapOperation(
        method = "getDestroySpeed",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/item/component/Tool;getMiningSpeed(Lnet/minecraft/world/level/block/state/BlockState;)F"
        )
    )
    private float getMiningSpeedPassItemStack(Tool instance, BlockState state, Operation<Float> original, ItemStack itemStack) {
        return instance.itematic$getMiningSpeed(itemStack, state);
    }

    @WrapOperation(
        method = "isCorrectToolForDrops",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/item/component/Tool;isCorrectForDrops(Lnet/minecraft/world/level/block/state/BlockState;)Z"
        )
    )
    private boolean isCorrectForDropsPassItemStack(Tool instance, BlockState state, Operation<Boolean> original, ItemStack itemStack) {
        return instance.itematic$isCorrectForDrops(itemStack, state);
    }

    @WrapMethod(
        method = "getUseAnimation"
    )
    public ItemUseAnimation getUseActionUseDataComponent(ItemStack itemStack, Operation<ItemUseAnimation> original) {
        return itemStack.getOrDefault(ItematicDataComponents.USE_ANIMATION, ItemUseAnimation.NONE);
    }

    @WrapMethod(
        method = "getUseDuration"
    )
    public int getUseDurationUseDataComponent(ItemStack itemStack, LivingEntity user, Operation<Integer> original) {
        UseDuration useDuration = itemStack.get(ItematicDataComponents.USE_DURATION);
        if (useDuration == null) {
            return 0;
        }

        return useDuration.ticks(itemStack, user);
    }

    @WrapMethod(
        method = "getDescriptionId"
    )
    public final String useItemDisplay(Operation<String> original) {
        return this.display.translationKey();
    }

    @WrapMethod(
        method = "getName(Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/network/chat/Component;"
    )
    public Component getNameUseDataComponents(ItemStack itemStack, Operation<Component> original) {
        PotionContents potionContents = itemStack.get(DataComponents.POTION_CONTENTS);
        if (potionContents != null) {
            return potionContents.getName(this.display.translationKey() + ".effect.");
        }

        DyeColor baseColor = itemStack.get(DataComponents.BASE_COLOR);
        if (baseColor != null) {
            return Component.translatable(this.display.translationKey() + "." + baseColor.getName());
        }

        return original.call(itemStack);
    }

    @WrapMethod(
        method = "getTooltipImage"
    )
    public Optional<TooltipComponent> getTooltipImageUseDataComponents(ItemStack itemStack, Operation<Optional<TooltipComponent>> original) {
        BundleContents bundleContents = itemStack.get(DataComponents.BUNDLE_CONTENTS);
        if (bundleContents != null) {
            return bundleContents.itematic$tooltipImage(itemStack);
        }

        return original.call(itemStack);
    }

    @Override
    public ItemDisplay itematic$display() {
        return this.display;
    }

    @Override
    public void itematic$setDisplay(ItemDisplay display) {
        this.display = display;
    }

    @Override
    public ItemAttributeModifiers itematic$attributeModifiers() {
        return this.attributeModifiers;
    }

    @Override
    public ItemInteractions itematic$interactions() {
        return this.interactions;
    }

    @Override
    public void itematic$setInteractions(ItemInteractions interactions) {
        this.interactions = interactions;
    }

    @Override
    public void itematic$setAttributeModifiers(ItemAttributeModifiers attributeModifiers) {
        this.attributeModifiers = attributeModifiers;
    }

    @Override
    public ItemBehaviorSet itematic$behavior() {
        return this.behavior;
    }

    @Override
    public void itematic$setBehavior(ItemBehaviorSet components) {
        this.behavior = components;
        this.dataComponents = this.createDefaultDataComponents();
    }

    @Override
    public ActionEventMap<ItemEvent> itematic$events() {
        return this.events;
    }

    @Override
    public void itematic$setEvents(ActionEventMap<ItemEvent> events) {
        this.events = events;
    }

    @Override
    public boolean itematic$invokeEvent(ItemEvent event, ActionContext context) {
        return this.events.invokeEvent(event, context);
    }

    @Override
    public boolean itematic$hasEventListener(ItemEvent event) {
        return this.events.hasListener(event);
    }

    @Override
    public boolean canBeEnchantedWith(ItemStack stack, Holder<Enchantment> enchantment, EnchantingContext context) {
        return true;
    }

    @Unique
    private boolean cancelsOriginalCallOnSuccess(ItemEvent event) {
        return this.events.cancelsOriginalCallOnSuccess(event);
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
    private DataComponentMap createDefaultDataComponents() {
        DataComponentMap.Builder builder = DataComponentMap.builder()
            .addAll(DataComponents.COMMON_ITEM_COMPONENTS);
        this.display.addComponents(builder);
        this.interactions.addComponents(builder);
        this.behavior.addComponents(builder);
        if (!this.attributeModifiers.modifiers().isEmpty()) {
            builder.set(DataComponents.ATTRIBUTE_MODIFIERS, this.attributeModifiers);
        }

        return builder.build();
    }

    @Mixin(Item.Properties.class)
    public static class PropertiesExtender {
        @WrapMethod(
            method = {
                "usingConvertsTo",
                "craftRemainder(Lnet/minecraft/world/item/Item;)Lnet/minecraft/world/item/Item$Properties;"
            }
        )
        private Item.Properties doNotUseToPreventCreatingNewItemStackTemplateWithItem(Item item, Operation<Item.Properties> original) {
            return (Item.Properties) (Object) this;
        }

        @WrapMethod(
            method = "effectiveDescriptionId"
        )
        @Nullable
        private String effectiveDescriptionIdUseNull(Operation<String> original) {
            return null;
        }

        @WrapMethod(
            method = "effectiveModel"
        )
        @Nullable
        private Identifier effectiveModelUseNull(Operation<Identifier> original) {
            return null;
        }
    }
}
