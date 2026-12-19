package mod.emt.outerlands.network.packets;

import io.netty.buffer.ByteBuf;
import mod.emt.outerlands.client.fx.FXEldritchLightning;
import net.minecraft.client.Minecraft;
import net.minecraft.util.SoundCategory;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import thaumcraft.common.lib.SoundsTC;

public class PacketFXRuneTrap implements IMessage {
    private float x, y, z;
    private float tx, ty, tz;

    public PacketFXRuneTrap() {
    }

    public PacketFXRuneTrap(float x, float y, float z, float tx, float ty, float tz) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.tx = tx;
        this.ty = ty;
        this.tz = tz;
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeFloat(x);
        buf.writeFloat(y);
        buf.writeFloat(z);
        buf.writeFloat(tx);
        buf.writeFloat(ty);
        buf.writeFloat(tz);
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        x = buf.readFloat();
        y = buf.readFloat();
        z = buf.readFloat();
        tx = buf.readFloat();
        ty = buf.readFloat();
        tz = buf.readFloat();
    }

    public static class Handler implements IMessageHandler<PacketFXRuneTrap, IMessage> {
        @Override
        @SideOnly(Side.CLIENT)
        public IMessage onMessage(PacketFXRuneTrap msg, MessageContext ctx) {
            Minecraft.getMinecraft().addScheduledTask(() -> {
                if (Minecraft.getMinecraft().world == null) {
                    return;
                }

                Minecraft.getMinecraft().effectRenderer.addEffect(new FXEldritchLightning(Minecraft.getMinecraft().world, msg.x, msg.y, msg.z, msg.tx, msg.ty, msg.tz));
                Minecraft.getMinecraft().world.playSound(msg.x, msg.y, msg.z, SoundsTC.zap, SoundCategory.BLOCKS, 0.1F, 1.0F + Minecraft.getMinecraft().world.rand.nextFloat() * 0.2F, false);
            });

            return null;
        }
    }
}