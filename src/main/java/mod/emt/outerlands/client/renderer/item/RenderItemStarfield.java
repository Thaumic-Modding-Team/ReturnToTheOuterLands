package mod.emt.outerlands.client.renderer.item;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.item.ItemStack;

import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import thecodex6824.thaumicaugmentation.api.block.property.IStarfieldGlassType.GlassType;
import thecodex6824.thaumicaugmentation.client.model.BuiltInRendererModel;
import thecodex6824.thaumicaugmentation.client.model.CachedBakedModel;
import thecodex6824.thaumicaugmentation.client.model.CachedBakedModelComplex;
import thecodex6824.thaumicaugmentation.client.renderer.item.RenderItemBlockStarfieldGlass;

@SideOnly(Side.CLIENT)
public class RenderItemStarfield extends RenderItemBlockStarfieldGlass {
    public RenderItemStarfield(Block block) {
        super();
        this.glassBlock = new CachedBakedModel<>(() -> Minecraft.getMinecraft().getBlockRendererDispatcher().getModelForState(block.getDefaultState()));
        this.glassItem = new CachedBakedModelComplex<>(stack -> {
            ItemStack modelStack = new ItemStack(block, 1, 0);
            IBakedModel model = Minecraft.getMinecraft().getRenderItem().getItemModelWithOverrides(modelStack, null, null);

            if (model instanceof BuiltInRendererModel.BakedModel) {
                return (BuiltInRendererModel.BakedModel) model;
            }

            throw new IllegalArgumentException("Invalid starfield item model");
        });
    }

    @Override
    public void renderByItem(ItemStack stack) {
        ItemStack renderStack = stack.copy();
        renderStack.setItemDamage(GlassType.GLASS_MIRROR.getMeta());
        super.renderByItem(renderStack);
    }
}