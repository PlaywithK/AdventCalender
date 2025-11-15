package pwk.adventcalender;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.text.Text;
public class AdventNetworking {
    public static final Identifier OPEN_ADVENT_SCREEN = new Identifier("adventcalender", "open_screen");

    public static void registerServer() {
        ServerPlayNetworking.registerGlobalReceiver(OPEN_ADVENT_SCREEN, (server, player, handler, buf, responseSender) -> {
            int doorNumber = buf.readInt();
            System.out.println("[Server] Packet empfangen für Türchen: " + doorNumber + " von Spieler " + player.getName().getString());
            server.execute(() -> runCommands(player, doorNumber));
        });
    }

    private static void runCommands(ServerPlayerEntity player, int doorNumber) {
        var items = ConfigManager.getItemsForDoor(doorNumber);
        if (items != null) {
            for (String itemData : items) {
                try {
                    String[] parts = itemData.split(":");
                    if (parts.length < 2) continue;
                    Identifier id = new Identifier(parts[0], parts[1]);
                    Item item = Registries.ITEM.get(id);
                    int amount = parts.length > 2 ? Integer.parseInt(parts[2]) : 1;

                    if (item != null) {
                        player.getInventory().insertStack(new ItemStack(item, amount));
                        player.sendMessage(Text.literal("§8[§b§lAdventCalender§8] §eDu hast §6" + amount + " " + item.getName().getString() + " §eerhalten!"), false);
                    } else {
                        player.sendMessage(Text.literal("Item nicht gefunden: " + itemData), false);
                    }

                } catch (Exception e) {
                    player.sendMessage(Text.literal("Fehler beim Verarbeiten von Item: " + itemData), false);
                    e.printStackTrace();
                }
            }
        }

        player.sendMessage(Text.literal("§8[§b§lAdventCalender§8] §3Türchen " + doorNumber + " geöffnet!"), false);
    }
}