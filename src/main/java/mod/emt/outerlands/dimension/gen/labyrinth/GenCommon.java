package mod.emt.outerlands.dimension.gen.labyrinth;

import mod.emt.outerlands.blocks.BlockStarfield;
import mod.emt.outerlands.blocks.BlockVacuum;
import mod.emt.outerlands.registry.ModBlocksOL;
import net.minecraft.block.Block;
import net.minecraft.block.BlockStairs;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import thaumcraft.api.blocks.BlocksTC;
import thecodex6824.thaumicaugmentation.api.TABlocks;
import thecodex6824.thaumicaugmentation.api.block.property.*;
import thecodex6824.thaumicaugmentation.api.block.property.IObeliskType.ObeliskType;
import thecodex6824.thaumicaugmentation.api.block.property.ITAStoneType.StoneType;

import java.util.*;
import javax.annotation.Nullable;

public class GenCommon {
    protected static final int PUNCTURE = 1;
    protected static final int STONE = 2;
    protected static final int STAIR = 3;
    protected static final int STAIR_ALT = 4;
    protected static final int STAIR_INV = 5;
    protected static final int STAIR_ALT_INV = 6;
    protected static final int LIGHT = 7;
    protected static final int BASE_ROCK = 8;
    protected static final int AIR_REPL = 9;
    protected static final int STAIR_DIRECTIONAL = 10;
    protected static final int STAIR_DIRECTIONAL_INV = 11;
    protected static final int DOOR_BLOCK = 15;
    protected static final int DOOR_LOCK = 16;
    protected static final int VOID_DOOR = 17;
    protected static final int ROCK = 18;
    protected static final int STONE_NOSPAWN = 19;
    protected static final int STONE_TRAPPED = 20;
    protected static final int CRUST = 21;
    protected static final int PILLAR = 22;
    protected static final int SMOOTH_BRICKS = 23;
    protected static final int BRICKS = 24;

    protected static final int[][] PAT_CONNECT = {
            {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0}, {0, 0, 8, 8, 8, 8, 8, 8, 8, 0, 0}, {0, 8, 8, 2, 2, 2, 2, 2, 8, 8, 0},
            {0, 8, 2, 5, 9, 9, 9, 6, 2, 8, 0}, {0, 8, 2, 9, 9, 9, 9, 9, 2, 8, 0}, {0, 8, 2, 9, 9, 9, 9, 9, 2, 8, 0},
            {0, 8, 2, 9, 9, 9, 9, 9, 2, 8, 0}, {0, 8, 2, 3, 9, 9, 9, 4, 2, 8, 0}, {0, 8, 8, 2, 2, 2, 2, 2, 8, 8, 0},
            {0, 0, 8, 8, 8, 8, 8, 8, 8, 0, 0}, {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0}
    };

