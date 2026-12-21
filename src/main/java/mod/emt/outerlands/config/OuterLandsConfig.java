package mod.emt.outerlands.config;

import mod.emt.outerlands.OuterLands;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.common.config.Config;
import net.minecraftforge.common.config.ConfigManager;
import net.minecraftforge.fml.client.event.ConfigChangedEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Config(modid = OuterLands.MOD_ID, name = OuterLands.MOD_NAME)
public final class OuterLandsConfig {
    @Config.LangKey("config.outerlands:debug")
    public static final DebugConfig debug = new DebugConfig();

    @Config.LangKey("config.outerlands:obelisk")
    public static final ObeliskConfig obelisk = new ObeliskConfig();

    @Config.LangKey("config.outerlands:settings")
    public static final DimensionSettingsConfig settings = new DimensionSettingsConfig();

    @Config.LangKey("config.outerlands:structures")
    public static final StructuresConfig structures = new StructuresConfig();

    public enum EnumBossRooms {
        ELDRITCH_GOLEM,
        ELDRITCH_WARDEN,
        GENERIC,
        GIANT_TAINTACLE,
        GREATER_CRIMSON_PORTAL
    }

    public enum EnumColors {
        BLACK(TextFormatting.BLACK),
        DARK_BLUE(TextFormatting.DARK_BLUE),
        DARK_GREEN(TextFormatting.DARK_GREEN),
        DARK_AQUA(TextFormatting.DARK_AQUA),
        DARK_RED(TextFormatting.DARK_RED),
        DARK_PURPLE(TextFormatting.DARK_PURPLE),
        GOLD(TextFormatting.GOLD),
        GRAY(TextFormatting.GRAY),
        DARK_GRAY(TextFormatting.DARK_GRAY),
        BLUE(TextFormatting.BLUE),
        GREEN(TextFormatting.GREEN),
        AQUA(TextFormatting.AQUA),
        RED(TextFormatting.RED),
        LIGHT_PURPLE(TextFormatting.LIGHT_PURPLE),
        YELLOW(TextFormatting.YELLOW),
        WHITE(TextFormatting.WHITE);

        public final TextFormatting formatting;

        EnumColors(TextFormatting formatting) {
            this.formatting = formatting;
        }
    }

    public static class DebugConfig {
        @Config.Name("[00] Enable Debug Logging")
        @Config.Comment("Prints debug messages to the log, mainly useful for testing purposes.")
        public boolean enableDebugLogging = false;
    }

    public static class DimensionSettingsConfig {
        @Config.RequiresMcRestart
        @Config.Name("[00] Dimension Id")
        @Config.Comment({"The dimension id for The Outer Lands dimension.", "Note that the same option in `thaumcraft_world.cfg` won't do anything!"})
        public int dimensionId = 43;

        @Config.Name("[01] Minimum Boss Rooms")
        @Config.Comment("Minimum number of boss rooms generated per labyrinth.")
        @Config.RangeInt(min = 1, max = 4)
        public int minBossRooms = 4;

        @Config.Name("[02] Maximum Boss Rooms")
        @Config.Comment("Maximum number of boss rooms generated per labyrinth.")
        @Config.RangeInt(min = 1, max = 4)
        public int maxBossRooms = 4;

        @Config.Name("[03] Minimum Maze Size")
        @Config.Comment({"Minimum size of a generated labyrinth. Larger maze sizes will increase the distance between", "Eldritch Obelisks in the Overworld."})
        @Config.RangeInt(min = 9, max = 127)
        public int minMazeSize = 13;

        @Config.Name("[04] Maximum Maze Size")
        @Config.Comment({"Maximum size of a generated labyrinth. Larger maze sizes will increase the distance between", "Eldritch Obelisks in the Overworld."})
        @Config.RangeInt(min = 9, max = 127)
        public int maxMazeSize = 23;

        @Config.RequiresMcRestart
        @Config.Name("[05] Default Bosses")
        @Config.Comment({
                "Whether the default Outer Lands bosses (Eldritch Golem, Eldritch Warden, Giant Taintacle, and Greater Crimson Portal) should be included.",
                "Disable this to use only the bosses defined in the custom boss room entry list."
        })
        public boolean includeDefaultBosses = true;

        @Config.RequiresMcRestart
        @Config.Name("[06] Custom Boss Room Entry List")
        @Config.Comment({
                "List of custom bosses that can generate in boss rooms.",
                "Syntax: entity;room;color;translation",
                "Entity is the registry ID of a mob from vanilla or another mod.",
                "Available rooms: ELDRITCH_GOLEM, ELDRITCH_WARDEN, GENERIC, GIANT_TAINTACLE, GREATER_CRIMSON_PORTAL",
                "Available colors: BLACK, DARK_BLUE, DARK_GREEN, DARK_AQUA, DARK_RED, DARK_PURPLE, GOLD, GRAY, DARK_GRAY, BLUE, GREEN, AQUA, RED, LIGHT_PURPLE, YELLOW, WHITE",
                "Color is optional and defaults to WHITE.",
                "Translation is optional and defaults to chat.outerlands:default_boss.",
                "Entries with invalid entities, rooms, or colors will be ignored.",
                "Example: minecraft:wither;GENERIC;DARK_PURPLE;chat.outerlands:boss_wither"
        })
        public String[] customBossRoomEntryList = new String[]{};
    }

