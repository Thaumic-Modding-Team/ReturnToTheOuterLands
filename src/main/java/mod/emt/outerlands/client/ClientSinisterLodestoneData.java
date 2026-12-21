package mod.emt.outerlands.client;

import mod.emt.outerlands.OuterLands;
import mod.emt.outerlands.config.OuterLandsConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;

@SideOnly(Side.CLIENT)
@Mod.EventBusSubscriber(modid = OuterLands.MOD_ID, value = Side.CLIENT)
public final class ClientSinisterLodestoneData {
    @Nullable
    private static World targetWorld;

    @Nullable
    private static BlockPos targetPosition;

    private static long lastUpdate;

    public static void updateTarget(int dimension, @Nullable BlockPos position) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.world == null || mc.player == null || mc.world.provider.getDimension() != dimension) {
            return;
        }

        targetWorld = mc.world;
        targetPosition = position;
        lastUpdate = mc.world.getTotalWorldTime();
    }

    public static void clearTarget() {
        targetWorld = null;
        targetPosition = null;
        lastUpdate = 0L;
    }

    public static float getActivation(@Nullable EntityLivingBase entity) {
        Minecraft mc = Minecraft.getMinecraft();
        if (entity == null || entity != mc.player || targetPosition == null || targetWorld != mc.world || entity.world != targetWorld) {
            return 0.0F;
        }

        double x = targetPosition.getX() + 0.5D;
        double y = targetPosition.getY() + 0.5D;
        double z = targetPosition.getZ() + 0.5D;

        if (entity.getDistanceSq(x, y, z) > OuterLandsConfig.obelisk.lodestoneSearchRange * OuterLandsConfig.obelisk.lodestoneSearchRange) {
            return 0.0F;
        }

        Vec3d playerPos = entity.getPositionEyes(mc.getRenderPartialTicks());
        double dx = x - playerPos.x;
        double dz = z - playerPos.z;

        if (dx * dx + dz * dz < 0.0001D) {
            return 1.0F;
        }

        double targetYaw = Math.toDegrees(Math.atan2(dz, dx)) - 90.0D;
        double error = Math.abs(MathHelper.wrapDegrees(targetYaw - entity.rotationYawHead));
        return (float) MathHelper.clamp(1.0D - error / Math.toDegrees(Math.acos(0.66D)), 0.0D, 1.0D);
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }

        Minecraft mc = Minecraft.getMinecraft();
        if (mc.world == null || mc.player == null || mc.world != targetWorld) {
            clearTarget();
            return;
        }

        long time = mc.world.getTotalWorldTime();
        if (time < lastUpdate || time - lastUpdate > 60L) {
            clearTarget();
        }
    }
}