    protected static final IBlockState ANCIENT_BRICKS = TABlocks.STONE.getDefaultState().withProperty(ITAStoneType.STONE_TYPE, StoneType.ANCIENT_BRICKS);
    protected static final IBlockState ANCIENT_DOORWAY = BlocksTC.stoneAncientDoorway.getDefaultState();
    protected static final IBlockState ANCIENT_GLYPHS = TABlocks.STONE.getDefaultState().withProperty(ITAStoneType.STONE_TYPE, StoneType.ANCIENT_GLYPHS);
    protected static final IBlockState ANCIENT_LIGHT = TABlocks.STONE.getDefaultState().withProperty(ITAStoneType.STONE_TYPE, StoneType.ANCIENT_LIGHT);
    protected static final IBlockState ANCIENT_PILLAR = TABlocks.STONE.getDefaultState().withProperty(ITAStoneType.STONE_TYPE, StoneType.ANCIENT_PILLAR);
    protected static final IBlockState ANCIENT_ROCK = TABlocks.STONE.getDefaultState().withProperty(ITAStoneType.STONE_TYPE, StoneType.ANCIENT_COBBLESTONE);
    protected static final IBlockState ANCIENT_RUNES = TABlocks.STONE.getDefaultState().withProperty(ITAStoneType.STONE_TYPE, StoneType.ANCIENT_RUNES);
    protected static final IBlockState ANCIENT_STAIRS = TABlocks.STAIRS_ANCIENT.getDefaultState();
    protected static final IBlockState ANCIENT_STONE = BlocksTC.stoneAncient.getDefaultState();
    protected static final IBlockState ANCIENT_TILE = BlocksTC.stoneAncientTile.getDefaultState();
    protected static final IBlockState CRUSTED_STONE = TABlocks.STONE.getDefaultState().withProperty(ITAStoneType.STONE_TYPE, StoneType.STONE_CRUSTED);
    protected static final IBlockState ELDRITCH_CAPSTONE = TABlocks.CAPSTONE.getDefaultState().withProperty(IObeliskType.OBELISK_TYPE, ObeliskType.ELDRITCH).withProperty(IAltarBlock.ALTAR, false);
    protected static final IBlockState ELDRITCH_TILE = BlocksTC.stoneEldritchTile.getDefaultState();
    protected static final IBlockState RUNE_TRAP = ModBlocksOL.RUNE_TRAP.getDefaultState();
    protected static final IBlockState GLOWING_CRUSTED_STONE = TABlocks.STONE.getDefaultState().withProperty(ITAStoneType.STONE_TYPE, StoneType.STONE_CRUSTED_GLOWING);
    protected static final IBlockState KNOWLEDGE_GLYPHED_STONE = ModBlocksOL.KNOWLEDGE_GLYPHED_STONE.getDefaultState();
    protected static final IBlockState SMOOTH_ANCIENT_BRICKS = TABlocks.STONE.getDefaultState().withProperty(ITAStoneType.STONE_TYPE, StoneType.CHISELED_ANCIENT_BRICKS);
    protected static final IBlockState VOID_STONE = TABlocks.STONE.getDefaultState().withProperty(ITAStoneType.STONE_TYPE, StoneType.STONE_VOID);

    private static final int UPDATE_FLAGS = 18;

    private static final Map<World, Set<BlockPos>> decoCommon = new WeakHashMap<>();
    private static final Map<World, Set<BlockPos>> decoUrn = new WeakHashMap<>();
    private static final Map<World, Set<BlockPos>> crabSpawner = new WeakHashMap<>();
    private static final Map<World, Map<BlockPos, IBlockState>> punctures = new WeakHashMap<>();

    protected static void placeBlock(World world, int x, int y, int z, int type) {
        placeBlock(world, x, y, z, type, null, null);
    }

    protected static void placeBlock(World world, int x, int y, int z, int type, @Nullable EnumFacing facing) {
        placeBlock(world, x, y, z, type, facing, null);
    }

