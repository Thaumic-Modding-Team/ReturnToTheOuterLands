package mod.emt.outerlands.event;

import mod.emt.outerlands.OuterLands;
import mod.emt.outerlands.registry.ModDimensionsOL;
import mod.emt.outerlands.registry.ModBlocksOL;

import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.monster.IMob;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import net.minecraftforge.event.entity.living.LivingSpawnEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.Event;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import thaumcraft.api.blocks.BlocksTC;

import thaumcraft.common.entities.monster.EntityEldritchGuardian;
import thecodex6824.thaumicaugmentation.api.TABlocks;
import thecodex6824.thaumicaugmentation.api.block.property.ITAStoneType;
import thecodex6824.thaumicaugmentation.api.block.property.ITAStoneType.StoneType;
import thecodex6824.thaumicaugmentation.common.entity.EntityTAEldritchGuardian;

// Restricts excessive Eldritch Guardian spawns
@Mod.EventBusSubscriber(modid = OuterLands.MOD_ID)
public class SpawnRestrictionsEvent {
    @SubscribeEvent
    public static void onCheckSpawn(LivingSpawnEvent.CheckSpawn event) {
        World world = event.getWorld();

        if (world.isRemote || world.provider.getDimension() != ModDimensionsOL.OUTER_LANDS_ID) {
            return;
        }

        if (event.isSpawner()) {
            return;
        }

        if (!(event.getEntityLiving() instanceof IMob)) {
            return;
        }

        if (event.getEntityLiving() instanceof EntityTAEldritchGuardian) {
            if (hasNearbyGuardian(world, event.getX(), event.getY(), event.getZ())) {
                event.setResult(Event.Result.DENY);
                return;
            }
        }

        BlockPos pos = new BlockPos(event.getX(), event.getY(), event.getZ());
        IBlockState floor = world.getBlockState(pos.down());

        if (isNonSpawnableStone(floor)) {
            event.setResult(Event.Result.DENY);
        }
    }

    private static boolean hasNearbyGuardian(World world, double x, double y, double z) {
        AxisAlignedBB bounds = new AxisAlignedBB(x, y, z, x + 1.0D, y + 1.0D, z + 1.0D).grow(16.0D, 16.0D, 16.0D);
        return !world.getEntitiesWithinAABB(EntityEldritchGuardian.class, bounds).isEmpty();
    }

    private static boolean isNonSpawnableStone(IBlockState state) {
        if (state.getBlock() == ModBlocksOL.STARFIELD || state.getBlock() == BlocksTC.stoneEldritchTile || state.getBlock() == BlocksTC.stoneAncientDoorway) {
            return true;
        }

        if (state.getBlock() == TABlocks.STONE) {
            StoneType type = state.getValue(ITAStoneType.STONE_TYPE);

            switch (type) {
                case STONE_VOID:
                case ANCIENT_COBBLESTONE:
                case ANCIENT_GLYPHS:
                case ANCIENT_PILLAR:
                case ANCIENT_LIGHT:
                    return true;
                default:
                    return false;
            }
        }

        return false;
    }
}