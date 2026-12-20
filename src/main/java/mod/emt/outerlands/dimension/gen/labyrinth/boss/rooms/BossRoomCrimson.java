package mod.emt.outerlands.dimension.gen.labyrinth.boss.rooms;

import mod.emt.outerlands.dimension.gen.labyrinth.boss.BossRoomBase;
import mod.emt.outerlands.dimension.gen.labyrinth.boss.BossRoomContext;
import net.minecraft.block.BlockSlab;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLiving;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import thaumcraft.api.blocks.BlocksTC;
import thaumcraft.common.entities.monster.boss.EntityCultistPortalGreater;
import thaumcraft.common.entities.monster.cult.EntityCultistPortalLesser;
import thaumcraft.common.tiles.misc.TileBanner;

public final class BossRoomCrimson extends BossRoomBase {
    private static final String[] CRIMSON_SYMBOL = {
            "0000000",
            "0111110",
            "0010100",
            "0110110",
            "0010100",
            "0110110",
            "0000000"
    };

    @Override
    public boolean generate(BossRoomContext context) {
        World world = context.getWorld();
        BlockPos center = context.getCenter();

        generateFloor(context);
        generateGlyphPillars(world, center);
        generatePillarWalls(world, center);
        generateLoot(world, center);

        // Spawn Boss
        EntityLiving boss = createBoss(context);

        if (boss == null) {
            return false;
        }

        if (boss instanceof EntityCultistPortalLesser || boss instanceof EntityCultistPortalGreater) {
            boss.setLocationAndAngles(center.getX() + 0.5D, center.getY(), center.getZ() + 0.5D, context.getEntranceYaw(), 0.0F);
            boss.rotationYawHead = boss.rotationYaw;
            boss.renderYawOffset = boss.rotationYaw;
            boss.enablePersistence();
            return world.spawnEntity(boss);
        }

        return spawnBoss(world, boss, center, context.getLockPos(), null);
    }

    private static void generateFloor(BossRoomContext context) {
        World world = context.getWorld();

        for (int x = -11; x <= 11; ++x) {
            for (int z = -11; z <= 11; ++z) {
                int ax = Math.abs(x);
                int az = Math.abs(z);
                int distance = Math.max(ax, az);
                int diagonal = ax + az;
                IBlockState state = ANCIENT_ROCK;

                // Symbol
                if (distance <= 3) {
                    state = CRIMSON_SYMBOL[3 - z].charAt(x + 3) == '1' ? ANCIENT_TILE : ELDRITCH_TILE;
                }

                // Pathways
                else if (isPathway(x, z)) {
                    state = ELDRITCH_TILE;
                }

                // Eldritch Tiles
                else if (distance <= 10 && diagonal <= 15 && (distance == 10 || diagonal == 15)) {
                    state = ELDRITCH_TILE;
                }

                // Ancient Tiles
                else if (distance <= 6 && diagonal <= 9 && (distance == 6 || diagonal == 9)) {
                    state = ANCIENT_TILE;
                }

                world.setBlockState(context.getRelativePos(x, -1, z), state, 2);
            }
        }
    }

    private static void generateLoot(World world, BlockPos center) {
        for (int x : new int[]{-10, 10}) {
            for (int z : new int[]{-10, 10}) {
                for (int i = 0; i < 3; ++i) {
                    BlockPos pos = center.add(x - Integer.signum(x) * i, 0, z);

                    if (!world.isAirBlock(pos) || world.rand.nextFloat() >= 0.75F) {
                        continue;
                    }

                    float rarity = world.rand.nextFloat();
                    int type = rarity < 0.1F ? 2 : rarity < 0.4F ? 1 : 0;

                    if (world.rand.nextBoolean()) {
                        placeCrate(world, pos, type);
                    } else {
                        placeUrn(world, pos, type);
                    }
                }
            }
        }
    }