    @SuppressWarnings("deprecation")
    protected static void placeBlock(World world, int x, int y, int z, int type, @Nullable EnumFacing facing, @Nullable Cell cell) {
        BlockPos pos = new BlockPos(x, y, z);
        IBlockState state;
        int feature = cell == null ? 1 : cell.feature;

        switch (type) {
            case STONE:
                if (feature == 7 && world.rand.nextInt(3) == 0) {
                    IBlockState existing = world.getBlockState(pos);

                    if (!existing.equals(ANCIENT_ROCK) && !existing.equals(SMOOTH_ANCIENT_BRICKS) && !existing.equals(ANCIENT_BRICKS)) {
                        placeBlock(world, x, y, z, CRUST, facing, cell);
                        return;
                    }
                }

                state = ANCIENT_STONE;
                break;
            case BASE_ROCK:
            case ROCK:
                state = ANCIENT_ROCK;
                break;
            case SMOOTH_BRICKS:
                state = SMOOTH_ANCIENT_BRICKS;
                break;
            case BRICKS:
                state = ANCIENT_BRICKS;
                break;
            case AIR_REPL:
            case PUNCTURE:
                state = Blocks.AIR.getDefaultState();
                break;
            case STAIR:
            case STAIR_ALT:
            case STAIR_INV:
            case STAIR_ALT_INV:
                if (facing == null || facing.getAxis().isVertical()) {
                    return;
                }

                boolean northSouth = facing.getAxis() == EnumFacing.Axis.Z;
                int meta;

                switch (type) {
                    case STAIR:
                        meta = northSouth ? 1 : 3;
                        break;
                    case STAIR_ALT:
                        meta = northSouth ? 0 : 2;
                        break;
                    case STAIR_INV:
                        meta = northSouth ? 5 : 7;
                        break;
                    default:
                        meta = northSouth ? 4 : 6;
                        break;
                }

                state = TABlocks.STAIRS_ANCIENT.getStateFromMeta(meta);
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
            case PILLAR:
                state = ANCIENT_PILLAR;
                break;
            case DOOR_LOCK:
                if (facing == null || !facing.getAxis().isHorizontal()) {
                    return;
                }

                Block lock = feature >= 2 && feature <= 5 ? ModBlocksOL.OUTER_LANDS_LOCK : TABlocks.ELDRITCH_LOCK;
                IEldritchLockType.LockType lockType = cell != null ? cell.getLockType() : IEldritchLockType.LockType.LABYRINTH;

                state = lock.getDefaultState().withProperty(IEldritchLockType.LOCK_TYPE, lockType).withProperty(IHorizontallyDirectionalBlock.DIRECTION, facing);
                break;
            case VOID_DOOR:
                if (facing == null || !facing.getAxis().isHorizontal()) {
                    return;
                }
                state = TABlocks.RIFT_BARRIER.getDefaultState().withProperty(IHorizontallyDirectionalBlock.DIRECTION, facing);
                break;
            case LIGHT:
                state = feature == 7 ? GLOWING_CRUSTED_STONE : ANCIENT_LIGHT;
                break;
            case CRUST:
                IBlockState stone = world.getBlockState(pos);

                if (stone.getBlock() == ModBlocksOL.STARFIELD || stone.equals(ANCIENT_ROCK) || stone.equals(SMOOTH_ANCIENT_BRICKS) || stone.equals(ANCIENT_BRICKS)) {
                    return;
                }

                state = world.rand.nextInt(25) == 0 ? GLOWING_CRUSTED_STONE : CRUSTED_STONE;
                break;
            case STONE_NOSPAWN:
                if (world.getBlockState(pos).equals(ANCIENT_ROCK) || world.getBlockState(pos).equals(SMOOTH_ANCIENT_BRICKS) || world.getBlockState(pos).equals(ANCIENT_BRICKS)) {
                    return;
                }

                state = ELDRITCH_TILE;
                break;
            case STONE_TRAPPED:
                if (world.getBlockState(pos).equals(ANCIENT_ROCK) || world.getBlockState(pos).equals(SMOOTH_ANCIENT_BRICKS) || world.getBlockState(pos).equals(ANCIENT_BRICKS)) {
                    return;
                }

                state = RUNE_TRAP;
                break;
            default:
                return;
        }

        IBlockState previous = world.getBlockState(pos);
        Map<BlockPos, IBlockState> pending = punctures.get(world);

        if (type == PUNCTURE && pending != null && pending.containsKey(pos)) {
            previous = pending.get(pos);
        }

        removeDecorations(world, pos);
        world.setBlockState(pos, state, UPDATE_FLAGS);

        if (type == PUNCTURE) {
            punctures.computeIfAbsent(world, key -> new LinkedHashMap<>()).put(pos, previous);
        }

        if (type == STONE) {
            if (world.rand.nextInt(25) == 0) {
                boolean crab = feature == 7 || world.rand.nextInt(50) == 0;

                if (crab && (feature == 0 || feature == 7)) {
                    queueDecoration(crabSpawner, world, pos);
                } else {
                    queueDecoration(decoCommon, world, pos);
                }
            }
        } else if (type == CRUST && state.equals(CRUSTED_STONE) && world.rand.nextInt(25) == 0) {
            boolean crab = feature == 7 || world.rand.nextInt(50) == 0;

            if (crab && (feature == 0 || feature == 7)) {
                queueDecoration(crabSpawner, world, pos);
            } else if (feature != 7 && feature != 22) {
                queueDecoration(decoCommon, world, pos);
            }
        } else if (type == STAIR || type == STAIR_ALT) {
            if (world.rand.nextFloat() < 0.005F) {
                queueDecoration(decoUrn, world, pos);
            }
        }
    }

    private static void queueDecoration(Map<World, Set<BlockPos>> queue, World world, BlockPos pos) {
        queue.computeIfAbsent(world, key -> new LinkedHashSet<>()).add(pos);
    }

