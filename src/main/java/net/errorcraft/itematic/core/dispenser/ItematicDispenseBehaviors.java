package net.errorcraft.itematic.core.dispenser;

import net.errorcraft.itematic.core.registries.ItematicRegistries;
import net.errorcraft.itematic.references.SoundEventIds;
import net.errorcraft.itematic.world.action.ActionEntry;
import net.errorcraft.itematic.world.action.Actions;
import net.errorcraft.itematic.world.action.actions.BrushArmadilloAtPositionAction;
import net.errorcraft.itematic.world.action.actions.ChargeRespawnAnchorAction;
import net.errorcraft.itematic.world.action.actions.DamageItemAction;
import net.errorcraft.itematic.world.action.actions.DecrementItemAction;
import net.errorcraft.itematic.world.action.actions.EquipEntityAtPositionAction;
import net.errorcraft.itematic.world.action.actions.EquipHorseWithChestAtPositionAction;
import net.errorcraft.itematic.world.action.actions.ExchangeItemAction;
import net.errorcraft.itematic.world.action.actions.InvokeItemEventAction;
import net.errorcraft.itematic.world.action.actions.PlaceBlockFromItemAction;
import net.errorcraft.itematic.world.action.actions.PlaceCarvedPumpkinAction;
import net.errorcraft.itematic.world.action.actions.PlaySoundAction;
import net.errorcraft.itematic.world.action.actions.ShearAtPositionAction;
import net.errorcraft.itematic.world.action.actions.ShootProjectileFromItemAction;
import net.errorcraft.itematic.world.action.actions.SpawnEntityAction;
import net.errorcraft.itematic.world.action.actions.SpawnEntityFromItemAction;
import net.errorcraft.itematic.world.action.actions.TakeHoneyAction;
import net.errorcraft.itematic.world.action.actions.UseBucketAction;
import net.errorcraft.itematic.world.action.context.PositionTarget;
import net.errorcraft.itematic.world.action.sequence.handler.handlers.FirstToPassRequirements;
import net.errorcraft.itematic.world.action.sequence.handler.handlers.FirstToSucceed;
import net.errorcraft.itematic.world.action.sequence.handler.handlers.Passing;
import net.errorcraft.itematic.world.action.sequence.handler.handlers.Unchecked;
import net.errorcraft.itematic.world.item.ItemEvents;
import net.errorcraft.itematic.world.level.storage.loot.predicates.LocationCheckPredicates;
import net.minecraft.advancements.predicates.BlockPredicate;
import net.minecraft.advancements.predicates.LocationPredicate;
import net.minecraft.advancements.predicates.StatePropertiesPredicate;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.dispenser.DropItemDispenseBehavior;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.references.BlockItemIds;
import net.minecraft.references.ItemIds;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypeIds;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.world.level.block.Block;

import java.util.List;

public class ItematicDispenseBehaviors {
    public static final ResourceKey<List<DispenseBehavior>> BRUSH_ARMADILLO = createKey("brush_armadillo");
    public static final ResourceKey<List<DispenseBehavior>> CHARGE_RESPAWN_ANCHOR = createKey("charge_respawn_anchor");
    public static final ResourceKey<List<DispenseBehavior>> EQUIP_CHEST = createKey("equip_chest");
    public static final ResourceKey<List<DispenseBehavior>> EQUIP_ENTITY = createKey("equip_entity");
    public static final ResourceKey<List<DispenseBehavior>> EQUIP_ENTITY_HEAD = createKey("equip_entity_head");
    public static final ResourceKey<List<DispenseBehavior>> FILL_GLASS_BOTTLE = createKey("fill_glass_bottle");
    public static final ResourceKey<List<DispenseBehavior>> PLACE_BLOCK_FROM_ITEM = createKey("place_block_from_item");
    public static final ResourceKey<List<DispenseBehavior>> PLACE_CARVED_PUMPKIN = createKey("place_carved_pumpkin");
    public static final ResourceKey<List<DispenseBehavior>> SHEAR = createKey("shear");
    public static final ResourceKey<List<DispenseBehavior>> SHOOT_BOTTLE = createKey("shoot_bottle");
    public static final ResourceKey<List<DispenseBehavior>> SHOOT_CHARGE = createKey("shoot_charge");
    public static final ResourceKey<List<DispenseBehavior>> SHOOT_FIREWORK_ROCKET = createKey("shoot_firework_rocket");
    public static final ResourceKey<List<DispenseBehavior>> SHOOT_PROJECTILE = createKey("shoot_projectile");
    public static final ResourceKey<List<DispenseBehavior>> SPAWN_ENTITY_FROM_ITEM = createKey("spawn_entity_from_item");
    public static final ResourceKey<List<DispenseBehavior>> SPAWN_TNT = createKey("spawn_tnt");
    public static final ResourceKey<List<DispenseBehavior>> USE_BUCKET = createKey("use_bucket");
    public static final ResourceKey<List<DispenseBehavior>> USE_ITEM_ON_BLOCK = createKey("use_item_on_block");
    public static final ResourceKey<List<DispenseBehavior>> USE_ITEM_ON_BLOCK_OR_DISPENSE_ITEM = createKey("use_item_on_block_or_dispense_item");
    public static final ResourceKey<List<DispenseBehavior>> WAX_BLOCK = createKey("wax_block");

