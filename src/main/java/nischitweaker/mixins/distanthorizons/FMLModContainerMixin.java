package nischitweaker.mixins.distanthorizons;

import com.google.common.eventbus.EventBus;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.FMLModContainer;
import net.minecraftforge.fml.common.LoadController;
import net.minecraftforge.fml.common.ModContainer;
import nischitweaker.Tags;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

// DHs own mixins are kept from loading in DistantHorizonsMixinConnectorTransformer
@Mixin(FMLModContainer.class)
public abstract class FMLModContainerMixin {
    @Shadow(remap = false) public abstract String getModId();

    // Forge sets mods that return false here to ModState.DISABLED, so Loader.isModLoaded is false for them
    @WrapMethod(method = "registerBus", remap = false)
    private boolean nischitweaker_disableDistantHorizons(EventBus bus, LoadController controller, Operation<Boolean> original) {
        if (!"distanthorizons".equals(this.getModId())) return original.call(bus, controller);
        Tags.LOGGER.info("Disabling Distant Horizons");
        // Forge only does this for enabled mods, DistantHorizonsButton uses DHs texture
        FMLCommonHandler.instance().addModToResourcePack((ModContainer) this);
        return false;
    }
}