    private static void removeDecoration(Map<World, Set<BlockPos>> queue, World world, BlockPos pos) {
        Set<BlockPos> decorations = queue.get(world);

        if (decorations != null) {
            decorations.remove(pos);
        }
    }

    protected static void removeDecorations(World world, BlockPos pos) {
        removeDecoration(decoCommon, world, pos);
        removeDecoration(decoUrn, world, pos);
        removeDecoration(crabSpawner, world, pos);
        Map<BlockPos, IBlockState> pending = punctures.get(world);
        if (pending != null) pending.remove(pos);
    }

    public static void processDecorations(World world) {
        Set<BlockPos> urns = decoUrn.remove(world);
        Set<BlockPos> common = decoCommon.remove(world);
        Set<BlockPos> crabs = crabSpawner.remove(world);

        // Loot Urns
        if (urns != null) {
            for (BlockPos pos : urns) {
                if (!isInteriorDecorationPos(pos)) {
                    continue;
                }

                if (world.getBlockState(pos).getBlock() == TABlocks.STAIRS_ANCIENT) {
                    generateUrn(world, pos);
                }
            }
        }

        // Decorations
        if (common != null) {
            for (BlockPos pos : common) {
                if (!isInteriorDecorationPos(pos)) {
                    continue;
                }

                if (!isDecorationStone(world.getBlockState(pos))) {
                    continue;
                }

                int exposed = countExposedSides(world, pos);
                if (exposed <= 0) {
                    continue;
                }

                if (!isTouchingAncientStone(world, pos)) {
                    continue;
                }

                if (!isVacuumVisible(world, pos) && world.rand.nextInt(24) == 0) {
                    world.setBlockState(pos, RUNE_TRAP, UPDATE_FLAGS);
                    continue;
                }

                if (!isVacuumVisible(world, pos) && world.rand.nextInt(10) == 0) {
                    world.setBlockState(pos, ANCIENT_LIGHT, UPDATE_FLAGS);
                    continue;
                }

                int type = world.rand.nextInt(3) != 0 ? 0 : world.rand.nextInt(8) != 0 ? 1 : 2;
                switch (type) {
                    case 0:
                        world.setBlockState(pos, world.rand.nextBoolean() ? ANCIENT_TILE : ANCIENT_RUNES, UPDATE_FLAGS);
                        // Strange Crystal generation
                        if (world.rand.nextInt(12) == 0) {
                            generateStrangeCrystal(world, pos);
                        }
                        break;

                    case 1:
                        world.setBlockState(pos, world.rand.nextInt(15) == 0 && !isVacuumVisible(world, pos) ? KNOWLEDGE_GLYPHED_STONE : ANCIENT_GLYPHS, UPDATE_FLAGS);
                        break;
                    case 2:
                        // Vis Crystal generation
                        generateCrystal(world, pos);
                        break;
                }
            }
        }

        // Crab Vents
        if (crabs != null) {
            for (BlockPos pos : crabs) {
                if (!isInteriorDecorationPos(pos)) {
                    continue;
                }

                if (isDecorationStone(world.getBlockState(pos))) {
                    generateCrabVent(world, pos);
                }
            }
        }
    }

    private static boolean isInteriorDecorationPos(BlockPos pos) {
        int x = pos.getX() & 15;
        int z = pos.getZ() & 15;
        return x > 0 && x < 15 && z > 0 && z < 15;
    }

    protected static int countExposedSides(World world, BlockPos pos) {
        int exposed = 0;

        for (EnumFacing facing : EnumFacing.values()) {
            if (world.isAirBlock(pos.offset(facing))) {
                ++exposed;
            }
        }

        return exposed;
    }

    protected static void generateConnections(World world, Random random, int cx, int cz, int y, Cell cell, int depth, boolean justTheTip) {
        int x = cx * 16;
        int z = cz * 16;

        if (cell.north) {
            generateConnection(world, x, z, y, cell, EnumFacing.NORTH, depth, justTheTip);
        }

        if (cell.south) {
            generateConnection(world, x, z, y, cell, EnumFacing.SOUTH, depth, justTheTip);
        }

        if (cell.east) {
            generateConnection(world, x, z, y, cell, EnumFacing.EAST, depth, justTheTip);
        }

        if (cell.west) {
            generateConnection(world, x, z, y, cell, EnumFacing.WEST, depth, justTheTip);
        }
    }

