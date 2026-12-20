package mod.emt.outerlands.registry;

import mod.emt.outerlands.OuterLands;
import mod.emt.outerlands.config.OuterLandsConfig;
import mod.emt.outerlands.dimension.gen.labyrinth.boss.BossRoomBase;
import mod.emt.outerlands.dimension.gen.labyrinth.boss.BossRoomRegistry;
import mod.emt.outerlands.dimension.gen.labyrinth.boss.rooms.*;
import mod.emt.outerlands.utils.helpers.ConfigHelper;
import mod.emt.outerlands.utils.helpers.LogHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import thaumcraft.common.entities.monster.boss.EntityCultistPortalGreater;
import thaumcraft.common.entities.monster.boss.EntityTaintacleGiant;
import thecodex6824.thaumicaugmentation.common.entity.EntityTAEldritchGolem;
import thecodex6824.thaumicaugmentation.common.entity.EntityTAEldritchWarden;

import javax.annotation.Nullable;
import java.util.Locale;

public final class ModBossRoomsOL {
    public static void registerBossRooms() {
        if (OuterLandsConfig.settings.includeDefaultBosses) {
            registerDefaultBossRooms();
        } else {
            LogHelper.debug("Default bosses are disabled.");
        }

        ConfigHelper.initCustomBosses();
        registerCustomBossRooms();

        if (BossRoomRegistry.size() == 0) {
            LogHelper.warn("No valid boss entries found. Restoring default bosses.");
            registerDefaultBossRooms();
        }

        LogHelper.debug("Registered " + BossRoomRegistry.size() + " boss encounters.");
    }

    private static void registerDefaultBossRooms() {
        BossRoomRegistry.register(new ResourceLocation(OuterLands.MOD_ID, "eldritch_golem"), new BossRoomGolem(), EntityTAEldritchGolem::new, "tc.boss.golem", TextFormatting.DARK_PURPLE);
        BossRoomRegistry.register(new ResourceLocation(OuterLands.MOD_ID, "eldritch_warden"), new BossRoomWarden(), EntityTAEldritchWarden::new, "tc.boss.warden", TextFormatting.DARK_PURPLE);
        BossRoomRegistry.register(new ResourceLocation(OuterLands.MOD_ID, "giant_taintacle"), new BossRoomTaint(), EntityTaintacleGiant::new, "tc.boss.taint", TextFormatting.DARK_PURPLE);
        BossRoomRegistry.register(new ResourceLocation(OuterLands.MOD_ID, "greater_crimson_portal"), new BossRoomCrimson(), EntityCultistPortalGreater::new, "tc.boss.crimson", TextFormatting.RED);
    }

    private static void registerCustomBossRooms() {
        for (ConfigHelper.CustomBossList boss : ConfigHelper.CUSTOM_BOSS_LIST) {
            ResourceLocation id = new ResourceLocation(OuterLands.MOD_ID, "custom/" + boss.entityId.getNamespace() + "/" + boss.entityId.getPath() + "/" + boss.room.name().toLowerCase(Locale.ROOT));

            switch (boss.room) {
                case ELDRITCH_GOLEM:
                    BossRoomRegistry.register(id, new BossRoomGolem(), world -> createBoss(world, boss.entityId), boss.translation, boss.color.formatting);
                    break;
                case ELDRITCH_WARDEN:
                    BossRoomRegistry.register(id, new BossRoomWarden(), world -> createBoss(world, boss.entityId), boss.translation, boss.color.formatting);
                    break;
                case GENERIC:
                    BossRoomRegistry.register(id, new BossRoomBase(), world -> createBoss(world, boss.entityId), boss.translation, boss.color.formatting);
                    break;
                case GREATER_CRIMSON_PORTAL:
                    BossRoomRegistry.register(id, new BossRoomCrimson(), world -> createBoss(world, boss.entityId), boss.translation, boss.color.formatting);
                    break;
                case GIANT_TAINTACLE:
                    BossRoomRegistry.register(id, new BossRoomTaint(), world -> createBoss(world, boss.entityId), boss.translation, boss.color.formatting);
                    break;
            }

            LogHelper.debug("Registered boss entity: " + boss.entityId + " | Room: " + boss.room + " | Color: " + boss.color + " | Translation: " + boss.translation);
        }
    }

    @Nullable
    private static EntityLiving createBoss(World world, ResourceLocation entityId) {
        Entity entity = EntityList.createEntityByIDFromName(entityId, world);

        if (!(entity instanceof EntityLiving)) {
            LogHelper.error("Failed to create boss entity: " + entityId + " | Dimension: " + world.provider.getDimension());
            return null;
        }

        return (EntityLiving) entity;
    }
}