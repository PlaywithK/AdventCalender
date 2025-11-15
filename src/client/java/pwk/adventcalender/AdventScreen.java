package pwk.adventcalender;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.network.PacketByteBuf;
import io.netty.buffer.Unpooled;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;

public class AdventScreen extends Screen {

    private static final int BUTTONS = 24;

    public AdventScreen() {
        super(Text.translatable("gui.advent.title"));
    }

    @Override
    protected void init() {
        super.init();

        int columns = 6;
        int rows = 4;

        int buttonWidth = 40;
        int buttonHeight = 20;
        int padding = 8;

        int totalWidth = columns * (buttonWidth + padding);
        int startX = (width - totalWidth) / 2;
        int startY = height / 4;

        List<Integer> doors = new ArrayList<>();
        for (int i = 1; i <= BUTTONS; i++) {
            doors.add(i);
        }
        Collections.shuffle(doors);

        for (int i = 0; i < BUTTONS; i++) {
            int row = i / columns;
            int col = i % columns;

            int x = startX + col * (buttonWidth + padding);
            int y = startY + row * (buttonHeight + padding);

            int doorNumber = doors.get(i); // zufällige Nummer

            addDrawableChild(ButtonWidget.builder(Text.of(String.valueOf(doorNumber)), btn -> {
                onDoorClicked(doorNumber);
            }).dimensions(x, y, buttonWidth, buttonHeight).build());
        }
    }

    private void onDoorClicked(int number) {
        System.out.println("Türchen " + number + " geöffnet!");

        PacketByteBuf buf = new PacketByteBuf(Unpooled.buffer());
        buf.writeInt(number);

        ClientPlayNetworking.send(AdventNetworking.OPEN_ADVENT_SCREEN, buf);
    }


    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context);
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, " ❆ Advent Calendar ❆", width / 2, 20, 0xFFFFFF);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