    private ItematicDispenseBehaviors() {}

    private static ResourceKey<List<DispenseBehavior>> createKey(String id) {
        return ResourceKey.create(Registries.DISPENSE_BEHAVIOR, Identifier.withDefaultNamespace(id));
    }

    public static void bootstrap(BootstrapContext<List<DispenseBehavior>> context) {
        HolderGetter<Block> blocks = context.lookup(Registries.BLOCK);
        HolderGetter<Item> items = context.lookup(Registries.ITEM);
        HolderGetter<SoundEvent> soundEvents = context.lookup(Registries.SOUND_EVENT);
        HolderGetter<EntityType<?>> entityTypes = context.lookup(Registries.ENTITY_TYPE);
        HolderGetter<ActionEntry> actions = context.lookup(ItematicRegistries.ACTION);

        context.register(
            BRUSH_ARMADILLO,
            List.of(
                ActionDispenseBehavior
                    .builder(
                        Passing.builder()
                            .add(BrushArmadilloAtPositionAction.of(PositionTarget.INTERACTED))
                            .add(DamageItemAction.of(16))
                    )
                    .build()
            )
        );
        context.register(
            CHARGE_RESPAWN_ANCHOR,
            List.of(
                ActionDispenseBehavior
                    .builder(
                        ActionEntry.of(
                            LocationCheckPredicates.builder(
                                PositionTarget.INTERACTED,
                                LocationPredicate.Builder.location()
                                    .setBlock(
                                        BlockPredicate.Builder.block()
                                            .of(
                                                blocks,
                                                blocks.getOrThrow(BlockItemIds.RESPAWN_ANCHOR.block()).value()
                                            )
                                    )
                            ),
                            Passing.builder()
                                .add(ChargeRespawnAnchorAction.of(PositionTarget.INTERACTED))
                                .add(DecrementItemAction.of(1))
                        )
                    )
                    .stopWhen(ActionDispenseBehavior.Stop.FAILED)
                    .build(),
                DropItemDispenseBehavior.INSTANCE
            )
        );
        context.register(
            EQUIP_CHEST,
            List.of(
                ActionDispenseBehavior
                    .builder(
                        Passing.builder()
                            .add(EquipHorseWithChestAtPositionAction.of(PositionTarget.INTERACTED))
                            .add(DecrementItemAction.of(1))
                    )
                    .build(),
                DropItemDispenseBehavior.INSTANCE
            )
        );
        context.register(
            EQUIP_ENTITY,
            List.of(
                ActionDispenseBehavior
                    .builder(
                        Passing.builder()
                            .add(EquipEntityAtPositionAction.of(PositionTarget.INTERACTED))
                            .add(DecrementItemAction.of(1))
                    )
                    .build(),
                DropItemDispenseBehavior.INSTANCE
            )
        );
        context.register(
            EQUIP_ENTITY_HEAD,
            List.of(
                ActionDispenseBehavior
                    .builder(
                        Passing.builder()
                            .add(EquipEntityAtPositionAction.of(PositionTarget.INTERACTED))
                            .add(DecrementItemAction.of(1))
                    )
                    .build()
            )
        );
        context.register(
            FILL_GLASS_BOTTLE,
            List.of(
                ActionDispenseBehavior
                    .builder(
                        FirstToPassRequirements.builder()
                            .add(
                                LocationCheckPredicates.builder(
                                    PositionTarget.INTERACTED,
                                    LocationPredicate.Builder.location()
                                        .setBlock(
                                            BlockPredicate.Builder.block()
                                                .setProperties(
                                                    StatePropertiesPredicate.Builder.properties()
                                                        .hasProperty(BeehiveBlock.HONEY_LEVEL, BeehiveBlock.MAX_HONEY_LEVELS)
                                                )
                                        )
                                ),
                                Unchecked.builder()
                                    .add(TakeHoneyAction.of(PositionTarget.INTERACTED))
                                    .add(ExchangeItemAction.of(items.getOrThrow(ItemIds.HONEY_BOTTLE)))
                            )
                            .add(InvokeItemEventAction.of(ItemEvents.USE_ON_BLOCK))
                    )
                    .build(),
                DropItemDispenseBehavior.INSTANCE
            )
        );
        context.register(
            PLACE_BLOCK_FROM_ITEM,
            List.of(
                ActionDispenseBehavior
                    .builder(PlaceBlockFromItemAction.of(PositionTarget.INTERACTED, true))
                    .build()
            )
        );
        context.register(
            PLACE_CARVED_PUMPKIN,
            List.of(
                ActionDispenseBehavior
                    .builder(
                        Passing.builder()
                            .add(
                                FirstToSucceed.builder()
                                    .add(PlaceCarvedPumpkinAction.of(PositionTarget.INTERACTED))
                                    .add(EquipEntityAtPositionAction.of(PositionTarget.INTERACTED))
                            )
                            .add(DecrementItemAction.of(1))
                    )
                    .build()
            )
        );
        context.register(
            SHEAR,
            List.of(
                ActionDispenseBehavior
                    .builder(
                        Passing.builder()
                            .add(ShearAtPositionAction.of(PositionTarget.INTERACTED))
                            .add(DamageItemAction.of(1))
                    )
                    .build()
            )
        );
        context.register(
            SHOOT_BOTTLE,
            List.of(
                ActionDispenseBehavior.builder(shootProjectile(1.1f * 1.25f, 6.0f * 0.5f))
                    .offset(ActionDispenseBehavior.Offset.of(0.7d, 0.0d, 0.1d, 0.0d))
                    .build(),
                DropItemDispenseBehavior.INSTANCE
            )
        );
        context.register(
            SHOOT_CHARGE,
            List.of(
                ActionDispenseBehavior.builder(shootProjectile(1.0f, 20.0f / 3.0f))
                    .build(),
                DropItemDispenseBehavior.INSTANCE
            )
        );
        context.register(
            SHOOT_FIREWORK_ROCKET,
            List.of(
                ActionDispenseBehavior.builder(shootProjectile(1.0f, 0.5f))
                    .offset(
                        ActionDispenseBehavior.Offset.ofDirectionalStep(
                            0.5d - EntityTypes.FIREWORK_ROCKET.getWidth() * 0.5d,
                            -EntityTypes.FIREWORK_ROCKET.getHeight() + 0.5d,
                            0.5d - EntityTypes.FIREWORK_ROCKET.getWidth() * 0.5d
                        )
                    )
                    .build(),
                DropItemDispenseBehavior.INSTANCE
            )
        );
        context.register(
            SHOOT_PROJECTILE,
            List.of(
                ActionDispenseBehavior.builder(shootProjectile(1.1f, 6.0f))
                    .offset(ActionDispenseBehavior.Offset.of(0.7d, 0.0d, 0.1d, 0.0d))
                    .build(),
                DropItemDispenseBehavior.INSTANCE
            )
        );
        context.register(
            SPAWN_ENTITY_FROM_ITEM,
            List.of(
                ActionDispenseBehavior
                    .builder(
                        Passing.builder()
                            .add(SpawnEntityFromItemAction.of(PositionTarget.INTERACTED))
                            .add(DecrementItemAction.of(1))
                    )
                    .build(),
                DropItemDispenseBehavior.INSTANCE
            )
        );
        context.register(
            SPAWN_TNT,
            List.of(
                ActionDispenseBehavior
                    .builder(
                        Passing.builder()
                            .add(
                                SpawnEntityAction.of(
                                    entityTypes.getOrThrow(EntityTypeIds.TNT),
                                    PositionTarget.INTERACTED
                                )
                            )
                            .add(DecrementItemAction.of(1))
                            .add(
                                PlaySoundAction.of(
                                    PositionTarget.INTERACTED,
                                    soundEvents.getOrThrow(SoundEventIds.TNT_PRIMED),
                                    SoundSource.BLOCKS
                                )
                            )
                    )
                    .build(),
                DropItemDispenseBehavior.INSTANCE
            )
        );
        context.register(
            USE_BUCKET,
            List.of(
                ActionDispenseBehavior.builder(UseBucketAction.of(PositionTarget.INTERACTED))
                    .build(),
                DropItemDispenseBehavior.INSTANCE
            )
        );
        context.register(
            USE_ITEM_ON_BLOCK,
            List.of(
                ActionDispenseBehavior.builder(InvokeItemEventAction.of(ItemEvents.USE_ON_BLOCK))
                    .build()
            )
        );
        context.register(
            USE_ITEM_ON_BLOCK_OR_DISPENSE_ITEM,
            List.of(
                ActionDispenseBehavior.builder(InvokeItemEventAction.of(ItemEvents.USE_ON_BLOCK))
                    .build(),
                DropItemDispenseBehavior.INSTANCE
            )
        );
        context.register(
            WAX_BLOCK,
            List.of(
                ActionDispenseBehavior
                    .builder(
                        Passing.builder()
                            .add(actions.getOrThrow(Actions.WAX_BLOCK))
                            .add(DecrementItemAction.of(1))
                    )
                    .build(),
                DropItemDispenseBehavior.INSTANCE
            )
        );
    }
    
    private static Passing.Builder shootProjectile(float power, float uncertainty) {
        return Passing.builder()
            .add(ShootProjectileFromItemAction.of(PositionTarget.INTERACTED, power, uncertainty))
            .add(DecrementItemAction.of(1));
    }
}
