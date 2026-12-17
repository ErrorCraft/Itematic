package net.errorcraft.itematic.world.action;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.errorcraft.itematic.core.registries.ItematicBuiltInRegistries;
import net.errorcraft.itematic.util.ItematicCodecs;
import net.errorcraft.itematic.world.action.actions.SequenceAction;
import net.errorcraft.itematic.world.action.context.ActionContext;
import net.errorcraft.itematic.world.action.sequence.handler.SequenceHandler;
import net.errorcraft.itematic.world.action.sequence.handler.handlers.Unchecked;

import java.util.function.Function;

public interface Action<T extends Action<T>> {
    Codec<Action<?>> TYPED_CODEC = ItematicBuiltInRegistries.ACTION_TYPE.byNameCodec()
        .dispatch(Action::codec, Function.identity());
    Codec<Action<?>> CODEC = Codec.lazyInitialized(() -> ItematicCodecs.withAlternative(
        TYPED_CODEC,
        Unchecked.INLINE_CODEC,
        SequenceAction::new,
        Action::wrap
    ));

    MapCodec<T> codec();
    boolean execute(ActionContext context);

    private static Either<Action<?>, Unchecked> wrap(Action<?> action) {
        if (action instanceof SequenceAction(SequenceHandler<?> handler) && handler instanceof Unchecked unchecked) {
            return Either.right(unchecked);
        }

        return Either.left(action);
    }
}
