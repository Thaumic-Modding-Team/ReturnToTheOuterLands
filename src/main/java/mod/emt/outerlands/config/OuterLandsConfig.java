package mod.emt.outerlands.config;

import mod.emt.outerlands.OuterLands;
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

    public static class DebugConfig {
        @Config.Name("Enable Debug Logging")
        @Config.Comment("Prints debug messages to the log, mainly useful for testing purposes.")
        public boolean enableDebugLogging = false;
    }

    public static class DimensionSettingsConfig {
        @Config.RequiresMcRestart
        @Config.Name("[00] Dimension Id")
        @Config.Comment({"The dimension id for The Outer Lands dimension.", "Note that the same option in `thaumcraft_world.cfg` won't do anything!"})
        public int dimensionId = 43;

        @Config.RequiresMcRestart
        @Config.Name("Maximum Boss Rooms")
        @Config.Comment("Maximum number of boss rooms generated per labyrinth.")
        @Config.RangeInt(min = 1, max = 4)
        public int maxBossRooms = 4;

        @Config.RequiresMcRestart
        @Config.Name("Minimum Boss Rooms")
        @Config.Comment("Minimum number of boss rooms generated per labyrinth.")
        @Config.RangeInt(min = 1, max = 4)
        public int minBossRooms = 4;

        @Config.Name("Maximum Maze Size")
        @Config.Comment("Maximum size of a generated labyrinth.")
        @Config.RangeInt(min = 9, max = 127)
        public int maxMazeSize = 23;

        @Config.Name("Minimum Maze Size")
        @Config.Comment("Minimum size of a generated labyrinth.")
        @Config.RangeInt(min = 9, max = 127)
        public int minMazeSize = 13;
    }

    public static class ObeliskConfig {
        @Config.Name("Cleric Guard Chance")
        @Config.Comment({"Chance for a cleric to spawn instead of a knight.", "Note that these are separate from the ritual clerics."})
        @Config.RangeDouble(min = 0.0D, max = 1.0D)
        public double clericGuardChance = 0.2D;

        @Config.Name("Crimson Cult Chance")
        @Config.Comment("Chance for a generated Eldritch altar to be taken over by the Crimson Cult.")
        @Config.RangeDouble(min = 0.0D, max = 1.0D)
        public double crimsonCultChance = 0.25D;

        @Config.Name("Cultist Limit")
        @Config.Comment({"Maximum number of nearby cultists before guard spawning stops.", "Includes ritual clerics when counting nearby cultists.", "Set to 0 to disable guard spawning.", "Does not prevent ritual cleric spawning."})
        @Config.RangeInt(min = 0)
        public int cultistLimit = 8;

        @Config.Name("Cultist Spawn Interval")
        @Config.Comment({"Interval between cultists spawning checks in ticks when an obelisk is taken over.", "20 ticks = 1 second."})
        @Config.RangeInt(min = 0)
        public int crimsonSpawnInterval = 60;

        @Config.Name("Eldritch Guardian Limit")
        @Config.Comment("Maximum number of nearby Eldritch Guardians before spawning stops.")
        @Config.RangeInt(min = 0)
        public int guardianLimit = 4;

        @Config.Name("Eldritch Guardian Spawn Interval")
        @Config.Comment({"Interval between Eldritch Guardian spawning checks in ticks when the obelisk has the portal activated.", "20 ticks = 1 second"})
        @Config.RangeInt(min = 0)
        public int guardianSpawnInterval = 600;

        @Config.Name("Lesser Portal Count")
        @Config.Comment({"Number of lesser Crimson Cult portals attempted when the altar ritual is completed on a taken over obelisk.", "Set to 0 to disable lesser portal spawning."})
        @Config.RangeInt(min = 0, max = 32)
        public int lesserPortalCount = 4;

        @Config.Name("Portal Charge Duration")
        @Config.Comment({"Time required to open an Eldritch portal in ticks.", "Ignored if Portal Impetus Cost is set to 0.", "20 ticks = 1 second"})
        @Config.RangeInt(min = 1)
        public int portalChargeDuration = 120;

        @Config.Name("Portal Impetus Cost")
        @Config.Comment({"Amount of Impetus required to open an Eldritch portal.", "Set to 0 to allow instant portal activation without an Impetus Conductor."})
        @Config.RangeInt(min = 0)
        public int impetusCost = 30;

        @Config.Name("Spawner Activation Range")
        @Config.Comment("Maximum distance in blocks a player can be from the altar for entity spawning to remain active.")
        @Config.RangeDouble(min = 1.0D, max = 128.0D)
        public double activationRange = 48.0D;

        @Config.Name("Ritual Cleric Cooldown")
        @Config.Comment({"Cooldown before another ritual cleric can spawn when one of the main four clerics die.", "20 ticks = 1 second"})
        @Config.RangeInt(min = 0)
        public int clericRecruitmentCooldown = 400;
    }

    public static class StructuresConfig {
        @Config.Name("Eldritch Obelisk Weight")
        @Config.Comment({"1 in X chance per chunk to attempt generation.", "Lower values increase generation frequency.", "Set to 0 to disable generation."})
        @Config.RangeInt(min = 0)
        public int eldritchObeliskWeight = 66;

        @Config.Name("Eldritch Totem Weight")
        @Config.Comment({"1 in X chance per chunk to attempt generation.", "Lower values increase generation frequency.", "Set to 0 to disable generation."})
        @Config.RangeInt(min = 0)
        public int eldritchTotemWeight = 300;

        @Config.Name("Hilltop Stones Weight")
        @Config.Comment({"1 in X chance per chunk to attempt generation.", "Lower values increase generation frequency.", "Set to 0 to disable generation."})
        @Config.RangeInt(min = 0)
        public int hilltopStonesWeight = 250;

        @Config.Name("Spawn Distance")
        @Config.Comment("The distance (by blocks) from world spawn for structures to start generating.")
        @Config.RangeInt(min = 0)
        public int spawnDistance = 200;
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