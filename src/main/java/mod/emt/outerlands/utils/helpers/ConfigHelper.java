package mod.emt.outerlands.utils.helpers;

import mod.emt.outerlands.config.OuterLandsConfig;
import mod.emt.outerlands.config.OuterLandsConfig.EnumBossRooms;
import mod.emt.outerlands.config.OuterLandsConfig.EnumColors;
import net.minecraft.entity.EntityLiving;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.EntityEntry;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

import java.util.*;

public final class ConfigHelper {
    public static final List<CustomBossList> CUSTOM_BOSS_LIST = new ArrayList<>();

    public static class CustomBossList {
        public final ResourceLocation entityId;
        public final EnumBossRooms room;
        public final EnumColors color;
        public final String translation;

        public CustomBossList(ResourceLocation entityId, EnumBossRooms room, EnumColors color, String translation) {
            this.entityId = entityId;
            this.room = room;
            this.color = color;
            this.translation = translation;
        }
    }

    public static void initCustomBosses() {
        CUSTOM_BOSS_LIST.clear();
        Set<String> registered = new HashSet<>();

        for (String entry : OuterLandsConfig.settings.customBossRoomEntryList) {
            try {
                String[] split = entry.split(";", -1);

                if (split.length < 2 || split.length > 4 || split[0].trim().isEmpty()) {
                    LogHelper.warn("Invalid boss entry: " + entry);
                    continue;
                }

                ResourceLocation entityId = new ResourceLocation(split[0].trim());
                EntityEntry entity = ForgeRegistries.ENTITIES.getValue(entityId);

                if (entity == null) {
                    LogHelper.warn("Unknown boss entity: " + entityId);
                    continue;
                }

                if (!EntityLiving.class.isAssignableFrom(entity.getEntityClass())) {
                    LogHelper.warn("Unsupported boss entity: " + entityId);
                    continue;
                }

                EnumBossRooms room = EnumBossRooms.valueOf(split[1].trim().toUpperCase(Locale.ROOT));
                EnumColors color = split.length >= 3 && !split[2].trim().isEmpty() ? EnumColors.valueOf(split[2].trim().toUpperCase(Locale.ROOT)) : EnumColors.WHITE;
                String translation = split.length >= 4 && !split[3].trim().isEmpty() ? split[3].trim() : "chat.outerlands:default_boss";
                String key = entityId + ";" + room.name();

                if (!registered.add(key)) {
                    LogHelper.warn("Duplicate boss entry: " + entry);
                    continue;
                }

                CUSTOM_BOSS_LIST.add(new CustomBossList(entityId, room, color, translation));

            } catch (IllegalArgumentException e) {
                LogHelper.warn("Invalid boss entry: " + entry);
            }
        }
    }
}