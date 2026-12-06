package mod.emt.outerlands.dimension.gen.labyrinth;

import mod.emt.outerlands.dimension.gen.labyrinth.GenObelisk;
import net.minecraft.block.BlockStairs;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import thaumcraft.api.blocks.BlocksTC;

import thecodex6824.thaumicaugmentation.api.TABlocks;
import thecodex6824.thaumicaugmentation.api.block.property.ITAStoneType;
import thecodex6824.thaumicaugmentation.api.block.property.ITAStoneType.StoneType;
import thecodex6824.thaumicaugmentation.api.block.property.IObeliskType;
import thecodex6824.thaumicaugmentation.api.block.property.IObeliskType.ObeliskType;
import thecodex6824.thaumicaugmentation.api.block.property.IAltarBlock;

import javax.annotation.Nullable;

public class GenCommon {
    protected static final int STONE = 2;
    protected static final int BASE_ROCK = 8;
    protected static final int AIR_REPL = 9;
    protected static final int STAIR_DIRECTIONAL = 10;
    protected static final int STAIR_DIRECTIONAL_INV = 11;
    protected static final int DOOR_BLOCK = 15;
    protected static final int STONE_NOSPAWN = 19;

    protected static final IBlockState ANCIENT_STONE = BlocksTC.stoneAncient.getDefaultState();
    protected static final IBlockState ANCIENT_ROCK = TABlocks.STONE.getDefaultState().withProperty(ITAStoneType.STONE_TYPE, StoneType.ANCIENT_COBBLESTONE);
    protected static final IBlockState ANCIENT_TILE = BlocksTC.stoneEldritchTile.getDefaultState();
    protected static final IBlockState ANCIENT_DOORWAY = TABlocks.STONE.getDefaultState().withProperty(ITAStoneType.STONE_TYPE, StoneType.ANCIENT_PILLAR);
    protected static final IBlockState ANCIENT_STAIRS = TABlocks.STAIRS_ANCIENT.getDefaultState();
    protected static final IBlockState ELDRITCH_CAPSTONE = TABlocks.CAPSTONE.getDefaultState().withProperty(IObeliskType.OBELISK_TYPE, ObeliskType.ELDRITCH).withProperty(IAltarBlock.ALTAR, false);

    protected static void placeBlock(World world, int x, int y, int z, int type) {
        placeBlock(world, x, y, z, type, null);
    }

    protected static void placeBlock(World world, int x, int y, int z, int type, @Nullable EnumFacing facing) {
        BlockPos pos = new BlockPos(x, y, z);
        IBlockState state;

        switch (type) {
            case STONE:
                state = ANCIENT_STONE;
                break;
            case BASE_ROCK:
                state = ANCIENT_ROCK;
                break;
            case AIR_REPL:
                state = Blocks.AIR.getDefaultState();
                break;
            case STAIR_DIRECTIONAL:
            case STAIR_DIRECTIONAL_INV:
                if (facing == null || facing.getAxis().isVertical()) {
                    return;
                }
                state = ANCIENT_STAIRS.withProperty(BlockStairs.FACING, facing).withProperty(BlockStairs.HALF, type == STAIR_DIRECTIONAL_INV ? BlockStairs.EnumHalf.TOP : BlockStairs.EnumHalf.BOTTOM);
                break;
            case DOOR_BLOCK:
                state = ANCIENT_DOORWAY;
                break;
            case STONE_NOSPAWN:
                if (world.getBlockState(pos).equals(ANCIENT_ROCK)) {
                    return;
                }
                state = ANCIENT_TILE;
                break;
            default:
                return;
        }

        world.setBlockState(pos, state, 2);
    }

    public static void genObelisk(World world, BlockPos pos) {
        GenObelisk.generate(world, pos);
    }
}