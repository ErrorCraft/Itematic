package net.errorcraft.itematic.mixin.world;

import net.errorcraft.itematic.access.world.InteractionResultAccess;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import java.util.function.Consumer;

public interface InteractionResultExtender {
    @Mixin(InteractionResult.Fail.class)
    class FailExtender implements InteractionResultAccess {
        @Override
        public InteractionResult itematic$merge(InteractionResult that) {
            return that.consumesAction()
                ? that
                : (InteractionResult)(Object) this;
        }
    }

    @Mixin(InteractionResult.Pass.class)
    class PassExtender implements InteractionResultAccess {
        @Override
        public InteractionResult itematic$merge(InteractionResult that) {
            return that;
        }
    }

    @Mixin(InteractionResult.TryEmptyHandInteraction.class)
    class TryEmptyHandInteractionExtender implements InteractionResultAccess {
        @Override
        public InteractionResult itematic$merge(InteractionResult that) {
            return that == InteractionResult.PASS
                ? (InteractionResult)(Object) this
                : that;
        }
    }

    @Mixin(InteractionResult.Success.class)
    class SuccessExtender implements InteractionResultAccess {
        @Shadow
        @Final
        private InteractionResult.SwingSource swingSource;

        @Shadow
        @Final
        private InteractionResult.ItemContext itemContext;

        @Override
        public InteractionResult itematic$exchanged(Consumer<ItemStack> stackExchanger) {
            ItemStack transformedStack = this.itemContext.heldItemTransformedTo();
            if (transformedStack != null) {
                stackExchanger.accept(transformedStack);
            }

            return new InteractionResult.Success(this.swingSource, InteractionResult.ItemContext.DEFAULT);
        }

        // todo: the others
        //  - Fail -> this (throw IllegalOperationException?)
        //  - Pass -> that
        //  - TryEmptyHandInteraction -> this
        @Override
        public InteractionResult itematic$merge(InteractionResult that) {
            return (InteractionResult)(Object) this;

//            if (that == InteractionResult.FAIL) {
//                return that;
//            }
//
//            if (!(that instanceof InteractionResult.Success thatSuccess)) {
//                return (InteractionResult)(Object) this;
//            }
//
//            return that;

//            return switch (this.swingSource) {
//                case NONE -> that;
//                case PREDICTED -> (InteractionResult)(Object) this;
//                case SERVER_ONLY -> thatSuccess.swingSource() == InteractionResult.SwingSource.PREDICTED
//                    ? that
//                    : (InteractionResult)(Object) this;
//            };
        }
    }
}
