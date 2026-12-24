package de.handy;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.text.Text;

public class PhoneScreen extends Screen {
    private String selected = null;
    private TextFieldWidget input;

    public PhoneScreen() {
        super(Text.literal("Handy"));
    }

    @Override
    protected void init() {
        int left = width / 2 - 150;
        int y = 30;
        String me = client.player.getGameProfile().name();
        for (PlayerListEntry e : client.getNetworkHandler().getPlayerList()) {
            String name = e.getProfile().name();
            if (name.equals(me) || y > height - 40) continue;
            addDrawableChild(ButtonWidget.builder(Text.literal(name), b -> selected = name)
                    .dimensions(left, y, 90, 20).build());
            y += 22;
        }
        input = new TextFieldWidget(textRenderer, left + 100, height - 55, 200, 20, Text.literal("Nachricht"));
        input.setMaxLength(150);
        addDrawableChild(input);
        addDrawableChild(ButtonWidget.builder(Text.literal("Senden"), b -> {
            String text = input.getText().trim();
            if (selected == null || text.isEmpty()) return;
            HandyMod.send(selected, "TEXT", text);
            HandyMod.chat.add("Du -> " + selected + ": " + text);
            input.setText("");
        }).dimensions(left + 100, height - 30, 95, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("FaceTime"), b -> {
            if (selected == null) return;
            HandyMod.hangUp();
            HandyMod.call(selected);
            close();
        }).dimensions(left + 205, height - 30, 95, 20).build());
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        int left = width / 2 - 150;
        ctx.drawTextWithShadow(textRenderer, "Kontakte", left, 15, 0xFF55FFFF);
        ctx.drawTextWithShadow(textRenderer,
                selected == null ? "Wähle links einen Freund" : "Chat mit " + selected,
                left + 100, 15, 0xFFFFFFFF);
        int y = height - 70;
        for (int i = HandyMod.chat.size() - 1; i >= 0 && y > 30; i--) {
            String line = HandyMod.chat.get(i);
            if (selected != null && (line.startsWith(selected + ":") || line.startsWith("Du -> " + selected + ":"))) {
                ctx.drawTextWithShadow(textRenderer, textRenderer.trimToWidth(line, 200), left + 100, y, 0xFFFFFFFF);
                y -= 11;
            }
        }
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
