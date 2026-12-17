package net.iamaprogrammer;

import net.fabricmc.api.ModInitializer;
import net.iamaprogrammer.config.ModConfig;
import net.iamaprogrammer.config.core.ConfigUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class WaxItemFrames implements ModInitializer {
	public static final String MOD_ID = "wax-item-frames";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
	public static ModConfig config;

	@Override
	public void onInitialize() {
		config = ConfigUtil.loadOrCreate(new ModConfig(), ModConfig.class);
	}
}
