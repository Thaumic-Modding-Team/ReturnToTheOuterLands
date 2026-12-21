package mod.emt.outerlands.dimension.gen.labyrinth.boss.rooms;

import mod.emt.outerlands.dimension.gen.labyrinth.boss.BossRoomBase;
import mod.emt.outerlands.dimension.gen.labyrinth.boss.BossRoomContext;
import mod.emt.outerlands.registry.ModBlocksOL;
import net.minecraft.block.BlockStairs;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLiving;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.storage.loot.LootContext;
import net.minecraft.world.storage.loot.LootTable;
import thaumcraft.api.blocks.BlocksTC;
import thaumcraft.common.tiles.crafting.TilePedestal;
import thecodex6824.thaumicaugmentation.api.TALootTables;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class BossRoomWarden extends BossRoomBase {
    @Override
    public boolean generate(BossRoomContext context) {
        World world = context.getWorld();
        BlockPos lockPos = context.getLockPos();
        BlockPos center = context.getCenter();
        EnumFacing forward = context.getForward();
        EnumFacing sideways = context.getSideways();

        // Walls
        generateBrickWalls(world, center);

        // Pathway
        for (int depth = -11; depth <= 4; ++depth) {
            for (int width = -2; width <= 2; ++width) {
                BlockPos floor = center.offset(forward, depth).offset(sideways, width).down();
                IBlockState state = Math.abs(width) == 2 ? ANCIENT_RUNES : SMOOTH_ANCIENT_BRICKS;
                world.setBlockState(floor, state, 2);
            }
        }

        // Obelisks + Loot
        for (int side = -8; side <= 8; side += 16) {
            for (int depth : new int[]{-3, 8}) {
                BlockPos obelisk = center.offset(sideways, side).offset(forward, depth);
                generateObelisk(world, obelisk);
                generateObeliskLoot(world, obelisk);
            }
        }

        // Ancient Pedestals
        for (int side = -4; side <= 4; side += 8) {
            for (int depth : new int[]{-7, 0}) {
                BlockPos pedestal = center.offset(sideways, side).offset(forward, depth);
                generatePedestalLoot(world, pedestal);
            }
        }

        // Platform
        BlockPos sanctuary = center.offset(forward, 8);
        generatePlatform(world, sanctuary, forward);

        // Scattered Loot
        generateScatteredLoot(context);

        // Spawn Boss
        EntityLiving boss = createBoss(context);

        if (boss == null) {
            return false;
        }

        return spawnBoss(world, boss, sanctuary.up(2), lockPos, center);
    }

    private static void generateObeliskLoot(World world, BlockPos pos) {
        for (int a = -1; a <= 1; a += 2) {
            for (int b = -1; b <= 1; b += 2) {
                BlockPos lootPos = pos.add(a, 0, b);
                if (world.isAirBlock(lootPos) && world.rand.nextFloat() < 0.90F) {
                    float rarity = world.rand.nextFloat();
                    int type = rarity < 0.2F ? 2 : rarity < 0.4F ? 1 : 0;
                    placeUrn(world, lootPos, type);
                }
            }
        }
    }

    private static void generatePedestalLoot(World world, BlockPos pos) {
        world.setBlockState(pos, BlocksTC.pedestalAncient.getDefaultState(), 2);
        TileEntity tile = world.getTileEntity(pos);

        if (tile instanceof TilePedestal && world instanceof WorldServer) {
            LootTable table = world.getLootTableManager().getLootTableFromLocation(world.rand.nextFloat() < 0.25F ? TALootTables.PEDESTAL_RARE : TALootTables.PEDESTAL_UNCOMMON);
            LootContext context = new LootContext.Builder((WorldServer) world).build();
            List<ItemStack> loot = table.generateLootForPools(world.rand, context);

            if (!loot.isEmpty()) {
                ((TilePedestal) tile).setInventorySlotContents(0, loot.get(0));
            }
        }
    }

    private static void generatePlatform(World world, BlockPos center, EnumFacing forward) {
        EnumFacing sideways = forward.rotateY();

        for (int width = -3; width <= 3; ++width) {
            for (int depth = -2; depth <= 2; ++depth) {
                BlockPos pos = center.offset(sideways, width).offset(forward, depth);
                world.setBlockState(pos, ANCIENT_STONE, 2);
                IBlockState state = Math.abs(width) == 3 || Math.abs(depth) == 2 ? ANCIENT_RUNES : SMOOTH_ANCIENT_BRICKS;
                world.setBlockState(pos.up(), state, 2);
            }
        }

        // Stairs
        IBlockState stairs = ANCIENT_STAIRS.withProperty(BlockStairs.FACING, forward).withProperty(BlockStairs.HALF, BlockStairs.EnumHalf.BOTTOM);

        for (int width = -2; width <= 2; ++width) {
            BlockPos step = center.offset(sideways, width).offset(forward, -3);
            world.setBlockState(step, ANCIENT_STONE, 2);
            world.setBlockState(step.up(), stairs, 2);
            world.setBlockState(step.offset(forward, -1), stairs, 2);
        }

        world.setBlockState(center.up(), GLOWING_CRUSTED_STONE, 2);

        // Totems
        BlockPos top = center.up(2);
        generateTotem(world, top.offset(sideways, -3).offset(forward, 2), 4, ModBlocksOL.ELDRITCH_TOTEM_WRATH.getDefaultState());
        generateTotem(world, top.offset(sideways, 3).offset(forward, 2), 4, ModBlocksOL.ELDRITCH_TOTEM_DEITY.getDefaultState());
        generateTotem(world, top.offset(sideways, -3).offset(forward, -2), 2, ModBlocksOL.ELDRITCH_TOTEM_WISDOM.getDefaultState());
        generateTotem(world, top.offset(sideways, 3).offset(forward, -2), 2, ModBlocksOL.ELDRITCH_TOTEM_GUARDIAN.getDefaultState());
    }

    private static void generateScatteredLoot(BossRoomContext context) {
        World world = context.getWorld();
        BlockPos center = context.getCenter();
        EnumFacing forward = context.getForward();
        EnumFacing sideways = context.getSideways();
        List<BlockPos> positions = new ArrayList<>();

        for (int width = -11; width <= 11; ++width) {
            for (int depth = -11; depth <= 11; ++depth) {
                // Pathway
                if (Math.abs(width) <= 2 && depth <= 4) {
                    continue;
                }

                // Platform and Stairs
                if (Math.abs(width) <= 3 && depth >= 4 && depth <= 10) {
                    continue;
                }

                // Obelisks
                if (Math.abs(Math.abs(width) - 8) <= 1 && (Math.abs(depth + 3) <= 1 || Math.abs(depth - 8) <= 1)) {
                    continue;
                }

                BlockPos pos = center.offset(sideways, width).offset(forward, depth);
                if (world.isAirBlock(pos)) {
                    positions.add(pos);
                }
            }
        }

        Collections.shuffle(positions, world.rand);
        int attempts = Math.min(24, positions.size());

        for (int i = 0; i < attempts; ++i) {
            BlockPos pos = positions.get(i);

            if (world.rand.nextFloat() >= 0.25F) {
                continue;
            }

            float rarity = world.rand.nextFloat();
            int type = rarity < 0.1F ? 2 : rarity < 0.3F ? 1 : 0;
            placeUrn(world, pos, type);
        }
    }

    private static void generateTotem(World world, BlockPos pos, int height, IBlockState head) {
        IBlockState pole = ModBlocksOL.ELDRITCH_TOTEM_POLE.getDefaultState();

        for (int y = 0; y < height - 1; ++y) {
            world.setBlockState(pos.up(y), pole, 2);
        }

        world.setBlockState(pos.up(height - 1), head, 2);
    }
}
