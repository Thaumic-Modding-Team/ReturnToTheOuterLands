package mod.emt.outerlands.client.model;

import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import thecodex6824.thaumicaugmentation.client.model.BuiltInRendererModel;

@SideOnly(Side.CLIENT)
public class BuiltInStarfieldModel extends BuiltInRendererModel.BakedModel {
    public BuiltInStarfieldModel(IBakedModel model) {
        super(model);
    }
}