    private static void generateConnection(World world, int x, int z, int y, Cell cell, EnumFacing facing, int depth, boolean justTheTip) {
        int startDepth = (facing == EnumFacing.SOUTH || facing == EnumFacing.EAST) ? 1 : 0;

        for (int d = startDepth; d <= depth; ++d) {
            int inset = 0;

            if (justTheTip) {
                if (d == depth) {
                    inset = 2;
                } else if (d == depth - 1) {
                    inset = 1;
                }
            }

            int limit = 11 - inset;

            for (int w = inset; w < limit; ++w) {
                for (int h = inset; h < limit; ++h) {
                    int type = PAT_CONNECT[h][w];

                    if (type == 0) {
                        continue;
                    }

                    if (justTheTip && d == depth && type == BASE_ROCK) {
                        continue;
                    }

                    int blockX;
                    int blockY = y + 10 - h;
                    int blockZ;

                    switch (facing) {
                        case NORTH:
                            blockX = x + 3 + w;
                            blockZ = z + d;
                            break;
                        case SOUTH:
                            blockX = x + 3 + w;
                            blockZ = z + 16 - d;
                            break;
                        case EAST:
                            blockX = x + 16 - d;
                            blockZ = z + 3 + w;
                            break;
                        case WEST:
                            blockX = x + d;
                            blockZ = z + 3 + w;
                            break;
                        default:
                            continue;
                    }

                    placeBlock(world, blockX, blockY, blockZ, type, facing, cell);
                }
            }
        }
    }

    protected static void generateChamberA(World world, Random random, int cx, int cz, int y, Cell cell) {
        int x = cx * 16;
        int z = cz * 16;

        // Chamber Interior and Outer Walls
        generateChamberShell(world, x, z, y, cell);

        // Inner Walls
        for (int a = 3; a <= 13; ++a) {
            for (int b = 3; b <= 13; ++b) {
                for (int c = 2; c < 11; ++c) {
                    if (a == 3 || a == 13 || b == 3 || b == 13) {
                        if ((c > 3 && c < 9 && (a == 8 || b == 8)) || (c > 4 && c < 8 && (a == 7 || b == 7 || a == 9 || b == 9))) {
                            if ((a != 8 && b != 8) || c != 6) {
                                placeBlock(world, x + a, y + c, z + b, STONE_NOSPAWN, null, cell);
                            }
                        } else {
                            placeBlock(world, x + a, y + c, z + b, cell.feature == 6 ? SMOOTH_BRICKS : ROCK, null, cell);
                        }
                    }
                }
            }
        }

        // Floor and Ceiling
        for (int a = 2; a <= 14; ++a) {
            for (int b = 2; b <= 14; ++b) {
                placeBlock(world, x + a, y, z + b, BASE_ROCK, null, cell);
                placeBlock(world, x + a, y + 1, z + b, STONE, null, cell);
                placeBlock(world, x + a, y + 12, z + b, BASE_ROCK, null, cell);
                placeBlock(world, x + a, y + 11, z + b, STONE, null, cell);

                if (a > 1 && a < 15 && b > 1 && b < 15) {
                    int q = Math.min(Math.abs(8 - a), Math.abs(8 - b));

                    for (int g = 0; g < q - 1; ++g) {
                        placeBlock(world, x + a, y + 1 + g, z + b, STONE, null, cell);
                    }
                }

                if (a > 3 && a < 13 && b > 3 && b < 13) {
                    int q = Math.min(Math.abs(8 - a), Math.abs(8 - b));

                    for (int g = 0; g < q; ++g) {
                        placeBlock(world, x + a, y + 11 - g, z + b, STONE, null, cell);
                    }
                }
            }
        }

        // Floor Stairs
        for (int g = 0; g < 5; ++g) {
            placeBlock(world, x + 6 + g, y + 2, z + 4, STAIR_DIRECTIONAL, EnumFacing.NORTH, cell);
            placeBlock(world, x + 6 + g, y + 2, z + 12, STAIR_DIRECTIONAL, EnumFacing.SOUTH, cell);
            placeBlock(world, x + 12, y + 2, z + 6 + g, STAIR_DIRECTIONAL, EnumFacing.EAST, cell);
            placeBlock(world, x + 4, y + 2, z + 6 + g, STAIR_DIRECTIONAL, EnumFacing.WEST, cell);
        }
    }

