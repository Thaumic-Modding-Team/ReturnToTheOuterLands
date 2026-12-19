package mod.emt.outerlands.client.fx;

import mod.emt.outerlands.OuterLands;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@SideOnly(Side.CLIENT)
public class FXEldritchLightning extends Particle {
    private static final ResourceLocation GLOW = new ResourceLocation(OuterLands.MOD_ID, "textures/misc/p_large.png");
    private static final ResourceLocation CORE = new ResourceLocation(OuterLands.MOD_ID, "textures/misc/p_small.png");
    private static final ResourceLocation PARTICLE_TEXTURES = new ResourceLocation("minecraft", "textures/particle/particles.png");

    private final Random random;
    private final double length;
    private final int travelTime;

    private List<Segment> segments = new ArrayList<>();
    private int segmentCount = 1;

    public FXEldritchLightning(World world, double x, double y, double z, double tx, double ty, double tz) {
        super(world, x, y, z, 0, 0, 0);
        motionX = motionY = motionZ = 0;
        random = new Random(world.rand.nextLong());
        Vec3d start = Vec3d.ZERO;
        Vec3d end = new Vec3d(tx - x, ty - y, tz - z);
        length = end.length();
        travelTime = Math.max(1, (int) (length * 3.0));
        random.nextInt(3);
        particleMaxAge = 5 + random.nextInt(10);
        particleAge = -travelTime;
        segments.add(new Segment(start, end, 1.0F, 0));
        generateFractal();
        calculateJoins();
        segments.sort((a, b) -> Float.compare(b.light, a.light));
    }

    private void generateFractal() {
        fractal(8, 0.7F, 45);
        fractal(12, 0.5F, 50);
        fractal(17, 0.5F, 55);
        fractal(23, 0.5F, 60);
        fractal(30, 0.0F, 0);
        fractal(34, 0.0F, 0);
        fractal(40, 0.0F, 0);
    }

    private void fractal(int divisor, float chance, float angle) {
        List<Segment> old = segments;
        segments = new ArrayList<>();
        double amount = length * 4.0F / divisor;

        for (Segment segment : old) {
            Vec3d diff = segment.end.subtract(segment.start);
            Vec3d offset = rotate(perpendicular(diff), diff, random.nextFloat() * 360.0).scale((random.nextFloat() - 0.5F) * amount);
            Vec3d middle = segment.start.add(diff.scale(0.5)).add(offset);
            Segment first = new Segment(segment.start, middle, segment.light, segment.index * 2);
            Segment second = new Segment(middle, segment.end, segment.light, segment.index * 2 + 1);

            first.prev = segment.prev;
            first.next = second;
            second.prev = first;
            second.next = segment.next;

            if (segment.prev != null) {
                segment.prev.next = first;
            }

            if (segment.next != null) {
                segment.next.prev = second;
            }

            segments.add(first);

            if (random.nextFloat() < chance) {
                Vec3d direction = second.end.subtract(second.start);
                Vec3d axis = rotate(new Vec3d(0, direction.z, -direction.y), direction, random.nextFloat() * 360.0);
                Vec3d branchOffset = rotate(direction, axis, (random.nextFloat() * 0.66F + 0.33F) * angle).scale(0.1);
                Segment branch = new Segment(middle, segment.end.add(branchOffset), segment.light * 0.5F, second.index);
                branch.prev = first;
                segments.add(branch);
            }

            segments.add(second);
        }

        segmentCount *= 2;
    }

    private void calculateJoins() {
        for (Segment segment : segments) {
            Vec3d direction = segment.end.subtract(segment.start).normalize();
            segment.startJoin = direction;
            segment.endJoin = direction;

            if (segment.prev != null) {
                Vec3d previous = segment.prev.end.subtract(segment.prev.start).normalize();
                segment.startJoin = direction.add(previous).normalize();
                segment.startSin = joinSin(direction, previous);
            }

            if (segment.next != null) {
                Vec3d next = segment.next.end.subtract(segment.next.start).normalize();
                segment.endJoin = direction.add(next).normalize();
                segment.endSin = joinSin(direction, next);
            }
        }
    }

    private static double joinSin(Vec3d a, Vec3d b) {
        double dot = Math.max(-1.0, Math.min(1.0, -a.dotProduct(b)));
        return Math.max(0.001, Math.sin(Math.acos(dot) * 0.5));
    }

    private static Vec3d perpendicular(Vec3d v) {
        return v.z == 0 ? new Vec3d(0, 0, 1).crossProduct(v) : v.crossProduct(new Vec3d(1, 0, 0));
    }

    private static Vec3d rotate(Vec3d vector, Vec3d axis, double degrees) {
        if (axis.lengthSquared() < 1.0E-12) {
            return vector;
        }

        Vec3d n = axis.normalize();
        double angle = Math.toRadians(degrees);
        double cos = Math.cos(angle);
        double sin = Math.sin(angle);
        return vector.scale(cos).add(n.crossProduct(vector).scale(sin)).add(n.scale(n.dotProduct(vector) * (1.0 - cos)));
    }

