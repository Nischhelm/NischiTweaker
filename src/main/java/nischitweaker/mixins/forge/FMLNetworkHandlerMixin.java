package nischitweaker.mixins.forge;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraftforge.fml.common.network.internal.FMLNetworkHandler;
import net.minecraftforge.fml.relauncher.Side;
import nischitweaker.Tags;
import nischitweaker.features.ClientModDisconnectMessages;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Map;

// Runs on the server during the handshake, before registries are synced, so the client sees this message instead of failing on missing registry entries
@Mixin(FMLNetworkHandler.class)
public abstract class FMLNetworkHandlerMixin {

    @ModifyReturnValue(method = "checkModList(Ljava/util/Map;Lnet/minecraftforge/fml/relauncher/Side;)Ljava/lang/String;", at = @At("RETURN"), remap = false)
    private static String nischitweaker_clientModDisconnectMessage(String original, Map<String, String> listData, Side side) {
        if (side != Side.CLIENT) return original;
        String message = ClientModDisconnectMessages.getMessage(listData);
        if (message == null) return original;
        Tags.LOGGER.info("Rejecting client with disconnect message: {}", message);
        return message;
    }
}