    protected static void generateChamberB(World world, Random random, int cx, int cz, int y, Cell cell) {
        int x = cx * 16;
        int z = cz * 16;

        // Chamber Interior and Outer Walls
        generateChamberShell(world, x, z, y, cell);

        // Inner Walls
        for (int a = 3; a <= 13; ++a) {
            for (int b = 3; b <= 13; ++b) {
                for (int c = 2; c < 11; ++c) {
                    if (a == 3 || a == 13 || b == 3 || b == 13) {
                        placeBlock(world, x + a, y + c, z + b, STONE, null, cell);
                    }
                }
            }
        }

        // Floor and Ceiling
        for (int a = 2; a <= 14; ++a) {
            for (int b = 2; b <= 14; ++b) {
                placeBlock(world, x + a, y, z + b, BASE_ROCK, null, cell);
                placeBlock(world, x + a, y + 1, z + b, STONE, null, cell);
                placeBlock(world, x + a, y + 11, z + b, BASE_ROCK, null, cell);
                placeBlock(world, x + a, y + 10, z + b, STONE, null, cell);

                if (a > 3 && a < 13 && b > 3 && b < 13) {
                    if ((a <= 5 && b <= 5) || (a <= 5 && b >= 11) || (a >= 11 && b <= 5) || (a >= 11 && b >= 11)) {
                        placeBlock(world, x + a, y + 2, z + b, STONE, null, cell);
                        placeBlock(world, x + a, y + 9, z + b, STONE, null, cell);
                    }

                    if ((a == 5 && b == 5) || (a == 5 && b == 11) || (a == 11 && b == 5) || (a == 11 && b == 11)) {
                        world.setBlockState(new BlockPos(x + a, y + 3, z + b), ANCIENT_RUNES, 2);
                        world.setBlockState(new BlockPos(x + a, y + 8, z + b), ANCIENT_RUNES, 2);
                    }
                }
            }
        }

        // Floor and Ceiling Stairs
        for (int g = 0; g < 5; ++g) {
            // Floor Stairs
            placeBlock(world, x + 6 + g, y + 2, z + 4, STAIR_DIRECTIONAL, EnumFacing.NORTH, cell);
            placeBlock(world, x + 6 + g, y + 2, z + 12, STAIR_DIRECTIONAL, EnumFacing.SOUTH, cell);
            placeBlock(world, x + 12, y + 2, z + 6 + g, STAIR_DIRECTIONAL, EnumFacing.EAST, cell);
            placeBlock(world, x + 4, y + 2, z + 6 + g, STAIR_DIRECTIONAL, EnumFacing.WEST, cell);

            // Ceiling Stairs
            placeBlock(world, x + 6 + g, y + 9, z + 4, STAIR_DIRECTIONAL_INV, EnumFacing.NORTH, cell);
            placeBlock(world, x + 6 + g, y + 9, z + 12, STAIR_DIRECTIONAL_INV, EnumFacing.SOUTH, cell);
            placeBlock(world, x + 12, y + 9, z + 6 + g, STAIR_DIRECTIONAL_INV, EnumFacing.EAST, cell);
            placeBlock(world, x + 4, y + 9, z + 6 + g, STAIR_DIRECTIONAL_INV, EnumFacing.WEST, cell);
        }
    }

    private static void generateChamberShell(World world, int x, int z, int y, Cell cell) {
        // Chamber Interior
        for (int a = 2; a <= 14; ++a) {
            for (int b = 2; b <= 14; ++b) {
                for (int c = 1; c < 12; ++c) {
                    placeBlock(world, x + a, y + c, z + b, AIR_REPL, null, cell);
                }
            }
        }

        // Outer Walls
        for (int a = 2; a <= 14; ++a) {
            for (int b = 2; b <= 14; ++b) {
                for (int c = 1; c < 12; ++c) {
                    if (a == 2 || a == 14 || b == 2 || b == 14) {
                        placeBlock(world, x + a, y + c, z + b, BASE_ROCK, null, cell);
                    }
                }
            }
        }
    }

