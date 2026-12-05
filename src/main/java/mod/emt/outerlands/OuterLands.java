package mod.emt.outerlands;

import mod.emt.outerlands.proxy.CommonProxy;
import mod.emt.outerlands.registry.CreativeTabsOL;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(
        modid = OuterLands.MOD_ID,
        name = OuterLands.MOD_NAME,
        version = OuterLands.MOD_VERSION,
        dependencies = OuterLands.DEPENDENCIES
)
public class OuterLands {
    public static final String MOD_ID = Tags.MOD_ID;
    public static final String MOD_NAME = Tags.MOD_NAME;
    public static final String MOD_VERSION = Tags.VERSION;
    public static final String DEPENDENCIES = "required-after:thaumcraft" +
            ";required-after:thaumicapi" +
            ";required-after:thaumicaugmentation";

    public static final String CLIENT_PROXY = "mod.emt.outerlands.proxy.ClientProxy";
    public static final String COMMON_PROXY = "mod.emt.outerlands.proxy.CommonProxy";

    public static final CreativeTabs tabOL = new CreativeTabsOL(CreativeTabs.CREATIVE_TAB_ARRAY.length, "ReturnToTheOuterLandsTab");

    public static final Logger LOGGER = LogManager.getLogger(OuterLands.MOD_NAME);

    @Mod.Instance(MOD_ID)
    public static OuterLands instance;

    @SidedProxy(clientSide = CLIENT_PROXY, serverSide = COMMON_PROXY)
    public static CommonProxy proxy;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        LOGGER.info("Starting " + MOD_NAME);
        //ConfigParser.setConfigDirectory(event.getModConfigurationDirectory());
        //ConfigParser.initConfig();
        proxy.preInit();
        LOGGER.debug("Finished preInit phase.");
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        proxy.init();
        LOGGER.debug("Finished init phase.");
    }

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        proxy.postInit();
        LOGGER.debug("Finished postInit phase.");
    }
}