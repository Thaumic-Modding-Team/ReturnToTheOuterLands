package mod.emt.outerlands.utils.helpers;

import mod.emt.outerlands.utils.world.WorldSavedDataOL;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.DimensionType;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.storage.MapStorage;
import net.minecraftforge.common.DimensionManager;
import org.apache.commons.lang3.text.WordUtils;
import org.jetbrains.annotations.Nullable;

public class WorldHelper {
    @Nullable
    public static World getWorldObject(int dimId, boolean forceLoad) {
        WorldServer world = DimensionManager.getWorld(dimId);

        if (world == null && forceLoad) {
            DimensionManager.initDimension(dimId);
            world = DimensionManager.getWorld(dimId);
        }

        return world;
    }

    public static String getDimensionName(int dimensionId) {
        if (!DimensionManager.isDimensionRegistered(dimensionId)) {
            return Integer.toString(dimensionId);
        }

        DimensionType type = DimensionManager.getProviderType(dimensionId);

        if (type == null) {
            return Integer.toString(dimensionId);
        }

        String name = type.getName();
        int[] dims = DimensionManager.getDimensions(type);

        if (dims != null && dims.length > 1) {
            name += " " + dimensionId;
        }

        return WordUtils.capitalizeFully(name.replace("_", " "));
    }

    @Nullable
    public static WorldSavedDataOL getWorldSaveDataOL(int dimensionId) {
        return getWorldSaveDataOL(DimensionManager.getWorld(dimensionId));
    }

    @Nullable
    public static WorldSavedDataOL getWorldSaveDataOL(@Nullable World world) {
        if (world == null || world.isRemote) {
            return null;
        }

        MapStorage storage = world.getPerWorldStorage();

        if (storage == null) {
            return null;
        }

        WorldSavedDataOL saveData = (WorldSavedDataOL) storage.getOrLoadData(WorldSavedDataOL.class, WorldSavedDataOL.ID);

        if (saveData == null) {
            saveData = new WorldSavedDataOL();
            storage.setData(WorldSavedDataOL.ID, saveData);
        }

        return saveData;
    }

    public static void setStructurePosition(
            World world, BlockPos pos, String structureName) {

        WorldSavedDataOL data = getWorldSaveDataOL(world);

        if (data != null) {
            data.setStructurePosition(structureName, pos);
        }
    }

    public static void removeStructurePosition(World world, BlockPos pos, String structureName) {
        WorldSavedDataOL data = getWorldSaveDataOL(world);

        if (data != null) {
            data.removeStructurePosition(structureName, pos);
        }
    }

    @Nullable
    public static BlockPos findNearestStructure(World world, BlockPos origin, String structureName, double range) {
        WorldSavedDataOL data = getWorldSaveDataOL(world);

        if (data == null) {
            return null;
        }

        BlockPos nearest = null;
        double nearestDistance = range * range;

        for (BlockPos pos : data.getStructurePositions(structureName)) {
            double distance = pos.distanceSq(origin);

            if (distance <= nearestDistance) {
                nearestDistance = distance;
                nearest = pos;
            }
        }

        return nearest;
    }
}
