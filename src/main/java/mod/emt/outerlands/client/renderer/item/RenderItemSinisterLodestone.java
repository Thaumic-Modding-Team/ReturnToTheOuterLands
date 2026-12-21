package mod.emt.outerlands.client.renderer.item;

import mod.emt.outerlands.OuterLands;
import mod.emt.outerlands.client.ClientSinisterLodestoneData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.ModelManager;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.tileentity.TileEntityItemStackRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.client.model.pipeline.LightUtil;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.jetbrains.annotations.NotNull;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class RenderItemSinisterLodestone extends TileEntityItemStackRenderer {
    public static final ModelResourceLocation INACTIVE = new ModelResourceLocation(OuterLands.MOD_ID + ":sinister_lodestone_inactive", "inventory");
    public static final ModelResourceLocation ACTIVE = new ModelResourceLocation(OuterLands.MOD_ID + ":sinister_lodestone_active", "inventory");

    @Override
    public void renderByItem(@NotNull ItemStack stack) {
        Minecraft mc = Minecraft.getMinecraft();
        ModelManager manager = mc.getRenderItem().getItemModelMesher().getModelManager();
        IBakedModel base = manager.getModel(INACTIVE);
        float intensity = isPlayerStack(stack) ? ClientSinisterLodestoneData.getActivation(mc.player) : 0.0F;

        mc.getTextureManager().bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
        GlStateManager.pushMatrix();
        GlStateManager.translate(0.5F, 0.5F, 0.5F);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        mc.getRenderItem().renderItem(stack, base);

        if (intensity > 0.0F) {
            GlStateManager.translate(-0.5F, -0.5F, -0.5F);
            renderGlow(manager.getModel(ACTIVE), intensity);
        }

        GlStateManager.popMatrix();
    }

    // Prevents it from being active unless it's actually in your inventory
    private boolean isPlayerStack(ItemStack stack) {
        Minecraft mc = Minecraft.getMinecraft();

        if (mc.player == null) {
            return false;
        }

        for (int i = 0; i < mc.player.inventory.getSizeInventory(); ++i) {
            if (mc.player.inventory.getStackInSlot(i) == stack) {
                return true;
            }
        }

        return mc.player.inventory.getItemStack() == stack;
    }

    private void renderGlow(IBakedModel model, float intensity) {
        int factor = Math.min(255, Math.round(intensity * 1.5F * 255.0F));
        int color = 0xFF000000 | (factor << 16) | (factor << 8) | factor;
        float lightX = OpenGlHelper.lastBrightnessX;
        float lightY = OpenGlHelper.lastBrightnessY;

        GlStateManager.enableBlend();
        GlStateManager.disableLighting();
        GlStateManager.depthMask(false);
        GlStateManager.depthFunc(GL11.GL_LEQUAL);
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
        GlStateManager.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE);
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.getBuffer();
        buffer.begin(GL11.GL_QUADS, DefaultVertexFormats.ITEM);

        for (EnumFacing facing : EnumFacing.values()) {
            for (BakedQuad quad : model.getQuads(null, facing, 0L)) {
                LightUtil.renderQuadColor(buffer, quad, color);
            }
        }

        for (BakedQuad quad : model.getQuads(null, null, 0L)) {
            LightUtil.renderQuadColor(buffer, quad, color);
        }

        tessellator.draw();
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lightX, lightY);
        GlStateManager.enableLighting();
        GlStateManager.depthMask(true);
        GlStateManager.depthFunc(GL11.GL_LEQUAL);
        GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.disableBlend();
    }
}
