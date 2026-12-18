package mod.emt.outerlands.registry;

import mod.emt.outerlands.OuterLands;
import mod.emt.outerlands.dimension.gen.labyrinth.boss.BossRoomRegistry;
import mod.emt.outerlands.dimension.gen.labyrinth.boss.rooms.*;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextFormatting;
import thaumcraft.common.entities.monster.boss.EntityCultistPortalGreater;
import thaumcraft.common.entities.monster.boss.EntityTaintacleGiant;
import thecodex6824.thaumicaugmentation.common.entity.EntityTAEldritchGolem;
import thecodex6824.thaumicaugmentation.common.entity.EntityTAEldritchWarden;

public final class ModBossRoomsOL {
    public static void registerBossRooms() {
        BossRoomRegistry.register(new ResourceLocation(OuterLands.MOD_ID, "eldritch_golem"), new BossRoomGolem(), EntityTAEldritchGolem::new, "tc.boss.golem", TextFormatting.DARK_PURPLE);
        BossRoomRegistry.register(new ResourceLocation(OuterLands.MOD_ID, "eldritch_warden"), new BossRoomWarden(), EntityTAEldritchWarden::new, "tc.boss.warden", TextFormatting.DARK_PURPLE);
        BossRoomRegistry.register(new ResourceLocation(OuterLands.MOD_ID, "greater_crimson_portal"), new BossRoomCrimson(), EntityCultistPortalGreater::new, "tc.boss.crimson", TextFormatting.RED);
        BossRoomRegistry.register(new ResourceLocation(OuterLands.MOD_ID, "giant_taintacle"), new BossRoomTaint(), EntityTaintacleGiant::new, "tc.boss.taint", TextFormatting.DARK_PURPLE);
    }
}