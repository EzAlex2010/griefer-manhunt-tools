package ezalex.manhunt_tools.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ezalex.manhunt_tools.ConfigManager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Player.class)
public class PlayerMixin {
    @WrapOperation(
            method = "dropEquipment",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/gamerules/GameRules;get(Lnet/minecraft/world/level/gamerules/GameRule;)Ljava/lang/Object;"
            )
    )
    private Object manhunt$keepInventoryOnDeath(GameRules gameRules, GameRule<?> rule, Operation<Object> original) {
        if (rule == GameRules.KEEP_INVENTORY) {
            Player self = (Player) (Object) this;
            return ConfigManager.getKeepInventoryOverride(self.getUUID());
        }
        return original.call(gameRules, rule);
    }
    @WrapOperation(
            method = "getBaseExperienceReward",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/gamerules/GameRules;get(Lnet/minecraft/world/level/gamerules/GameRule;)Ljava/lang/Object;"
            )
    )
    private Object manhunt$keepInventoryXp(GameRules gameRules, GameRule<?> rule, Operation<Object> original) {
        if (rule == GameRules.KEEP_INVENTORY) {
            Player self = (Player) (Object) this;
            return ConfigManager.getKeepInventoryOverride(self.getUUID());
        }
        return original.call(gameRules, rule);
    }
}