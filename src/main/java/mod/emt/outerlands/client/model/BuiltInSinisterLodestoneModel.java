package mod.emt.outerlands.client.model;

import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraftforge.client.model.BakedModelWrapper;
import org.apache.commons.lang3.tuple.Pair;
import org.jetbrains.annotations.NotNull;

import javax.vecmath.Matrix4f;

public class BuiltInSinisterLodestoneModel extends BakedModelWrapper<IBakedModel> {
    public BuiltInSinisterLodestoneModel(IBakedModel originalModel) {
        super(originalModel);
    }

    @Override
    public boolean isBuiltInRenderer() {
        return true;
    }

    @Override
    public @NotNull Pair<? extends IBakedModel, Matrix4f> handlePerspective(ItemCameraTransforms.@NotNull TransformType cameraTransformType) {
        return Pair.of(this, originalModel.handlePerspective(cameraTransformType).getRight());
    }
}
