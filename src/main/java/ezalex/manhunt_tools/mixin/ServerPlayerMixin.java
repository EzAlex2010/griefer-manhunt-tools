package ezalex.manhunt_tools.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ezalex.manhunt_tools.Compass;
import ezalex.manhunt_tools.ConfigManager;
import ezalex.manhunt_tools.TeamManager;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRules;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.minecraft.util.Prediction;
import net.minecraft.world.damagesource.DamageSource;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayer.class)
public class ServerPlayerMixin {
    private static boolean manhunt$isManhuntItem(ItemStack stack) {
        if (stack.isEmpty()) return false;
        if (Compass.isTrackingCompass(stack)) return true;
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data != null && data.copyTag().getBooleanOr("from_griefer_manhunt_tools", false);
    }

    @Inject(
            method = "drop(Lnet/minecraft/world/item/ItemStack;ZLnet/minecraft/util/Prediction;)Lnet/minecraft/world/entity/item/ItemEntity;",
            at = @At("HEAD"),
            cancellable = true
    )
    private void preventTrackerCompassDrop(ItemStack stack, boolean thrownFromHand, Prediction prediction,
                                           CallbackInfoReturnable<@Nullable ItemEntity> cir) {
        if (manhunt$isManhuntItem(stack)) {
            cir.setReturnValue(null);
        }
    }

    @Inject(method = "die", at = @At("HEAD"))
    private void manhunt$removeCompassOnDeath(DamageSource source, CallbackInfo ci) {
        ServerPlayer self = (ServerPlayer) (Object) this;
        var inv = self.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            if (manhunt$isManhuntItem(inv.getItem(i))) {
                inv.setItem(i, ItemStack.EMPTY);
            }
        }
    }

    @WrapOperation(
            method = "restoreFrom",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/gamerules/GameRules;get(Lnet/minecraft/world/level/gamerules/GameRule;)Ljava/lang/Object;"
            )
    )
    private Object manhunt$keepInventoryOnRespawn(GameRules gameRules, GameRule<?> rule, Operation<Object> original) {
        if (rule == GameRules.KEEP_INVENTORY) {
            ServerPlayer self = (ServerPlayer) (Object) this;
            return ConfigManager.getKeepInventoryOverride(self.getUUID());
        }
        return original.call(gameRules, rule);
    }
}
