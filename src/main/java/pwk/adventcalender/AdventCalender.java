package pwk.adventcalender;

import net.fabricmc.api.ModInitializer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AdventCalender implements ModInitializer {
	public static final String MOD_ID = "adventcalender";

	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		ConfigManager.loadConfig();
		AdventNetworking.registerServer();
		AdventCommands.register();

		LOGGER.info("[AdventCalender] Mod initialized.");
	}
}