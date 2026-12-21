package mod.emt.outerlands.world.structure;

import mod.emt.outerlands.registry.ModBlocksOL;
import net.minecraft.block.Block;
import net.minecraft.block.BlockVine;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.tileentity.TileEntityMobSpawner;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.DimensionType;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenerator;
import net.minecraft.world.storage.loot.LootTableList;
import org.jetbrains.annotations.NotNull;
import thaumcraft.Thaumcraft;

import java.util.Random;

public class WorldGenHilltopStones extends WorldGenerator {
    private static final int DEPTH = 3;
    private static final int MAX_HEIGHT = 4;
    private static final int RADIUS = 3;

    private static final int[][] TOTEM_OFFSETS = {
            {-1, -3},
            {-3, -1},
            {-3, 1},
            {-1, 3},
            {1, 3},
            {3, 1},
            {3, -1},
            {1, -3}
    };

    @Override
    public boolean generate(World world, @NotNull Random random, @NotNull BlockPos pos) {
        if (world.isRemote || world.provider.getDimension() != DimensionType.OVERWORLD.getId()) {
            return false;
        }

        if (pos.getY() < DEPTH || pos.getY() + MAX_HEIGHT >= world.getHeight()) {
            return false;
        }

        if (!isValidSpawnArea(world, pos)) {
            return false;
        }

        generateFoundation(world, random, pos);
        generateCenter(world, random, pos);
        generateTotems(world, random, pos);
        return true;
    }

    protected boolean isValidSpawnArea(World world, BlockPos pos) {
        int buffer = RADIUS + 2;

        for (int x = -buffer; x <= buffer; x++) {
            for (int z = -buffer; z <= buffer; z++) {
                for (int y = -DEPTH; y <= 2; y++) {
                    BlockPos target = pos.add(x, y, z);

                    if (world.getBlockState(target).getMaterial().isLiquid()) {
                        return false;
                    }
                }

                if (Math.abs(x) <= RADIUS && Math.abs(z) <= RADIUS) {
                    if (!locationIsValidSpawn(world, pos.add(x, 0, z))) {
                        return false;
                    }
                }
            }
        }

        return hasValidClearance(world, pos);
    }

    protected boolean locationIsValidSpawn(World world, BlockPos pos) {
        int distanceToAir = 0;

        while (!world.isAirBlock(pos.up(distanceToAir))) {
            if (++distanceToAir > 2) {
                return false;
            }
        }

        BlockPos groundPos = pos.up(distanceToAir - 1);
        IBlockState ground = world.getBlockState(groundPos);
        return isValidGround(world, groundPos) || (ground.getBlock().isReplaceable(world, groundPos) && isValidGround(world, groundPos.down()));
    }

    protected boolean isValidGround(World world, BlockPos pos) {
        IBlockState state = world.getBlockState(pos);
        Block block = state.getBlock();
        return !WorldGenEldritchTotem.isProtectedBlock(world, pos) && !block.isReplaceable(world, pos) && state.isSideSolid(world, pos, EnumFacing.UP);
    }

    protected boolean hasValidClearance(World world, BlockPos pos) {
        for (int x = -RADIUS; x <= RADIUS; x++) {
            for (int z = -RADIUS; z <= RADIUS; z++) {
                for (int y = -DEPTH; y <= MAX_HEIGHT; y++) {
                    BlockPos target = pos.add(x, y, z);

                    if (y <= 0) {
                        if (x * x + y * y + z * z < 15 && WorldGenEldritchTotem.isProtectedBlock(world, target)) {
                            return false;
                        }

                        continue;
                    }

                    if (y == 1 && isValidGround(world, target)) {
                        continue;
                    }

                    if (!WorldGenEldritchTotem.isReplaceableSpace(world, target)) {
                        return false;
                    }
                }
            }
        }

        return true;
    }

    protected void generateFoundation(World world, Random random, BlockPos pos) {
        IBlockState obsidianTile = ModBlocksOL.OBSIDIAN_TILE.getDefaultState();
        IBlockState obsidian = Blocks.OBSIDIAN.getDefaultState();

        for (int x = -RADIUS; x <= RADIUS; x++) {
            for (int z = -RADIUS; z <= RADIUS; z++) {
                for (int y = -DEPTH;
                     y <= MAX_HEIGHT; y++) {
                    BlockPos target = pos.add(x, y, z);

                    if (y <= 0 && x * x + y * y + z * z < 15) {
                        IBlockState state = random.nextInt(3) == 0 ? obsidianTile : obsidian;
                        world.setBlockState(target, state, 2);
                    } else if (y > 0 && !world.isAirBlock(target)) {
                        world.setBlockState(target, Blocks.AIR.getDefaultState(), 2);
                    }
                }
            }
        }
    }

    protected void generateCenter(World world, Random random, BlockPos pos) {
        IBlockState obsidianTile = ModBlocksOL.OBSIDIAN_TILE.getDefaultState();
        world.setBlockState(pos, Blocks.MOB_SPAWNER.getDefaultState(), 2);
        TileEntity spawner = world.getTileEntity(pos);

        if (spawner instanceof TileEntityMobSpawner) {
            ((TileEntityMobSpawner) spawner).getSpawnerBaseLogic().setEntityId(new ResourceLocation(Thaumcraft.MODID, "wisp"));
            spawner.markDirty();
        }

        world.setBlockState(pos.up(), obsidianTile, 2);
        BlockPos chestPos = pos.up(2);
        world.setBlockState(chestPos, Blocks.CHEST.getDefaultState(), 2);
        TileEntity chest = world.getTileEntity(chestPos);

        if (chest instanceof TileEntityChest) {
            ((TileEntityChest) chest).setLootTable(LootTableList.CHESTS_SIMPLE_DUNGEON, random.nextLong());
            chest.markDirty();
        }
    }

    protected void generateTotems(World world, Random random, BlockPos pos) {
        IBlockState totemPole = ModBlocksOL.ELDRITCH_TOTEM_POLE.getDefaultState();
        boolean generateVines = !world.getBiome(pos).isHighHumidity();

        for (int[] offset : TOTEM_OFFSETS) {
            BlockPos base = pos.add(offset[0], 0, offset[1]);
            for (int y = 1; y <= MAX_HEIGHT; y++) {
                BlockPos target = base.up(y);
                if (y == 1 || (y < MAX_HEIGHT && random.nextInt(3) != 0)) {
                    world.setBlockState(target, totemPole, 2);
                } else {
                    world.setBlockState(target, WorldGenEldritchTotem.getRandomTotemHead(random), 2);
                    if (generateVines) {
                        generateVines(world, random, target, pos);
                    }
                    break;
                }
            }
        }
    }

    protected void generateVines(World world, Random random, BlockPos head, BlockPos center) {
        for (EnumFacing facing : EnumFacing.HORIZONTALS) {
            BlockPos target = head.offset(facing);

            if (Math.abs(target.getX() - center.getX()) > RADIUS || Math.abs(target.getZ() - center.getZ()) > RADIUS) {
                continue;
            }

            if (random.nextInt(3) == 0 && world.isAirBlock(target)) {
                growVines(world, target, facing.getOpposite(), center.getY());
            }
        }
    }

    protected void growVines(World world, BlockPos pos, EnumFacing facing, int floorY) {
        IBlockState vine = Blocks.VINE.getDefaultState().withProperty(BlockVine.getPropertyFor(facing), true);
        int length = 5;
        BlockPos current = pos;

        while (length-- > 0 && current.getY() > floorY && world.isAirBlock(current)) {
            world.setBlockState(current, vine, 2);
            current = current.down();
        }
    }
}
