package mod.emt.outerlands.network.packets;

import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import thaumcraft.client.fx.FXDispatcher;

import java.util.Random;

public class PacketFXCultistPortal implements IMessage {
    private double posX;
    private double posY;
    private double posZ;
    private double width;
    private double height;

    public PacketFXCultistPortal() {
    }

    public PacketFXCultistPortal(double posX, double posY, double posZ, double width, double height) {
        this.posX = posX;
        this.posY = posY;
        this.posZ = posZ;
        this.width = width;
        this.height = height;
    }

    @Override
    public void toBytes(ByteBuf buffer) {
        buffer.writeDouble(posX);
        buffer.writeDouble(posY);
        buffer.writeDouble(posZ);
        buffer.writeDouble(width);
        buffer.writeDouble(height);
    }

    @Override
    public void fromBytes(ByteBuf buffer) {
        posX = buffer.readDouble();
        posY = buffer.readDouble();
        posZ = buffer.readDouble();
        width = buffer.readDouble();
        height = buffer.readDouble();
    }

    public static class Handler implements IMessageHandler<PacketFXCultistPortal, IMessage> {
        @SideOnly(Side.CLIENT)
        @Override
        public IMessage onMessage(PacketFXCultistPortal message, MessageContext ctx) {
            Minecraft.getMinecraft().addScheduledTask(() -> {
                World world = Minecraft.getMinecraft().world;

                if (world == null) {
                    return;
                }

                Random random = world.rand;

                for (int i = 0; i < 20; i++) {
                    double motionX = random.nextGaussian() * 0.05D;
                    double motionY = random.nextGaussian() * 0.05D;
                    double motionZ = random.nextGaussian() * 0.05D;
                    FXDispatcher.GenPart particle = new FXDispatcher.GenPart();
                    particle.age = 10 + random.nextInt(10);
                    particle.alpha = new float[]{0.8F, 0.8F};
                    particle.grid = 32;
                    particle.layer = 1;
                    particle.partInc = 1;
                    particle.partNum = 5;
                    particle.partStart = 337;
                    float scale = (float) (3.0F + random.nextGaussian() * 2.0F);
                    particle.scale = new float[]{scale, scale};
                    particle.redEnd = 0.6F;
                    particle.greenEnd = 0.0F;
                    particle.blueEnd = 0.0F;
                    double x = message.posX + random.nextFloat() * message.width * 2.0D - message.width + motionX * 2.0D;
                    double y = message.posY + random.nextFloat() * message.height + motionY * 2.0D;
                    double z = message.posZ + random.nextFloat() * message.width * 2.0D - message.width + motionZ * 2.0D;
                    FXDispatcher.INSTANCE.drawGenericParticles(x, y, z, motionX, motionY, motionZ, particle);
                }
            });

            return null;
        }
    }
}