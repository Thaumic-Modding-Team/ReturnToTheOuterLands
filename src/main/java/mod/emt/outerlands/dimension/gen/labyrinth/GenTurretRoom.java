package mod.emt.outerlands.dimension.gen.labyrinth;

import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import thecodex6824.thaumicaugmentation.common.entity.EntityAutocasterEldritch;

import java.util.Random;

public class GenTurretRoom extends GenCommon {
    public static void generateRoom(World world, Random random, int cx, int cz, int y, Cell cell) {
        GenPassage.generateDefaultPassage(world, random, cx, cz, y, cell);

        int x = cx * 16;
        int z = cz * 16;

        if (random.nextBoolean()) {
            placeBlock(world, x + 8, y + 2, z + 8, PILLAR, null, cell);
            placeBlock(world, x + 8, y + 3, z + 8, PILLAR, null, cell);
            generateTurret(world, new BlockPos(x + 8, y + 4, z + 8), EnumFacing.UP);
        } else {
            placeBlock(world, x + 8, y + 8, z + 8, PILLAR, null, cell);
            placeBlock(world, x + 8, y + 7, z + 8, PILLAR, null, cell);
            generateTurret(world, new BlockPos(x + 8, y + 6, z + 8), EnumFacing.DOWN);
        }
    }

    private static void generateTurret(World world, BlockPos pos, EnumFacing facing) {
        if (world.isRemote) {
            return;
        }

        BlockPos supportPos = pos.offset(facing.getOpposite());
        if (!world.getBlockState(supportPos).isSideSolid(world, supportPos, facing)) {
            return;
        }

        EntityAutocasterEldritch turret = new EntityAutocasterEldritch(world);
        turret.setPosition(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D);
        turret.setFacing(facing);
        turret.onInitialSpawn(world.getDifficultyForLocation(pos), null);
        turret.returnToOriginalRotation();
        world.spawnEntity(turret);
    }
}