    private static void generateGlyphPillars(World world, BlockPos center) {
        IBlockState lowerSlab = BlocksTC.slabAncient.getDefaultState().withProperty(BlockSlab.HALF, BlockSlab.EnumBlockHalf.BOTTOM);
        IBlockState upperSlab = BlocksTC.slabAncient.getDefaultState().withProperty(BlockSlab.HALF, BlockSlab.EnumBlockHalf.TOP);
        IBlockState redNitor = BlocksTC.nitor.get(EnumDyeColor.RED).getDefaultState();

        for (int a = 0; a < 5; ++a) {
            for (int b = 0; b < 5; ++b) {
                int x = -8 + b * 4;
                int z = -8 + a * 4;

                boolean outerPillar = Math.abs(x) == 8 || Math.abs(z) == 8;
                boolean innerPillar = Math.abs(x) == 4 && Math.abs(z) == 4;

                if ((!outerPillar && !innerPillar) || isPathway(x, z)) {
                    continue;
                }

                BlockPos pillar = center.add(x, 0, z);
                int offset = outerPillar ? 1 : 0;

                if (outerPillar) {
                    world.setBlockState(pillar, ANCIENT_RUNES, 2);
                    world.setBlockState(pillar.up(8), ANCIENT_RUNES, 2);
                }

                // Floor
                world.setBlockState(pillar.up(offset), KNOWLEDGE_GLYPHED_STONE, 2);
                world.setBlockState(pillar.up(offset + 1), lowerSlab, 2);

                // Ceiling
                world.setBlockState(pillar.up(8 - offset), KNOWLEDGE_GLYPHED_STONE, 2);
                world.setBlockState(pillar.up(7 - offset), upperSlab, 2);

                // Nitor
                if (innerPillar || (outerPillar && (a + b) % 2 == 0)) {
                    world.setBlockState(pillar.up(offset + 2), redNitor, 2);
                }
            }
        }
    }

    private static void generateCrimsonBanner(World world, BlockPos pos, EnumFacing facing) {
        world.setBlockState(pos, BlocksTC.bannerCrimsonCult.getDefaultState(), 2);
        TileEntity tile = world.getTileEntity(pos);

        if (tile instanceof TileBanner) {
            TileBanner banner = (TileBanner) tile;
            banner.setBannerFacing((byte) (facing.getHorizontalIndex() * 4));
            banner.setWall(true);
            banner.markDirty();
            IBlockState state = world.getBlockState(pos);
            world.notifyBlockUpdate(pos, state, state, 2);
        }
    }

    private static void generatePillarWalls(World world, BlockPos center) {
        for (EnumFacing facing : EnumFacing.HORIZONTALS) {
            EnumFacing sideways = facing.rotateY();
            BlockPos wall = center.offset(facing, 13);

            for (int offset : new int[]{-10, -5, 0, 5, 10}) {
                BlockPos base = wall.offset(sideways, offset);

                if (!hasWallBacking(world, base)) {
                    continue;
                }

                // Pillars
                for (int y = 0; y <= 8; ++y) {
                    BlockPos pos = base.up(y);

                    if (world.getBlockState(pos).equals(ANCIENT_ROCK)) {
                        world.setBlockState(pos, ANCIENT_PILLAR, 2);
                    }
                }

                // Banners
                BlockPos bannerPos = base.offset(facing.getOpposite()).up(5);

                if (world.isAirBlock(bannerPos)) {
                    generateCrimsonBanner(world, bannerPos, facing.getOpposite());
                }
            }
        }
    }

    private static boolean hasWallBacking(World world, BlockPos pos) {
        for (int y = 0; y <= 8; ++y) {
            if (!world.getBlockState(pos.up(y)).equals(ANCIENT_ROCK)) {
                return false;
            }
        }

        return true;
    }

    private static boolean isPathway(int x, int z) {
        int ax = Math.abs(x);
        int az = Math.abs(z);
        return Math.max(ax, az) <= 10 && (ax <= 1 || az <= 1);
    }
}
