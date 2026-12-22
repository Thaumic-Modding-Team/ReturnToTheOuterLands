package mod.emt.outerlands.event;

import com.invadermonky.thaumicapi.api.event.world.SustainTaintEvent;
import com.invadermonky.thaumicapi.api.event.world.TaintFibreSpreadEvent;
import mod.emt.outerlands.OuterLands;
import mod.emt.outerlands.registry.ModDimensionsOL;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

// Stops taint from decaying without nearby Taint Seeds
@Mod.EventBusSubscriber(modid = OuterLands.MOD_ID)
public class TaintEventHandler {
    @SubscribeEvent
    public static void onSustainTaint(SustainTaintEvent event) {
        if (event.getWorld().provider.getDimension() == ModDimensionsOL.OUTER_LANDS.getId()) {
            event.setCanSustainTaint(true);
        }
    }

    @SubscribeEvent
    public static void onTaintFibreSpread(TaintFibreSpreadEvent event) {
        if (event.getWorld().provider.getDimension() == ModDimensionsOL.OUTER_LANDS.getId()) {
            event.setResult(TaintFibreSpreadEvent.Result.DENY);
        }
    }
}
