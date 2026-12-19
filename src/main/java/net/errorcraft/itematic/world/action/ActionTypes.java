package net.errorcraft.itematic.world.action;

import com.mojang.serialization.MapCodec;
import net.errorcraft.itematic.world.action.actions.AddStatusEffectsAction;
import net.errorcraft.itematic.world.action.actions.ApplySuspiciousStewEffectsFromItemAction;
import net.errorcraft.itematic.world.action.actions.AttachLeashedEntitiesOnBlockAction;
import net.errorcraft.itematic.world.action.actions.BrushArmadilloAtPositionAction;
import net.errorcraft.itematic.world.action.actions.ChargeRespawnAnchorAction;
import net.errorcraft.itematic.world.action.actions.ClearStatusEffectsAction;
import net.errorcraft.itematic.world.action.actions.DamageItemAction;
import net.errorcraft.itematic.world.action.actions.DecrementItemAction;
import net.errorcraft.itematic.world.action.actions.DisplayParticleAction;
import net.errorcraft.itematic.world.action.actions.DropItemFromBlockAction;
import net.errorcraft.itematic.world.action.actions.DropLootAction;
import net.errorcraft.itematic.world.action.actions.EquipEntityAtPositionAction;
import net.errorcraft.itematic.world.action.actions.EquipHorseWithChestAtPositionAction;
import net.errorcraft.itematic.world.action.actions.ExchangeItemAction;
import net.errorcraft.itematic.world.action.actions.FertilizeAction;
import net.errorcraft.itematic.world.action.actions.IncrementStatAction;
import net.errorcraft.itematic.world.action.actions.InvokeGameEventAction;
import net.errorcraft.itematic.world.action.actions.InvokeItemEventAction;
import net.errorcraft.itematic.world.action.actions.LightEndPortalAction;
import net.errorcraft.itematic.world.action.actions.MarkBannerOnItemAction;
import net.errorcraft.itematic.world.action.actions.ModifyItemAction;
import net.errorcraft.itematic.world.action.actions.PlaceBlockAction;
import net.errorcraft.itematic.world.action.actions.PlaceBlockFromItemAction;
import net.errorcraft.itematic.world.action.actions.PlaceCarvedPumpkinAction;
import net.errorcraft.itematic.world.action.actions.PlaySoundAction;
import net.errorcraft.itematic.world.action.actions.PrimeTntAction;
import net.errorcraft.itematic.world.action.actions.RemoveStatusEffectsAction;
import net.errorcraft.itematic.world.action.actions.RunFunctionAction;
import net.errorcraft.itematic.world.action.actions.SequenceAction;
import net.errorcraft.itematic.world.action.actions.SetBlockStateAction;
import net.errorcraft.itematic.world.action.actions.SetEntityNameFromItemAction;
import net.errorcraft.itematic.world.action.actions.ShearAtPositionAction;
import net.errorcraft.itematic.world.action.actions.ShootProjectileFromItemAction;
import net.errorcraft.itematic.world.action.actions.SpawnEntityAction;
import net.errorcraft.itematic.world.action.actions.SpawnEntityFromItemAction;
import net.errorcraft.itematic.world.action.actions.SwingHandAction;
import net.errorcraft.itematic.world.action.actions.TakeHoneyAction;
import net.errorcraft.itematic.world.action.actions.TeleportAction;
import net.errorcraft.itematic.world.action.actions.TransformBlockStateAction;
import net.errorcraft.itematic.world.action.actions.TwirlPlayerAction;
import net.errorcraft.itematic.world.action.actions.UseBucketAction;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;

public class ActionTypes {
    private ActionTypes() {}

    public static void bootstrap(WritableRegistry<MapCodec<? extends Action<?>>> registry) {
        // Items
        Registry.register(registry, "damage_item", DamageItemAction.CODEC);
        Registry.register(registry, "decrement_item", DecrementItemAction.CODEC);
        Registry.register(registry, "drop_item_from_block", DropItemFromBlockAction.CODEC);
        Registry.register(registry, "drop_loot", DropLootAction.CODEC);
        Registry.register(registry, "exchange_item", ExchangeItemAction.CODEC);
        Registry.register(registry, "invoke_item_event", InvokeItemEventAction.CODEC);
        Registry.register(registry, "mark_banner_on_item", MarkBannerOnItemAction.CODEC);
        Registry.register(registry, "modify_item", ModifyItemAction.CODEC);

        // Players
        Registry.register(registry, "increment_stat", IncrementStatAction.CODEC);
        Registry.register(registry, "twirl_player", TwirlPlayerAction.CODEC);

        // Entities
        Registry.register(registry, "add_status_effects", AddStatusEffectsAction.CODEC);
        Registry.register(registry, "apply_suspicious_stew_effects_from_item", ApplySuspiciousStewEffectsFromItemAction.CODEC);
        Registry.register(registry, "attach_leashed_entities_on_block", AttachLeashedEntitiesOnBlockAction.CODEC);
        Registry.register(registry, "brush_armadillo_at_position", BrushArmadilloAtPositionAction.CODEC);
        Registry.register(registry, "clear_status_effects", ClearStatusEffectsAction.CODEC);
        Registry.register(registry, "equip_entity_at_position", EquipEntityAtPositionAction.CODEC);
        Registry.register(registry, "equip_horse_with_chest_at_position", EquipHorseWithChestAtPositionAction.CODEC);
        Registry.register(registry, "remove_status_effects", RemoveStatusEffectsAction.CODEC);
        Registry.register(registry, "set_entity_name_from_item", SetEntityNameFromItemAction.CODEC);
        Registry.register(registry, "shoot_projectile_from_item", ShootProjectileFromItemAction.CODEC);
        Registry.register(registry, "spawn_entity_from_item", SpawnEntityFromItemAction.CODEC);
        Registry.register(registry, "spawn_entity", SpawnEntityAction.CODEC);
        Registry.register(registry, "swing_hand", SwingHandAction.CODEC);
        Registry.register(registry, "teleport", TeleportAction.CODEC);

        // Blocks
        Registry.register(registry, "charge_respawn_anchor", ChargeRespawnAnchorAction.CODEC);
        Registry.register(registry, "fertilize", FertilizeAction.CODEC);
        Registry.register(registry, "light_end_portal", LightEndPortalAction.CODEC);
        Registry.register(registry, "place_block_from_item", PlaceBlockFromItemAction.CODEC);
        Registry.register(registry, "place_block", PlaceBlockAction.CODEC);
        Registry.register(registry, "place_carved_pumpkin", PlaceCarvedPumpkinAction.CODEC);
        Registry.register(registry, "prime_tnt", PrimeTntAction.CODEC);
        Registry.register(registry, "set_block_state", SetBlockStateAction.CODEC);
        Registry.register(registry, "take_honey", TakeHoneyAction.CODEC);
        Registry.register(registry, "transform_block_state", TransformBlockStateAction.CODEC);

        // World
        Registry.register(registry, "display_particle", DisplayParticleAction.CODEC);
        Registry.register(registry, "invoke_game_event", InvokeGameEventAction.CODEC);
        Registry.register(registry, "play_sound", PlaySoundAction.CODEC);
        Registry.register(registry, "shear_at_position", ShearAtPositionAction.CODEC);
        Registry.register(registry, "use_bucket", UseBucketAction.CODEC);

        // Miscellaneous
        Registry.register(registry, "run_function", RunFunctionAction.CODEC);
        Registry.register(registry, "sequence", SequenceAction.CODEC);
    }
}
