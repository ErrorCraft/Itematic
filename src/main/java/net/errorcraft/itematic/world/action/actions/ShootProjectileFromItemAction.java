package net.errorcraft.itematic.world.action.actions;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.errorcraft.itematic.world.action.Action;
import net.errorcraft.itematic.world.action.context.ActionContext;
import net.errorcraft.itematic.world.action.context.PositionTarget;
import net.errorcraft.itematic.world.item.component.ProjectileComponent;
import net.errorcraft.itematic.world.item.weapon.shooter.ChargedPowerRules;
import net.minecraft.util.ExtraCodecs;

public record ShootProjectileFromItemAction(PositionTarget position, float power, float uncertainty) implements Action<ShootProjectileFromItemAction> {
    public static final MapCodec<ShootProjectileFromItemAction> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        PositionTarget.CODEC.fieldOf("position").forGetter(ShootProjectileFromItemAction::position),
        ChargedPowerRules.Rule.POWER_CODEC.fieldOf("power").forGetter(ShootProjectileFromItemAction::power),
        ExtraCodecs.floatRange(0.0f, 128.0f).fieldOf("uncertainty").forGetter(ShootProjectileFromItemAction::uncertainty)
    ).apply(instance, ShootProjectileFromItemAction::new));

    public static ShootProjectileFromItemAction of(PositionTarget position, float power, float uncertainty) {
        return new ShootProjectileFromItemAction(position, power, uncertainty);
    }

    @Override
    public MapCodec<ShootProjectileFromItemAction> codec() {
        return CODEC;
    }

    @Override
    public boolean execute(ActionContext context) {
        return ProjectileComponent.spawn(context, this.position, 0.0f, this.power, this.uncertainty) != null;
    }
}
