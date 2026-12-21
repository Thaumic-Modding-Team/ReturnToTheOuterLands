package mod.emt.outerlands.network.packets;

import io.netty.buffer.ByteBuf;
import mod.emt.outerlands.client.ClientSinisterLodestoneData;
import net.minecraft.client.Minecraft;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;

public class PacketSinisterLodestoneUpdate implements IMessage {
    private int dimension;

    @Nullable
    private BlockPos position;

    public PacketSinisterLodestoneUpdate() {
    }

    public PacketSinisterLodestoneUpdate(int dimension, @Nullable BlockPos position) {
        this.dimension = dimension;
        this.position = position;
    }

    @Override
    public void toBytes(ByteBuf buffer) {
        buffer.writeInt(dimension);
        buffer.writeBoolean(position != null);

        if (position != null) {
            buffer.writeLong(position.toLong());
        }
    }

    @Override
    public void fromBytes(ByteBuf buffer) {
        dimension = buffer.readInt();
        position = buffer.readBoolean() ? BlockPos.fromLong(buffer.readLong()) : null;
    }

    public static class Handler implements IMessageHandler<PacketSinisterLodestoneUpdate, IMessage> {
        @SideOnly(Side.CLIENT)
        @Override
        public IMessage onMessage(PacketSinisterLodestoneUpdate message, MessageContext ctx) {
            Minecraft.getMinecraft().addScheduledTask(() -> ClientSinisterLodestoneData.updateTarget(message.dimension, message.position));
            return null;
        }
    }
}
