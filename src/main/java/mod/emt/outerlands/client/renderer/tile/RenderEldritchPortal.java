package mod.emt.outerlands.client.renderer.tile;

import mod.emt.outerlands.tiles.TileEldritchPortal;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ActiveRenderInfo;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager.DestFactor;
import net.minecraft.client.renderer.GlStateManager.SourceFactor;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.jetbrains.annotations.NotNull;
import org.lwjgl.opengl.GL11;
import thaumcraft.common.lib.utils.EntityUtils;
import thecodex6824.thaumicaugmentation.client.renderer.texture.TATextures;

@SideOnly(Side.CLIENT)
public class RenderEldritchPortal extends TileEntitySpecialRenderer<TileEldritchPortal> {
    @Override
    public void render(@NotNull TileEldritchPortal tile, double x, double y, double z, float partialTicks, int destroyStage, float alpha) {
        Minecraft mc = Minecraft.getMinecraft();
        Entity viewer = mc.getRenderViewEntity();

        if (viewer == null) {
            viewer = mc.player;
        }

        if (viewer == null || tile.getWorld() == null) {
            return;
        }

        float ticks = tile.getPrevOpenTicks() + (tile.getOpenTicks() - tile.getPrevOpenTicks()) * partialTicks;
        ticks = MathHelper.clamp(ticks, 0.0F, 30.0F);
        boolean hasRevealer = EntityUtils.hasRevealer(viewer);

        if (!tile.isOpen() && ticks <= 0.0F && !hasRevealer) {
            return;
        }

        float progressX = Math.min(ticks / 5.0F, 1.0F);
        float progressY = Math.min(ticks / 30.0F, 1.0F);
        float scaleX = 0.075F + progressX;
        float scaleY = 0.1F + progressY;
        float opacity = hasRevealer ? 1.0F : MathHelper.clamp(ticks / 5.0F, 0.0F, 1.0F);
        long time = System.nanoTime() / 50000000L;
        int frame = (int) (time & 15L);
        float minU = frame / 16.0F;
        float maxU = minU + 0.0625F;
        float arX = ActiveRenderInfo.getRotationX();
        float arZ = ActiveRenderInfo.getRotationZ();
        float arYZ = ActiveRenderInfo.getRotationYZ();
        float arXY = ActiveRenderInfo.getRotationXY();
        float arXZ = ActiveRenderInfo.getRotationXZ();
        double px = x + 0.5D;
        double py = y + 0.5D;
        double pz = z + 0.5D;

        bindTexture(TATextures.ELDRITCH_PORTAL);
        GlStateManager.pushMatrix();
        GlStateManager.disableLighting();
        GlStateManager.depthMask(false);
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA);
        GlStateManager.color(1.0F, 1.0F, 1.0F, opacity);

        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.getBuffer();

        buffer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX);
        buffer.pos(px + (-arX - arYZ) * scaleX, py - arXZ * scaleY, pz + (-arZ - arXY) * scaleX).tex(minU, 1.0D).endVertex();
        buffer.pos(px + (-arX + arYZ) * scaleX, py + arXZ * scaleY, pz + (-arZ + arXY) * scaleX).tex(maxU, 1.0D).endVertex();
        buffer.pos(px + (arX + arYZ) * scaleX, py + arXZ * scaleY, pz + (arZ + arXY) * scaleX).tex(maxU, 0.0D).endVertex();
        buffer.pos(px + (arX - arYZ) * scaleX, py - arXZ * scaleY, pz + (arZ - arXY) * scaleX).tex(minU, 0.0D).endVertex();
        tessellator.draw();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.disableBlend();
        GlStateManager.depthMask(true);
        GlStateManager.enableLighting();
        GlStateManager.popMatrix();
    }
}
