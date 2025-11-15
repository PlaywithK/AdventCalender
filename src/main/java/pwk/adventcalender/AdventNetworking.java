package pwk.adventcalender;

import io.netty.buffer.Unpooled;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.text.Text;
import net.minecraft.world.PersistentStateManager;

public class AdventNetworking {
    public static final Identifier OPEN_ADVENT_SCREEN = new Identifier("adventcalender", "open_screen");
    public static final Identifier SEND_OPENED_DOORS = new Identifier("adventcalender", "send_opened_doors");

    public static void registerServer() {
        ServerPlayNetworking.registerGlobalReceiver(OPEN_ADVENT_SCREEN, (server, player, handler, buf, responseSender) -> {
            int doorNumber = buf.readInt();
            System.out.println("[Server] Packet empfangen für Türchen: " + doorNumber + " von Spieler " + player.getName().getString());
            server.execute(() -> runCommands(player, doorNumber));
        });
    }

    private static void runCommands(ServerPlayerEntity player, int doorNumber) {
        // PersistentStateManager der Welt holen
        PersistentStateManager manager = player.getServerWorld().getPersistentStateManager();

        // Spieler-spezifische Daten laden oder erstellen
        String key = "advent_doors_" + player.getUuidAsString();
        AdventPlayerData data = manager.getOrCreate(
                AdventPlayerData::fromNbt,
                () -> new AdventPlayerData(player.getUuid()),
                key
        );


        if (data.isDoorOpened(doorNumber)) {
            player.sendMessage(Text.literal("§8[§b§lAdventCalender§8] §cYou already opened this door!"), false);
            return;
        }

        data.openDoor(doorNumber);

        NbtCompound nbt = new NbtCompound();
        for (int i = 1; i <= 24; i++) {
            if (data.isDoorOpened(i)) {
                nbt.putBoolean("door" + i, true);
            }
        }

        PacketByteBuf buf = new PacketByteBuf(Unpooled.buffer());
        buf.writeNbt(nbt);

        //An Client senden
        ServerPlayNetworking.send(player, SEND_OPENED_DOORS, buf);


        var items = ConfigManager.getItemsForDoor(doorNumber);
        if (items != null) {
            for (String itemData : items) {
                try {
                    String[] parts = itemData.split(":");
                    if (parts.length < 2) continue;
                    var id = new net.minecraft.util.Identifier(parts[0], parts[1]);
                    var item = net.minecraft.registry.Registries.ITEM.get(id);
                    int amount = parts.length > 2 ? Integer.parseInt(parts[2]) : 1;

                    if (item != null) {
                        player.getInventory().insertStack(new net.minecraft.item.ItemStack(item, amount));
                        player.sendMessage(Text.literal("§8[§b§lAdventCalender§8] §3You opened door §b§l" + doorNumber + "§3!"), false);
                        player.sendMessage(Text.literal("§8[§b§lAdventCalender§8] §eYou got §6§l" + amount + " " + item.getName().getString() + "§e!"), false);
                    } else {
                        player.sendMessage(Text.literal("§8[§b§lAdventCalender§8] §cCouldnt find item: " + itemData), false);
                    }
                } catch (Exception e) {
                    player.sendMessage(Text.literal("§8[§b§lAdventCalender§8] §cError using item: " + itemData), false);
                    e.printStackTrace();
                }
            }
        }
    }

}