    public static class ObeliskConfig {
        @Config.Name("[00] Portal Impetus Cost")
        @Config.Comment({"Amount of Impetus required to open an Eldritch portal.", "Set to 0 to allow instant portal activation without an Impetus Conductor."})
        @Config.RangeInt(min = 0, max = 200)
        public int impetusCost = 30;

        @Config.Name("[01] Sinister Lodestone Search Range")
        @Config.Comment("The search range of the Sinister Lodestone when looking for obelisks in the Overworld and exit portals in The Outer Lands.")
        @Config.RangeDouble(min = 1.0D, max = 1000.0D)
        public double lodestoneSearchRange = 256.0D;

        @Config.Name("[02] Crimson Cult Chance")
        @Config.Comment("Chance for a generated Eldritch altar to be occupied by the Crimson Cult.")
        @Config.RangeDouble(min = 0.0D, max = 1.0D)
        public double crimsonCultChance = 0.25D;

        @Config.Name("[03] Cultist Reinforcement Timer")
        @Config.Comment({"The duration, in ticks, before another ritual cleric or cultist guard can spawn while the main four",
                "clerics are alive. Setting this value to 0 disables reinforcements."})
        @Config.RangeInt(min = 0, max = 10000)
        public int reinforcementInterval = 400;

        @Config.Name("[04] Lesser Portal Count")
        @Config.Comment({"The number of lesser Crimson Cult portals to spawn when the altar ritual is completed on a taken over obelisk.", "Set to 0 to disable lesser portal spawning."})
        @Config.RangeInt(min = 0, max = 32)
        public int lesserPortalCount = 4;

        @Config.Name("[05] Eldritch Invasion Chance")
        @Config.Comment("The chance Eldritch Guardians will spawn when activating a portal not controlled by the Crimson Cult.")
        @Config.RangeDouble(min = 0, max = 1.0)
        public double invasionChance = 0.5;

        @Config.Name("[06] Eldritch Guardian Limit")
        @Config.Comment("Maximum number of nearby Eldritch Guardians before spawning stops.")
        @Config.RangeInt(min = 1, max = 32)
        public int guardianLimit = 4;

        @Config.Name("[07] Eldritch Guardian Spawn Interval")
        @Config.Comment({"Interval between Eldritch Guardian spawning while an invasion is occurring and the portal is active."})
        @Config.RangeInt(min = 0, max = 10000)
        public int guardianSpawnInterval = 400;

        @Config.Name("[08] Minimum Eldritch Guardian Count")
        @Config.Comment("Minimum number of Eldritch Guardians to spawn when an invasion begins.")
        @Config.RangeInt(min = 0, max = 32)
        public int minInitialGuardians = 4;

        @Config.Name("[09] Maximum Eldritch Guardian Count")
        @Config.Comment("Maximum number of Eldritch Guardians to spawn when an invasion begins.")
        @Config.RangeInt(min = 0, max = 32)
        public int maxInitialGuardians = 4;
    }

    public static class StructuresConfig {
        @Config.Name("[00] Spawn Area Buffer")
        @Config.Comment("The minimum distance from world spawn, in blocks, before structures can generate.")
        @Config.RangeInt(min = 0, max = 10000)
        public int spawnDistance = 200;

        @Config.Name("[01] Eldritch Obelisk Weight")
        @Config.Comment({"1 in X chance per chunk to spawn The Outer Lands portal structures.", "Lower values increase generation frequency.", "Set to 0 to disable generation."})
        @Config.RangeInt(min = 0, max = 10000)
        public int eldritchObeliskWeight = 66;

        @Config.Name("[02] Eldritch Totem Weight")
        @Config.Comment({"1 in X chance per chunk to attempt to generate Eldritch/Obsidian Totems.", "Lower values increase generation frequency.", "Set to 0 to disable generation."})
        @Config.RangeInt(min = 0, max = 10000)
        public int eldritchTotemWeight = 300;

        @Config.Name("[03] Hilltop Stones Weight")
        @Config.Comment({"1 in X chance per chunk to attempt to generate wisp shrines.", "Lower values increase generation frequency.", "Set to 0 to disable generation."})
        @Config.RangeInt(min = 0, max = 10000)
        public int hilltopStonesWeight = 250;
    }

    @Mod.EventBusSubscriber(modid = OuterLands.MOD_ID)
    public static class EventHandler {
        @SubscribeEvent
        public static void onConfigChanged(final ConfigChangedEvent.OnConfigChangedEvent event) {
            if (event.getModID().equals(OuterLands.MOD_ID)) {
                ConfigManager.sync(OuterLands.MOD_ID, Config.Type.INSTANCE);
            }
        }
    }
}