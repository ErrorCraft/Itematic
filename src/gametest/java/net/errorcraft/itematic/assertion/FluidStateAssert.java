package net.errorcraft.itematic.assertion;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;

public class FluidStateAssert {
    private final GameTestHelper helper;
    private final FluidState state;

    FluidStateAssert(GameTestHelper helper, FluidState state) {
        this.helper = helper;
        this.state = Assert.isNotNull(this.helper, state, "fluid state");
    }

    public FluidStateAssert is(ResourceKey<Fluid> fluid) {
        if (this.state.is(fluid)) {
            return this;
        }

        throw this.helper.assertionException(
            "test.error.expected_type",
            "fluid",
            fluid,
            this.state.typeHolder().getRegisteredName()
        );
    }

    public FluidStateAssert is(TagKey<Fluid> tag) {
        if (this.state.is(tag)) {
            return this;
        }

        throw this.helper.assertionException(
            "test.error.expected_tag",
            "fluid",
            tag.location()
        );
    }
}
