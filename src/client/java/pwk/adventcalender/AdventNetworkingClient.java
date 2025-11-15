package pwk.adventcalender;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;

public class AdventNetworkingClient {

    public static void register() {
        ClientPlayNetworking.registerGlobalReceiver(
                AdventNetworking.OPEN_ADVENT_SCREEN,
                (client, handler, buf, responseSender) -> {
                    client.execute(() -> {
                        MinecraftClient.getInstance().setScreen(new AdventScreen());
                    });
                }
        );
    }
}
