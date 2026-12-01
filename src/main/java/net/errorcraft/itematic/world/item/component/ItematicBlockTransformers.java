package net.errorcraft.itematic.world.item.component;

import it.unimi.dsi.fastutil.ints.Int2ObjectFunction;
import net.errorcraft.itematic.references.SoundEventIds;
import net.errorcraft.itematic.world.level.levelgen.blockpredicates.MatchingPropertiesBlockPredicate;
import net.errorcraft.itematic.world.level.levelgen.feature.stateproviders.ApplyPropertiesProvider;
import net.minecraft.advancements.predicates.StatePropertiesPredicate;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.component.BlockTransformer;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.block.RespawnAnchorBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.RuleBasedStateProvider;

import java.util.List;

public class ItematicBlockTransformers {
    public static final ResourceKey<BlockTransformer> FILL_END_PORTAL_FRAME = createKey("fill_end_portal_frame");
    public static final ResourceKey<BlockTransformer> CHARGE_RESPAWN_ANCHOR = createKey("charge_respawn_anchor");

    private ItematicBlockTransformers() {}

    private static ResourceKey<BlockTransformer> createKey(String name) {
        return ResourceKey.create(Registries.BLOCK_TRANSFORMER, Identifier.withDefaultNamespace(name));
    }

    public static void bootstrap(BootstrapContext<BlockTransformer> context) {
        HolderGetter<SoundEvent> soundEvents = context.lookup(Registries.SOUND_EVENT);

        context.register(
            FILL_END_PORTAL_FRAME,
            new BlockTransformer(
                List.of(
                    BlockTransformer.BlockTransformData
                        .builder(
                            RuleBasedStateProvider.builder()
                                .ifTrueThenProvide(
                                    MatchingPropertiesBlockPredicate.of(
                                        StatePropertiesPredicate.Builder.properties()
                                            .hasProperty(BlockStateProperties.EYE, false)
                                    ),
                                    new ApplyPropertiesProvider(
                                        BlockItemStatePropertiesBuilder.create()
                                            .property(BlockStateProperties.EYE, true)
                                            .build()
                                    )
                                )
                                .build()
                        )
                        .consumeOnUse(true)
                        .itemDamagePerUse(0)
                        .sound(soundEvents.getOrThrow(SoundEventIds.END_PORTAL_FRAME_FILL))
                        .itematic$pushEntitiesUpwards()
                        .build()
                )
            )
        );
        context.register(
            CHARGE_RESPAWN_ANCHOR,
            new BlockTransformer(
                List.of(
                    BlockTransformer.BlockTransformData
                        .builder(
                            ruleBasedStateRange(
                                RespawnAnchorBlock.MIN_CHARGES,
                                RespawnAnchorBlock.MAX_CHARGES,
                                charge -> MatchingPropertiesBlockPredicate.of(
                                    StatePropertiesPredicate.Builder.properties()
                                        .hasProperty(RespawnAnchorBlock.CHARGE, charge)
                                ),
                                charge -> new ApplyPropertiesProvider(
                                    BlockItemStatePropertiesBuilder.create()
                                        .property(RespawnAnchorBlock.CHARGE, charge + 1)
                                        .build()
                                )
                            ).build()
                        )
                        .consumeOnUse(false)
                        .itemDamagePerUse(1)
                        .sound(soundEvents.getOrThrow(SoundEventIds.RESPAWN_ANCHOR_CHARGE))
                        .build()
                )
            )
        );
    }

    private static RuleBasedStateProvider.Builder ruleBasedStateRange(int minInclusive, int maxExclusive, Int2ObjectFunction<BlockPredicate> predicate, Int2ObjectFunction<BlockStateProvider> provider) {
        RuleBasedStateProvider.Builder builder = RuleBasedStateProvider.builder();
        for (int i = minInclusive; i < maxExclusive; i++) {
            builder.ifTrueThenProvide(
                predicate.apply(i),
                provider.apply(i)
            );
        }

        return builder;
    }
}
