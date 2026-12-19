package mod.emt.outerlands.dimension.ambience;

import mod.emt.outerlands.OuterLands;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.MusicTicker;
import net.minecraftforge.client.EnumHelperClient;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import thecodex6824.thaumicaugmentation.ThaumicAugmentation;
import thecodex6824.thaumicaugmentation.api.TASounds;
import thecodex6824.thaumicaugmentation.client.event.IClientResourceReloadDispatcher;
import thecodex6824.thaumicaugmentation.common.util.IResourceReloadDispatcher;

@SideOnly(Side.CLIENT)
@Mod.EventBusSubscriber(value = Side.CLIENT, modid = OuterLands.MOD_ID)
public class OuterLandsSoundEventHandler {
    public static MusicTicker.MusicType OUTER_LANDS_AMBIENCE;
    private static OuterLandsSoundTicker outerLandsSound = null;

    public static void init() {
        OUTER_LANDS_AMBIENCE = EnumHelperClient.addMusicType(OuterLands.MOD_ID + ":outer_lands_ambience",
                TASounds.EMPTINESS_AMBIENCE, Integer.MAX_VALUE - 1, Integer.MAX_VALUE);
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.START) {
            if (outerLandsSound == null) {
                outerLandsSound = new OuterLandsSoundTicker(Minecraft.getMinecraft());
                IResourceReloadDispatcher dispatcher = ThaumicAugmentation.proxy.getResourceReloadDispatcher();
                if (dispatcher instanceof IClientResourceReloadDispatcher) {
                    ((IClientResourceReloadDispatcher) dispatcher).registerListener(outerLandsSound);
                }
            }

            outerLandsSound.update();
        }
    }
}