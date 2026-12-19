package mod.emt.outerlands.tiles;

import mod.emt.outerlands.network.PacketHandler;
import mod.emt.outerlands.network.packets.PacketFXRuneTrap;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ITickable;
import net.minecraft.world.EnumDifficulty;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import thaumcraft.api.ThaumcraftApi;
import thaumcraft.api.capabilities.IPlayerWarp;

public class TileRuneTrap extends TileEntity implements ITickable {
    private int count = 20;

    @Override
    public void update() {
        if (world == null || world.isRemote || world.getDifficulty() == EnumDifficulty.PEACEFUL) {
            return;
        }

        if (count-- > 0) {
            return;
        }

        count = 10 + world.rand.nextInt(25);

        EntityPlayer player = world.getClosestPlayer(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, 5.0D, true);
        if (player == null || !player.isEntityAlive()) {
            return;
        }

        player.hurtResistantTime = 0;
        player.attackEntityFrom(DamageSource.MAGIC, 2.0F);

        if (world.rand.nextBoolean()) {
            ThaumcraftApi.internalMethods.addWarpToPlayer(player, 1 + world.rand.nextInt(2), IPlayerWarp.EnumWarpType.TEMPORARY);
        }

        PacketHandler.INSTANCE.sendToAllAround(new PacketFXRuneTrap(pos.getX() + 0.5F, pos.getY() + 0.5F, pos.getZ() + 0.5F,
                        (float) player.posX, (float) (player.getEntityBoundingBox().minY + player.getEyeHeight()), (float) player.posZ),
                new NetworkRegistry.TargetPoint(world.provider.getDimension(), pos.getX(), pos.getY(), pos.getZ(), 32.0D));
    }
}