package mod.emt.outerlands.dimension.gen.labyrinth.boss;

import net.minecraft.entity.EntityLiving;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;

import java.util.function.Function;

public final class BossRoomEntry {
    public static final String DEFAULT_TRANSLATION_KEY = "chat.outerlands:default_boss";
    public static final TextFormatting DEFAULT_ANNOUNCEMENT_COLOR = TextFormatting.WHITE;

    private final ResourceLocation id;
    private final BossRoomBase room;
    private final Function<World, ? extends EntityLiving> bossFactory;
    private final String translationKey;
    private final TextFormatting announcementColor;

    public BossRoomEntry(ResourceLocation id, BossRoomBase room, Function<World, ? extends EntityLiving> bossFactory, String translationKey) {
        this(id, room, bossFactory, translationKey, DEFAULT_ANNOUNCEMENT_COLOR);
    }

    public BossRoomEntry(ResourceLocation id, BossRoomBase room, Function<World, ? extends EntityLiving> bossFactory, String translationKey, TextFormatting announcementColor) {
        this.id = id;
        this.room = room;
        this.bossFactory = bossFactory;
        this.translationKey = translationKey != null && !translationKey.trim().isEmpty() ? translationKey : DEFAULT_TRANSLATION_KEY;
        this.announcementColor = announcementColor != null && announcementColor.isColor() ? announcementColor : DEFAULT_ANNOUNCEMENT_COLOR;
    }

    public ResourceLocation getId() {
        return id;
    }

    public BossRoomBase getRoom() {
        return room;
    }

    public Function<World, ? extends EntityLiving> getBossFactory() {
        return bossFactory;
    }

    public String getTranslationKey() {
        return translationKey;
    }

    public TextFormatting getAnnouncementColor() {
        return announcementColor;
    }
}