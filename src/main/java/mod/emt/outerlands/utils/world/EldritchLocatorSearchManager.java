package mod.emt.outerlands.utils.world;

import mod.emt.outerlands.config.OuterLandsConfig;
import mod.emt.outerlands.network.PacketHandler;
import mod.emt.outerlands.network.packets.PacketSinisterLodestoneUpdate;
import mod.emt.outerlands.registry.ModDimensionsOL;
import mod.emt.outerlands.utils.helpers.WorldHelper;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.WeakHashMap;

public final class EldritchLocatorSearchManager {
    private static final WeakHashMap<EntityPlayerMP, LocationRequest> locationRequests = new WeakHashMap<>();

    public static boolean canPlayerRequestLocation(EntityPlayerMP player) {
        LocationRequest request = locationRequests.get(player);

        if (request == null || request.world != player.world) {
            return true;
        }

        long time = player.world.getTotalWorldTime();
        return time < request.time || time - request.time >= 20;
    }

    public static void resetPlayerLocationTime(EntityPlayerMP player) {
        locationRequests.put(player, new LocationRequest(player.world, player.world.getTotalWorldTime()));
    }

    @Nullable
    public static BlockPos findNearestTarget(World world, BlockPos pos) {
        int dimension = world.provider.getDimension();

        if (dimension == 0) {
            return WorldHelper.findNearestStructure(world, pos, WorldSavedDataOL.ELDRITCH_ALTAR, OuterLandsConfig.obelisk.lodestoneSearchRange);
        }

        if (ModDimensionsOL.OUTER_LANDS != null && dimension == ModDimensionsOL.OUTER_LANDS.getId()) {
            return WorldHelper.findNearestStructure(world, pos, WorldSavedDataOL.ELDRITCH_PORTAL, OuterLandsConfig.obelisk.lodestoneSearchRange);
        }

        return null;
    }

    public static void updatePlayerLocation(EntityPlayerMP player) {
        if (!canPlayerRequestLocation(player)) {
            return;
        }

        resetPlayerLocationTime(player);
        World world = player.world;
        BlockPos target = findNearestTarget(world, player.getPosition());
        PacketHandler.INSTANCE.sendTo(new PacketSinisterLodestoneUpdate(world.provider.getDimension(), target), player);
    }

    private static final class LocationRequest {
        private final World world;
        private final long time;

        private LocationRequest(World world, long time) {
            this.world = world;
            this.time = time;
        }
    }
}
