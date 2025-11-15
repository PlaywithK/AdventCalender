package pwk.adventcalender;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.nbt.NbtCompound;

import java.util.HashSet;
import java.util.Set;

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

        ClientPlayNetworking.registerGlobalReceiver(
                AdventNetworking.SEND_OPENED_DOORS,
                (client, handler, buf, responseSender) -> {
                    NbtCompound nbt = buf.readNbt();
                    Set<Integer> doors = new HashSet<>();
                    for (int i = 1; i <= 24; i++) {
                        if (nbt.getBoolean("door" + i)) doors.add(i);
                    }

                    client.execute(() -> {
                        AdventScreen.setOpenedDoors(doors);

                        if (MinecraftClient.getInstance().currentScreen instanceof AdventScreen screen) {
                            screen.updateButtons();
                        }
                    });
                }
        );
    }
}
