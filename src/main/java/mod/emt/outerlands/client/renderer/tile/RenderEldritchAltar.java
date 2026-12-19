package mod.emt.outerlands.client.renderer.tile;

import mod.emt.outerlands.registry.ModItemsOL;
import mod.emt.outerlands.tiles.TileEldritchAltar;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.item.ItemStack;

import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.jetbrains.annotations.NotNull;

@SideOnly(Side.CLIENT)
public class RenderEldritchAltar extends TileEntitySpecialRenderer<TileEldritchAltar> {
    private final ItemStack eye = new ItemStack(ModItemsOL.ELDRITCH_EYE);

    @Override
    public void render(@NotNull TileEldritchAltar tile, double x, double y, double z, float partialTicks, int destroyStage, float alpha) {
        if (tile.getEyes() <= 0) {
            return;
        }

        bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
        GlStateManager.pushMatrix();
        GlStateManager.translate(x + 0.5D, y, z + 0.5D);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);

        for (int a = 0; a < tile.getEyes(); a++) {
            GlStateManager.pushMatrix();
            GlStateManager.rotate(a * 90.0F, 0, 1, 0);
            GlStateManager.translate(0.353509F, 0.522808F, 0.0F);
            GlStateManager.rotate(90.0F, 0, 1, 0);
            GlStateManager.rotate(17.354F, -1, 0, 0);
            GlStateManager.scale(0.528572F, 0.528572F, 0.528572F);
            Minecraft.getMinecraft().getRenderItem().renderItem(eye, ItemCameraTransforms.TransformType.NONE);
            GlStateManager.popMatrix();
        }

        GlStateManager.popMatrix();
    }
}