package mod.emt.outerlands.event;

import mod.emt.outerlands.OuterLands;
import mod.emt.outerlands.blocks.BlockEldritchPortal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.RayTraceResult;
import net.minecraftforge.client.event.DrawBlockHighlightEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
@Mod.EventBusSubscriber(modid = OuterLands.MOD_ID, value = Side.CLIENT)
public class PortalBlockEventHandler {
    @SubscribeEvent
    public static void onDrawBlockHighlight(DrawBlockHighlightEvent event) {
        EntityPlayer player = event.getPlayer();
        RayTraceResult target = event.getTarget();

        if (player.capabilities.isCreativeMode || target == null || target.typeOfHit != RayTraceResult.Type.BLOCK) {
            return;
        }

        if (player.world.getBlockState(target.getBlockPos()).getBlock() instanceof BlockEldritchPortal) {
            event.setCanceled(true);
        }
    }
}
