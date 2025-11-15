package pwk.adventcalender;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.PersistentState;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class AdventPlayerData extends PersistentState {

    private final Set<Integer> openedDoors = new HashSet<>();
    private final UUID playerUUID;

    // Konstruktor für neue Spieler-Daten
    public AdventPlayerData(UUID playerUUID) {
        super();
        this.playerUUID = playerUUID;
    }

    // Tür öffnen
    public void openDoor(int door) {
        openedDoors.add(door);
        markDirty();
    }

    public boolean isDoorOpened(int door) {
        return openedDoors.contains(door);
    }

    // NBT schreiben
    @Override
    public NbtCompound writeNbt(NbtCompound nbt) {
        nbt.putString("playerUUID", playerUUID.toString());
        for (int door : openedDoors) {
            nbt.putBoolean("door" + door, true);
        }
        return nbt;
    }

    // NBT laden
    public static AdventPlayerData fromNbt(NbtCompound nbt) {
        UUID uuid = UUID.fromString(nbt.getString("playerUUID"));
        AdventPlayerData data = new AdventPlayerData(uuid);
        for (int i = 1; i <= 24; i++) {
            if (nbt.getBoolean("door" + i)) {
                data.openedDoors.add(i);
            }
        }
        return data;
    }

    public UUID getPlayerUUID() {
        return playerUUID;
    }
}
