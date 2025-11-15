package pwk.adventcalender;


import com.mojang.brigadier.Command;
import io.netty.buffer.Unpooled;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.command.CommandManager;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

public class AdventCommands {
    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(CommandManager.literal("advent")
                    .executes(ctx -> {
                        ServerPlayerEntity player = ctx.getSource().getPlayer();
                        ServerPlayNetworking.send(player, AdventNetworking.OPEN_ADVENT_SCREEN, new PacketByteBuf(Unpooled.buffer()));
                        System.out.println("Befehl /advent ausgeführt für " + player.getName().getString());
                        return Command.SINGLE_SUCCESS;
                    })
            );
        });
    }
}
