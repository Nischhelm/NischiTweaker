package nischitweaker.mixins.betterquesting;

import betterquesting.questing.QuestDatabase;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.nbt.NBTTagList;
import nischitweaker.features.QuestProgressByName;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(QuestDatabase.class)
public abstract class QuestDatabaseMixin {

    @ModifyReturnValue(method = "writeProgressToNBT", at = @At("RETURN"), remap = false)
    private NBTTagList nischitweaker_addQuestNames(NBTTagList progress) {
        QuestProgressByName.addNames((QuestDatabase) (Object) this, progress);
        return progress;
    }

    @WrapMethod(method = "readProgressFromNBT", remap = false)
    private void nischitweaker_matchQuestNames(NBTTagList progress, boolean merge, Operation<Void> original) {
        original.call(QuestProgressByName.remap((QuestDatabase) (Object) this, progress), merge);
    }
}
