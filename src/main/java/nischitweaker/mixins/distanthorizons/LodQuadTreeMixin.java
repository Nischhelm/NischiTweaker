package nischitweaker.mixins.distanthorizons;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.seibel.distanthorizons.core.file.fullDatafile.V2.FullDataSourceProviderV2;
import com.seibel.distanthorizons.core.pos.DhSectionPos;
import com.seibel.distanthorizons.core.pos.blockPos.DhBlockPos2D;
import com.seibel.distanthorizons.core.render.QuadTree.LodQuadTree;
import com.seibel.distanthorizons.core.render.QuadTree.LodRenderSection;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Set;
import java.util.function.Consumer;

/**
 * DH only drops pending generation once a whole root node leaves the tree, which is 2-4x the render distance away
 */
@Mixin(LodQuadTree.class)
public abstract class LodQuadTreeMixin {
    @Shadow(remap = false) @Final private FullDataSourceProviderV2 fullDataSourceProvider;
    @Shadow(remap = false) @Final private Set<Long> missingGenerationPosSet;
    @Shadow(remap = false) @Final private Set<Long> queuedGenerationPosSet;

    @WrapOperation(
            method = "updateAllRenderSections",
            at = @At(value = "INVOKE", target = "Lcom/seibel/distanthorizons/core/render/QuadTree/LodQuadTree;setCenterBlockPos(Lcom/seibel/distanthorizons/core/pos/blockPos/DhBlockPos2D;Ljava/util/function/Consumer;Ljava/util/function/Consumer;)V"),
            remap = false
    )
    private void nischitweaker_dropOutOfRangeGeneration(LodQuadTree tree, DhBlockPos2D playerPos, Consumer<LodRenderSection> onRemoved, Consumer<LodRenderSection> onOutOfBounds, Operation<Void> original) {
        DhBlockPos2D oldCenter = tree.getCenterBlockPos();
        original.call(tree, playerPos, onRemoved, (Consumer<LodRenderSection>) section -> {
            onOutOfBounds.accept(section);
            // makes the section look for missing positions again when it comes back into range
            if (section != null) section.queuedMissingSectionsForRetrieval = false;
        });
        // the center only changes every few chunks
        if (tree.getCenterBlockPos() == oldCenter) return;

        // cancelled requests get added back to the missing positions, so those have to be cleared last
        this.fullDataSourceProvider.removeRetrievalRequestIf(pos -> this.queuedGenerationPosSet.contains(pos) && nischitweaker$isUnneeded(tree, pos));
        this.missingGenerationPosSet.removeIf(pos -> nischitweaker$isUnneeded(tree, pos));
    }

    // Big sections can be partially in range. They only look for missing positions once, so all of theirs have to stay
    @Unique
    private static boolean nischitweaker$isUnneeded(LodQuadTree tree, long pos) {
        if (tree.isSectionPosInBounds(pos)) return false;
        for (long parent = pos; DhSectionPos.getDetailLevel(parent) < tree.treeRootDetailLevel; ) {
            parent = DhSectionPos.getParentPos(parent);
            LodRenderSection section = tree.tryGetValue(parent);
            if (section != null && section.queuedMissingSectionsForRetrieval) return false;
        }
        return true;
    }
}
