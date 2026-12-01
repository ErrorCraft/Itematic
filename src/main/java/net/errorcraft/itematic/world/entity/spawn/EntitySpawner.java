package net.errorcraft.itematic.world.entity.spawn;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.errorcraft.itematic.mixin.world.entity.EntityAccessor;
import net.errorcraft.itematic.util.context.ItematicContextKeys;
import net.errorcraft.itematic.world.action.context.ActionContext;
import net.errorcraft.itematic.world.entity.EntitySpawnCallback;
import net.errorcraft.itematic.world.entity.spawn.rule.EntitySpawnRuleSet;
import net.errorcraft.itematic.world.item.ItemEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.PatchedDataComponentMap;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.codec.RegistryCodecs;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import org.jspecify.annotations.Nullable;

import java.util.Objects;
import java.util.Optional;

public record EntitySpawner(Holder<EntityType<?>> entity, Optional<Holder<EntitySpawnRuleSet>> spawnRules, DataComponentPatch components, Optional<Holder<SoundEvent>> spawnSound, boolean allowItemData) {
    public static final Codec<EntitySpawner> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        RegistryCodecs.holder(Registries.ENTITY_TYPE).fieldOf("entity").forGetter(EntitySpawner::entity),
        EntitySpawnRuleSet.CODEC.optionalFieldOf("spawn_rules").forGetter(EntitySpawner::spawnRules),
        DataComponentPatch.CODEC.optionalFieldOf("components", DataComponentPatch.EMPTY).forGetter(EntitySpawner::components),
        SoundEvent.CODEC.optionalFieldOf("spawn_sound").forGetter(EntitySpawner::spawnSound),
        Codec.BOOL.optionalFieldOf("allow_item_data", false).forGetter(EntitySpawner::allowItemData)
    ).apply(instance, EntitySpawner::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, EntitySpawner> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.holderRegistry(Registries.ENTITY_TYPE), EntitySpawner::entity,
        EntitySpawnRuleSet.STREAM_CODEC.apply(ByteBufCodecs::optional), EntitySpawner::spawnRules,
        DataComponentPatch.STREAM_CODEC, EntitySpawner::components,
        SoundEvent.STREAM_CODEC.apply(ByteBufCodecs::optional), EntitySpawner::spawnSound,
        ByteBufCodecs.BOOL, EntitySpawner::allowItemData,
        EntitySpawner::new
    );

    public static EntitySpawner of(Holder<EntityType<?>> entity) {
        return EntitySpawner.builder(entity).build();
    }

    public static Builder builder(Holder<EntityType<?>> entity) {
        return new Builder(entity);
    }

    public EntityType<?> entityType(ItemInstance item) {
        if (!this.allowItemData) {
            return this.entity.value();
        }

        TypedEntityData<EntityType<?>> entityData = item.get(DataComponents.ENTITY_DATA);
        if (entityData != null) {
            return entityData.type();
        }

        return this.entity.value();
    }

    @Nullable
    public Entity spawn(ActionContext context, Vec3 initialPos, @Nullable Vec3 interactedPosition, EntitySpawnReason spawnReason, @Nullable EntitySpawnCallback spawnCallback, boolean movedUp) {
        EntitySpawnContext spawnContext = this.createSpawnContext(context, initialPos, interactedPosition, movedUp);
        if (spawnContext == null) {
            return null;
        }

        ActionContext spawnActionContext = context.extend()
            .add(ItematicContextKeys.INTERACTED_POSITION, initialPos)
            .build();
        if (!this.applyRules(spawnActionContext, spawnContext)) {
            return null;
        }

        return this.spawn(spawnContext, spawnActionContext, spawnReason, spawnCallback, movedUp);
    }

    @Nullable
    private EntitySpawnContext createSpawnContext(ActionContext context, Vec3 initialPos, @Nullable Vec3 interactedPosition, boolean movedUp) {
        if (!(context.level() instanceof ServerLevel level)) {
            return null;
        }

        EntityType<?> type = this.entityType(context.getOrDefault(LootContextParams.TOOL, ItemStack.EMPTY));
        if (!type.isAllowedInPeaceful() && level.getDifficulty() == Difficulty.PEACEFUL) {
            return null;
        }

        double verticalOffset = verticalOffset(context.level(), initialPos, movedUp);
        return new EntitySpawnContext(
            level,
            type,
            context.get(LootContextParams.THIS_ENTITY),
            initialPos.add(0.0d, verticalOffset, 0.0d),
            interactedPosition,
            context.get(ItematicContextKeys.SIDE)
        );
    }

    private static double verticalOffset(Level level, Vec3 spawnPosition, boolean movedUp) {
        AABB boxAroundPosition = new AABB(
            spawnPosition.add(-0.5d, 0.0d, -0.5d),
            spawnPosition.add(0.5d, 1.0d, 0.5d)
        );
        AABB boxForCollisions = movedUp
            ? boxAroundPosition.expandTowards(0.0d, -1.0d, 0.0d)
            : boxAroundPosition;
        return 1.0d + Shapes.collide(
            Direction.Axis.Y,
            boxAroundPosition.move(0.0d, 1.0d, 0.0d),
            level.getCollisions(null, boxForCollisions),
            movedUp ? -2.0d : -1.0d
        );
    }

    private boolean applyRules(ActionContext spawnActionContext, EntitySpawnContext spawnContext) {
        LootContext predicateContext = Objects.requireNonNull(spawnActionContext.lootContext());
        return this.spawnRules.map(Holder::value)
            .map(entitySpawnRuleSet -> entitySpawnRuleSet.applyRules(predicateContext, spawnContext))
            .orElse(true);
    }

    @Nullable
    private Entity spawn(EntitySpawnContext spawnContext, ActionContext spawnActionContext, EntitySpawnReason spawnReason, @Nullable EntitySpawnCallback spawnCallback, boolean movedUp) {
        Entity entity = this.createEntity(spawnContext, spawnActionContext, spawnReason, spawnCallback, movedUp);
        if (entity == null) {
            return null;
        }

        ServerLevel level = spawnContext.level();
        level.addFreshEntityWithPassengers(entity);
        ActionContext spawnedActionContext = spawnActionContext.extend()
            .add(ItematicContextKeys.SPAWNED_ENTITY, entity)
            .add(ItematicContextKeys.SPAWNED_POSITION, entity.position())
            .build();
        this.spawned(entity, level, spawnedActionContext);
        return entity;
    }

    @Nullable
    private Entity createEntity(EntitySpawnContext spawnContext, ActionContext spawnActionContext, EntitySpawnReason spawnReason, @Nullable EntitySpawnCallback spawnCallback, boolean movedUp) {
        Entity entity = spawnContext.entityType().itematic$create(
            spawnActionContext,
            spawnReason,
            BlockPos.containing(spawnContext.spawnPosition()),
            EntitySpawnCallback.combine(
                this::applyComponents,
                spawnCallback
            ),
            this.allowItemData,
            movedUp
        );
        if (entity == null) {
            return null;
        }

        Vec3 spawnPosition = spawnContext.spawnPosition();
        entity.snapTo(
            spawnPosition,
            spawnContext.yaw(),
            0.0f
        );
        return entity;
    }

    private void spawned(Entity entity, Level level, ActionContext spawnedContext) {
        this.spawnSound.ifPresent(spawnSound -> level.itematic$playSound(
            null,
            entity.position(),
            spawnSound.value(),
            SoundSource.BLOCKS,
            0.75f,
            0.8f
        ));
        level.gameEvent(
            spawnedContext.get(LootContextParams.THIS_ENTITY),
            GameEvent.ENTITY_PLACE,
            entity.position()
        );
        spawnedContext.getOrDefault(LootContextParams.TOOL, ItemStack.EMPTY)
            .itematic$invokeEvent(ItemEvents.SPAWN_ENTITY, spawnedContext);
    }

    private void applyComponents(Entity entity, ItemStack stack) {
        ((EntityAccessor) entity).itematic$applyImplicitComponents(
            PatchedDataComponentMap.fromPatch(DataComponentMap.EMPTY, this.components)
        );
    }

    public static class Builder {
        private final Holder<EntityType<?>> entity;
        @Nullable
        private Holder<EntitySpawnRuleSet> spawnRules;
        private DataComponentPatch components = DataComponentPatch.EMPTY;
        @Nullable
        private Holder<SoundEvent> spawnSound;
        private boolean allowItemData;

        private Builder(Holder<EntityType<?>> entity) {
            this.entity = entity;
        }

        public EntitySpawner build() {
            return new EntitySpawner(
                this.entity,
                Optional.ofNullable(this.spawnRules),
                this.components,
                Optional.ofNullable(this.spawnSound),
                this.allowItemData
            );
        }

        public Builder spawnRules(Holder<EntitySpawnRuleSet> spawnRules) {
            this.spawnRules = spawnRules;
            return this;
        }

        public Builder components(DataComponentPatch components) {
            this.components = components;
            return this;
        }

        public Builder spawnSound(Holder<SoundEvent> spawnSound) {
            this.spawnSound = spawnSound;
            return this;
        }

        public Builder allowItemData() {
            this.allowItemData = true;
            return this;
        }
    }
}
