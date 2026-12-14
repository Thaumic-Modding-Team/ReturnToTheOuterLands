package mod.emt.outerlands.registry;

import mod.emt.outerlands.dimension.OuterLandsProvider;
import net.minecraft.world.DimensionType;
import net.minecraftforge.common.DimensionManager;
import thaumcraft.common.world.biomes.BiomeHandler;

public class ModDimensionsOL {
    // TODO: Make ID configurable
    public static final int OUTER_LANDS_ID = 43;
    public static DimensionType OUTER_LANDS;

    public static void init() {
        registerDimensionTypes();
        registerDimensions();
        BiomeHandler.addDimBlacklist(OUTER_LANDS_ID, 0);
    }

    private static void registerDimensionTypes() {
        OUTER_LANDS = DimensionType.register("outer_lands", "_outer_lands", OUTER_LANDS_ID, OuterLandsProvider.class, false);
    }

    private static void registerDimensions() {
        DimensionManager.registerDimension(OUTER_LANDS_ID, OUTER_LANDS);
    }
}