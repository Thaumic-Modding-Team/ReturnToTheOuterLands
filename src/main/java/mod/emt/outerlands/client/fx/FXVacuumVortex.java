package mod.emt.outerlands.client.fx;

import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import thaumcraft.client.fx.particles.FXGeneric;

@SideOnly(Side.CLIENT)
public class FXVacuumVortex extends FXGeneric {
    private final Vec3d target;
    private final Vec3d axis;
    private final Vec3d radial;
    private final Vec3d tangent;

    private final double initialRadius;
    private final double initialDistance;

    private double angle;

    public FXVacuumVortex(World world, Vec3d origin, Vec3d target, Vec3d axis) {
        super(world, origin.x, origin.y, origin.z, 0.0D, 0.0D, 0.0D);
        this.target = target;
        this.axis = axis.normalize();
        Vec3d offset = origin.subtract(target);
        this.initialDistance = offset.dotProduct(this.axis);
        Vec3d perpendicular = offset.subtract(this.axis.scale(initialDistance));
        this.initialRadius = perpendicular.length();
        this.radial = perpendicular.normalize();
        this.tangent = this.axis.crossProduct(radial).normalize();
        this.angle = 0.0D;

        this.setMaxAge(10 + (int) (offset.length() * 2.5D) + rand.nextInt(6));
        this.setNoClip(false);
        this.setGravity(0.0F);
        this.setSlowDown(1.0D);
        this.setGridSize(64);
        this.setParticles(512, 16, 1);
        this.setLoop(true);
        this.setLayer(0);
        float scale = 0.8F + rand.nextFloat() * 0.8F;
        this.setScale(scale, scale * 0.8F, scale * 0.4F, 0.0F);
        this.setAlphaF(0.0F, 0.85F, 0.65F, 0.0F);

        int color = rand.nextInt(100);
        if (color < 45) {
            this.setRBGColorF(0.25F, 0.36F, 0.62F, 0.40F, 0.55F, 0.85F);
        } else if (color < 70) {
            this.setRBGColorF(0.22F, 0.52F, 0.56F, 0.35F, 0.75F, 0.80F);
        } else if (color < 90) {
            this.setRBGColorF(0.19F, 0.15F, 0.30F, 0.35F, 0.28F, 0.55F);
        } else {
            this.setRBGColorF(0.64F, 0.55F, 0.79F, 0.85F, 0.75F, 1.0F);
        }
    }

    @Override
    public void onUpdate() {
        motionX = 0.0D;
        motionY = 0.0D;
        motionZ = 0.0D;

        super.onUpdate();

        if (particleAge >= particleMaxAge) {
            setExpired();
            return;
        }

        double progress = particleAge / (double) particleMaxAge;
        double remaining = 1.0D - Math.pow(progress, 1.4D);
        double radius = initialRadius * remaining;
        double distance = initialDistance * remaining;

        this.angle += 0.22D + progress * progress * 0.95D;
        Vec3d position = target.add(axis.scale(distance)).add(radial.scale(Math.cos(angle) * radius)).add(tangent.scale(Math.sin(angle) * radius));
        setPosition(position.x, position.y, position.z);
    }
}