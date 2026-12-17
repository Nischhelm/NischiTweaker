package nischitweaker.mixins.aquaacrobatics;

import com.fuzs.aquaacrobatics.client.entity.IPlayerSPSwimming;
import fermiumbooter.annotations.MixinConfig;
import host.leak.togglesneak.ModMovementInput;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.init.MobEffects;
import nischitweaker.Tags;
import nischitweaker.config.folders.AquaAcrobaticsConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityPlayerSP.class)
@MixinConfig.ConfigToggle(file = Tags.MODID, category = AquaAcrobaticsConfig.DIR, defaultEnabled = true,
        name = AquaAcrobaticsConfig.TOGGLE_SPRINT_FIX
)
public abstract class EntityPlayerSPMixin_ToggleSprint {

    // Aqua Acrobatics replaces the vanilla sprint handling and only starts sprinting while the sprint key is held,
    // so toggled sprint is started here with the same conditions, before the player moves
    @Inject(
            method = "onLivingUpdate",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/entity/AbstractClientPlayer;onLivingUpdate()V")
    )
    private void nischitweaker_applyToggledSprint(CallbackInfo ci) {
        EntityPlayerSP player = (EntityPlayerSP) (Object) this;
        if (player.isSprinting()) return;
        if (!(player.movementInput instanceof ModMovementInput) || !((ModMovementInput) player.movementInput).sprint) return;

        IPlayerSPSwimming swimming = (IPlayerSPSwimming) player;
        boolean isSaturated = player.getFoodStats().getFoodLevel() > 6 || player.capabilities.allowFlying;
        if ((!player.isInWater() || swimming.canSwim())
                && swimming.isUsingSwimmingAnimation()
                && isSaturated
                && !player.isHandActive()
                && !player.isPotionActive(MobEffects.BLINDNESS)
                && !player.collidedHorizontally) {
            player.setSprinting(true);
        }
    }
}
