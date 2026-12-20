package mod.emt.outerlands.utils.helpers;

import mod.emt.outerlands.OuterLands;
import mod.emt.outerlands.config.OuterLandsConfig;
import net.minecraftforge.fml.relauncher.FMLLaunchHandler;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class LogHelper {
    private static final Logger LOG = LogManager.getLogger(OuterLands.MOD_NAME);

    public static boolean isDebugEnabled() {
        return FMLLaunchHandler.isDeobfuscatedEnvironment() || OuterLandsConfig.debug.enableDebugLogging;
    }

    public static void debug(Object obj) {
        if (isDebugEnabled()) {
            LOG.info("[Outer Lands] [DEBUG] {}", obj);
        }
    }

    public static void debug(String message, Object... args) {
        if (isDebugEnabled()) {
            LOG.info("[Outer Lands] [DEBUG] " + message, args);
        }
    }

    public static void error(Object obj) {
        LOG.error(obj);
    }

    public static void fatal(Object obj) {
        LOG.fatal(obj);
    }

    public static void info(Object obj) {
        LOG.info(obj);
    }

    public static void trace(Object obj) {
        LOG.trace(obj);
    }

    public static void warn(Object obj) {
        LOG.warn(obj);
    }
}