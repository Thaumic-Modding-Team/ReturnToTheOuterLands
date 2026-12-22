package mod.emt.outerlands.event;

import mod.emt.outerlands.OuterLands;
import mod.emt.outerlands.config.OuterLandsConfig;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.text.Style;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import thaumcraft.api.capabilities.IPlayerKnowledge;
import thaumcraft.api.capabilities.ThaumcraftCapabilities;

@Mod.EventBusSubscriber(modid = OuterLands.MOD_ID)
public class ResearchHandlerEvent {
    @SubscribeEvent
    public static void checkResearch(TickEvent.PlayerTickEvent event) {
        if(event.player.ticksExisted % 40 == 0 && event.player instanceof EntityPlayerMP && event.player.dimension == OuterLandsConfig.settings.dimensionId) {
            EntityPlayerMP player = (EntityPlayerMP) event.player;
            if(!ThaumcraftCapabilities.knowsResearchStrict(player, "m_OUTER_LANDS")) {
                IPlayerKnowledge knowledge = ThaumcraftCapabilities.getKnowledge(player);
                if(knowledge.addResearch("m_OUTER_LANDS")) {
                    knowledge.sync(player);
                    player.sendStatusMessage(new TextComponentTranslation("chat.outerlands:entered_the_outer_lands").setStyle(new Style().setColor(TextFormatting.DARK_PURPLE)), true);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onBossDeath(LivingDeathEvent event) {
        if (!event.getEntityLiving().world.isRemote && event.getEntityLiving().dimension == OuterLandsConfig.settings.dimensionId && event.getEntityLiving().getEntityData().getBoolean("OuterLandsBoss") && event.getSource().getTrueSource() instanceof EntityPlayerMP) {
            EntityPlayerMP player = (EntityPlayerMP) event.getSource().getTrueSource();
            IPlayerKnowledge knowledge = ThaumcraftCapabilities.getKnowledge(player);
            if (knowledge.addResearch("m_OUTER_LANDS_BOSS")) {
                knowledge.sync(player);
                player.sendStatusMessage(new TextComponentTranslation("chat.outerlands:boss_defeated").setStyle(new Style().setColor(TextFormatting.DARK_PURPLE)), true);
            }
        }
    }
}