    protected static void generateCrabVent(World world, BlockPos pos) {
        if (countExposedSides(world, pos) != 1) {
            return;
        }

        if (!isTouchingAncientStone(world, pos)) {
            return;
        }

        for (EnumFacing facing : EnumFacing.values()) {
            BlockPos ventPos = pos.offset(facing);

            if (!isInteriorDecorationPos(ventPos) || !world.isAirBlock(ventPos) || isVacuumVisible(world, ventPos)) {
                continue;
            }

            if (!world.getBlockState(pos).isSideSolid(world, pos, facing)) {
                continue;
            }

            IBlockState vent = TABlocks.CRAB_VENT.getDefaultState().withProperty(IDirectionalBlock.DIRECTION, facing);
            world.setBlockState(ventPos, vent, UPDATE_FLAGS);
            break;
        }
    }

    @SuppressWarnings("deprecation")
    protected static void generateCrystal(World world, BlockPos pos) {
        for (EnumFacing facing : EnumFacing.values()) {
            BlockPos crystalPos = pos.offset(facing);

            if (isInteriorDecorationPos(crystalPos) && world.isAirBlock(crystalPos) && !isVacuumVisible(world, crystalPos)) {
                Block crystal = getRandomCrystal(world.rand);
                IBlockState state = crystal.getStateFromMeta(1 + world.rand.nextInt(3));
                world.setBlockState(crystalPos, state, UPDATE_FLAGS);
                break;
            }
        }
    }

    protected static void generateStrangeCrystal(World world, BlockPos pos) {
        for (EnumFacing facing : EnumFacing.values()) {
            BlockPos crystalPos = pos.offset(facing);

            if (!isInteriorDecorationPos(crystalPos) || world.isOutsideBuildHeight(crystalPos) || !world.isAirBlock(crystalPos) || isVacuumVisible(world, crystalPos)) {
                continue;
            }

            if (!world.getBlockState(pos).isSideSolid(world, pos, facing)) {
                continue;
            }

            IBlockState state = TABlocks.STRANGE_CRYSTAL.getDefaultState().withProperty(IDirectionalBlock.DIRECTION, facing);
            world.setBlockState(crystalPos, state, UPDATE_FLAGS);
            break;
        }
    }

    protected static void generateUrn(World world, BlockPos pos) {
        if (!world.isAirBlock(pos.up()) || isVacuumVisible(world, pos.up())) {
            return;
        }

        world.setBlockState(pos, ANCIENT_PILLAR, UPDATE_FLAGS);
        float chance = world.rand.nextFloat();
        IUrnType.UrnType type;

        if (chance < 0.025F) {
            type = IUrnType.UrnType.URN_RARE;
        } else if (chance < 0.10F) {
            type = IUrnType.UrnType.URN_UNCOMMON;
        } else {
            type = IUrnType.UrnType.URN_COMMON;
        }

        world.setBlockState(pos.up(), TABlocks.URN.getDefaultState().withProperty(IUrnType.URN_TYPE, type), UPDATE_FLAGS);
    }

    protected static Block getRandomCrystal(Random random) {
        switch (random.nextInt(7)) {
            case 0:
                return BlocksTC.crystalAir;
            case 1:
                return BlocksTC.crystalFire;
            case 2:
                return BlocksTC.crystalWater;
            case 3:
                return BlocksTC.crystalEarth;
            case 4:
                return BlocksTC.crystalOrder;
            case 5:
                return BlocksTC.crystalEntropy;
            default:
                return BlocksTC.crystalTaint;
        }
    }

    private static boolean isDecorationStone(IBlockState state) {
        return state.equals(ANCIENT_STONE) || state.equals(CRUSTED_STONE);
    }

