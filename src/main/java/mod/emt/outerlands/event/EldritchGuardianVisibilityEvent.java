package mod.emt.outerlands.event;

import mod.emt.outerlands.OuterLands;
import mod.emt.outerlands.registry.ModDimensionsOL;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.Event;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import thecodex6824.thaumicaugmentation.api.event.EntityInOuterLandsEvent;

@Mod.EventBusSubscriber(modid = OuterLands.MOD_ID)
public class EldritchGuardianVisibilityEvent {
    @SuppressWarnings("deprecation")
    @SubscribeEvent
    public static void onEntityInOuterLands(EntityInOuterLandsEvent event) {
        if (event.getEntity().world.provider.getDimension() == ModDimensionsOL.OUTER_LANDS.getId()) {
            event.setResult(Event.Result.ALLOW);
        }
    }
}