package mod.emt.outerlands.registry;

import mod.emt.outerlands.config.OuterLandsConfig;
import mod.emt.outerlands.dimension.OuterLandsProvider;
import net.minecraft.world.DimensionType;
import net.minecraftforge.common.DimensionManager;
import thaumcraft.common.world.biomes.BiomeHandler;

public class ModDimensionsOL {
    public static DimensionType OUTER_LANDS;

    public static void init() {
        registerDimensionTypes();
        registerDimensions();
        BiomeHandler.addDimBlacklist(OUTER_LANDS.getId(), 0);
    }

    private static void registerDimensionTypes() {
        OUTER_LANDS = DimensionType.register("outer_lands", "_outer_lands", OuterLandsConfig.settings.dimensionId, OuterLandsProvider.class, false);
    }

    private static void registerDimensions() {
        DimensionManager.registerDimension(OuterLandsConfig.settings.dimensionId, OUTER_LANDS);
    }
}