    protected static boolean isTouchingAncientStone(World world, BlockPos pos) {
        for (EnumFacing facing : EnumFacing.values()) {
            IBlockState state = world.getBlockState(pos.offset(facing));

            if (state.equals(ANCIENT_STONE)
                    || state.equals(ANCIENT_ROCK)
                    || state.equals(ELDRITCH_TILE)
                    || state.equals(ANCIENT_BRICKS)
                    || state.equals(ANCIENT_DOORWAY)
                    || state.equals(ANCIENT_RUNES)
                    || state.equals(ANCIENT_TILE)
                    || state.equals(ANCIENT_GLYPHS)
                    || state.equals(KNOWLEDGE_GLYPHED_STONE)
                    || state.equals(ANCIENT_LIGHT)
                    || state.equals(ANCIENT_PILLAR)
                    || state.equals(RUNE_TRAP)
                    || state.equals(SMOOTH_ANCIENT_BRICKS)
                    || state.equals(CRUSTED_STONE)
                    || state.equals(GLOWING_CRUSTED_STONE)
                    || state.equals(VOID_STONE)) {
                return true;
            }
        }

        return false;
    }

    protected static boolean isVacuumVisible(World world, BlockPos pos) {
        for (EnumFacing facing : EnumFacing.VALUES) {
            for (int distance = 1; distance <= 4; ++distance) {
                BlockPos target = pos.offset(facing, distance);
                if (world.isOutsideBuildHeight(target) || !world.isBlockLoaded(target)) {
                    break;
                }

                IBlockState state = world.getBlockState(target);
                if (state.getBlock() == ModBlocksOL.STARFIELD) {
                    if (state.getValue(BlockStarfield.EXPOSED)) {
                        return true;
                    }

                    break;
                }

                if (state.getBlock() instanceof BlockVacuum) {
                    return true;
                }

                if (!world.isAirBlock(target)) {
                    break;
                }
            }
        }

        return false;
    }

    public static void processPunctures(World world, int cx, int cz) {
        Map<BlockPos, IBlockState> positions = punctures.remove(world);
        if (positions == null) return;
        BlockStarfield starfield = ModBlocksOL.STARFIELD;
        Set<BlockPos> backing = new LinkedHashSet<>();
        Set<BlockPos> openings = new LinkedHashSet<>();
        Set<BlockPos> valid = new HashSet<>();

        for (BlockPos pos : positions.keySet()) {
            if (!inChunk(pos, cx, cz) || !world.isAirBlock(pos)) continue;
            for (EnumFacing face : EnumFacing.VALUES) {
                BlockPos rock = pos.offset(face);
                BlockPos outer = rock.offset(face);
                BlockPos inside = pos.offset(face.getOpposite());

                if (!inChunk(inside, cx, cz) || world.isOutsideBuildHeight(inside) || !world.isAirBlock(inside) || positions.containsKey(inside)) {
                    continue;
                }
                if (!inChunk(rock, cx, cz) || !inChunk(outer, cx, cz) || world.isOutsideBuildHeight(outer)) continue;
                if ((world.getBlockState(rock).equals(ANCIENT_ROCK) || world.getBlockState(rock).equals(SMOOTH_ANCIENT_BRICKS)) && world.getBlockState(outer).getBlock() == starfield) {
                    valid.add(pos);
                    openings.add(rock);
                    backing.add(outer);
                    break;
                }
            }
        }

        for (Map.Entry<BlockPos, IBlockState> entry : positions.entrySet()) {
            BlockPos pos = entry.getKey();

            if (!inChunk(pos, cx, cz) || valid.contains(pos) || openings.contains(pos) || !world.isAirBlock(pos))
                continue;
            IBlockState previous = entry.getValue();

            if (previous.equals(VOID_STONE) || previous.getBlock() == Blocks.AIR) {
                previous = ANCIENT_STONE;
            }

            world.setBlockState(pos, previous, UPDATE_FLAGS);
        }

        for (BlockPos pos : openings) {
            world.setBlockState(pos, Blocks.AIR.getDefaultState(), UPDATE_FLAGS);
        }

        for (BlockPos pos : backing) {
            starfield.updateExposure(world, pos);
            starfield.checkExposure(world, pos);
        }
    }

    private static boolean inChunk(BlockPos pos, int cx, int cz) {
        return (pos.getX() >> 4) == cx && (pos.getZ() >> 4) == cz;
    }

    public static void clearDecorations(World world) {
        punctures.remove(world);
        decoCommon.remove(world);
        decoUrn.remove(world);
        crabSpawner.remove(world);
    }

    public static void genObelisk(World world, BlockPos pos) {
        GenObelisk.generate(world, pos);
    }
}
