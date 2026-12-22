package mod.emt.outerlands.event;

import mod.emt.outerlands.OuterLands;
import mod.emt.outerlands.registry.ModDimensionsOL;
import net.minecraft.entity.EntityLivingBase;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import thecodex6824.thaumicaugmentation.api.TAItems;
import thecodex6824.thaumicaugmentation.common.entity.EntityTAEldritchGolem;
import thecodex6824.thaumicaugmentation.common.entity.EntityTAEldritchWarden;

@Mod.EventBusSubscriber(modid = OuterLands.MOD_ID)
public class DropEventHandler {
    @SubscribeEvent
    public static void onLivingDrops(LivingDropsEvent event) {
        EntityLivingBase entity = event.getEntityLiving();

        if (entity.world.provider.getDimension() == ModDimensionsOL.OUTER_LANDS.getId()) {
            if (entity instanceof EntityTAEldritchGolem || entity instanceof EntityTAEldritchWarden) {
                event.getDrops().removeIf(drop -> drop.getItem().getItem() == TAItems.RESEARCH_NOTES);
            }
        }
    }
}
