package mod.emt.outerlands.dimension.gen.labyrinth.boss;

import net.minecraft.entity.EntityLiving;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.*;
import java.util.function.Function;

public final class BossRoomRegistry {
    private static final Map<ResourceLocation, BossRoomEntry> REGISTRY = new LinkedHashMap<>();

    public static void register(ResourceLocation id, BossRoomBase room, Function<World, ? extends EntityLiving> bossFactory) {
        register(id, room, bossFactory, BossRoomEntry.DEFAULT_TRANSLATION_KEY, BossRoomEntry.DEFAULT_ANNOUNCEMENT_COLOR);
    }

    public static void register(ResourceLocation id, BossRoomBase room, Function<World, ? extends EntityLiving> bossFactory, String translationKey) {
        register(id, room, bossFactory, translationKey, BossRoomEntry.DEFAULT_ANNOUNCEMENT_COLOR);
    }

    public static void register(ResourceLocation id, BossRoomBase room, Function<World, ? extends EntityLiving> bossEntity, TextFormatting announcementColor) {
        register(id, room, bossEntity, BossRoomEntry.DEFAULT_TRANSLATION_KEY, announcementColor);
    }

    public static void register(ResourceLocation id, BossRoomBase room, Function<World, ? extends EntityLiving> bossEntity, String translationKey, TextFormatting announcementColor) {
        Objects.requireNonNull(id, "Boss room ID cannot be null");
        Objects.requireNonNull(room, "Boss room cannot be null");
        Objects.requireNonNull(bossEntity, "Boss entity cannot be null");

        if (REGISTRY.containsKey(id)) {
            throw new IllegalArgumentException("Duplicate boss room ID: " + id);
        }

        REGISTRY.put(id, new BossRoomEntry(id, room, bossEntity, translationKey, announcementColor));
    }

    @Nullable
    public static BossRoomEntry get(ResourceLocation id) {
        return REGISTRY.get(id);
    }

    public static boolean contains(ResourceLocation id) {
        return REGISTRY.containsKey(id);
    }

    public static List<ResourceLocation> createBossPool() {
        return new ArrayList<>(REGISTRY.keySet());
    }

    public static Collection<BossRoomEntry> getEntries() {
        return Collections.unmodifiableCollection(REGISTRY.values());
    }

    public static int size() {
        return REGISTRY.size();
    }
}