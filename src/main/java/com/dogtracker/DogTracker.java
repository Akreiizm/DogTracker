package com.dogtracker;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DogTracker implements ModInitializer {
    public static final String MOD_ID = "dogtracker";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("DogTracker modu yuklendi!");
    }
}