    @Override
    public void onUpdate() {
        prevPosX = posX;
        prevPosY = posY;
        prevPosZ = posZ;
        particleAge += 5;

        if (particleAge >= particleMaxAge) {
            setExpired();
        }
    }

    @Override
    public void renderParticle(@NotNull BufferBuilder buffer, Entity entity, float partialTicks, float rotationX, float rotationZ, float rotationYZ, float rotationXY, float rotationXZ) {
        if (entity.getDistance(posX, posY, posZ) > 100.0) {
            return;
        }

        Tessellator tessellator = Tessellator.getInstance();
        tessellator.draw();
        GlStateManager.pushMatrix();
        GlStateManager.depthMask(false);
        GlStateManager.enableBlend();
        GlStateManager.disableCull();
        GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);

        Vec3d origin = new Vec3d(posX - interpPosX, posY - interpPosY, posZ - interpPosZ);
        Vec3d camera = new Vec3d(interpPosX - posX, interpPosY - posY, interpPosZ - posZ);
        float age = Math.max(0.0F, particleAge / (float) particleMaxAge);
        int visibleSegments = (int) ((particleAge + partialTicks + travelTime) / travelTime * segmentCount);

        renderLayer(buffer, origin, camera, visibleSegments, GLOW, 0.6F, 0.3F, 0.6F, (1.0F - age) * 0.4F);
        renderLayer(buffer, origin, camera, visibleSegments, CORE, 1.0F, 0.6F, 1.0F, 1.0F - age * 0.5F);
        GlStateManager.color(1, 1, 1, 1);
        GlStateManager.enableCull();
        GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        GlStateManager.disableBlend();
        GlStateManager.depthMask(true);
        GlStateManager.popMatrix();
        Minecraft.getMinecraft().renderEngine.bindTexture(PARTICLE_TEXTURES);
        buffer.begin(7, DefaultVertexFormats.PARTICLE_POSITION_TEX_COLOR_LMAP);
    }

    private void renderLayer(BufferBuilder buffer, Vec3d origin, Vec3d camera, int visibleSegments, ResourceLocation texture, float r, float g, float b, float alpha) {
        Minecraft.getMinecraft().renderEngine.bindTexture(texture);
        buffer.begin(7, DefaultVertexFormats.PARTICLE_POSITION_TEX_COLOR_LMAP);

        for (Segment segment : segments) {
            if (segment.index > visibleSegments) {
                continue;
            }

            Vec3d view = camera.subtract(segment.start).normalize();
            double width = 0.03F * (camera.subtract(segment.start).length() / 5.0 + 1.0) * (1.0 + segment.light) * 0.5;
            Vec3d d1 = view.crossProduct(segment.startJoin).scale(width / Math.max(0.5D, segment.startSin));
            Vec3d d2 = view.crossProduct(segment.endJoin).scale(width / Math.max(0.5D, segment.endSin));
            Vec3d start = origin.add(segment.start);
            Vec3d end = origin.add(segment.end);
            float a = alpha * segment.light;
            quad(buffer, end.subtract(d2), start.subtract(d1), start.add(d1), end.add(d2), 0.5, 0.5, r, g, b, a);
            Vec3d direction = segment.end.subtract(segment.start).normalize();

            if (segment.next == null) {
                Vec3d cap = end.add(direction.scale(width));
                quad(buffer, cap.subtract(d2), end.subtract(d2), end.add(d2), cap.add(d2), 0.0, 0.5, r, g, b, a);
            }

            if (segment.prev == null) {
                Vec3d cap = start.subtract(direction.scale(width));
                quad(buffer, start.subtract(d1), cap.subtract(d1), cap.add(d1), start.add(d1), 0.5, 0.0, r, g, b, a);
            }
        }

        Tessellator.getInstance().draw();
    }

    private static void quad(BufferBuilder buffer, Vec3d a, Vec3d b, Vec3d c, Vec3d d, double u1, double u2, float r, float g, float blue, float alpha) {
        vertex(buffer, a, u1, 0, r, g, blue, alpha);
        vertex(buffer, b, u2, 0, r, g, blue, alpha);
        vertex(buffer, c, u2, 1, r, g, blue, alpha);
        vertex(buffer, d, u1, 1, r, g, blue, alpha);
    }

    private static void vertex(BufferBuilder buffer, Vec3d p, double u, double v, float r, float g, float b, float alpha) {
        buffer.pos(p.x, p.y, p.z).tex(u, v).color(r, g, b, alpha).lightmap(240, 240).endVertex();
    }

    private static class Segment {
        final Vec3d start;
        final Vec3d end;
        final float light;
        final int index;
        Segment prev;
        Segment next;
        Vec3d startJoin;
        Vec3d endJoin;
        double startSin = 1.0;
        double endSin = 1.0;

        Segment(Vec3d start, Vec3d end, float light, int index) {
            this.start = start;
            this.end = end;
            this.light = light;
            this.index = index;
        }
    }
}