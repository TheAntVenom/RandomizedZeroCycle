package com.rzc;

import com.rzc.config.Config;
import net.fabricmc.api.ModInitializer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class RandomizedZeroCycle implements ModInitializer {
    public static final String MOD_ID = "rzc";
    public static final Logger LOGGER = LogManager.getLogger("RandomizedZeroCycle");

    @Override
    public void onInitialize() {
        Config.load();
    }
}
