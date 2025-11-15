package pwk.adventcalender;

import net.fabricmc.api.ClientModInitializer;

public class AdventCalenderClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		AdventNetworkingClient.register();
	}
}