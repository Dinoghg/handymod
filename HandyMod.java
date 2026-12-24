package de.handy;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public class HandyMod implements ClientModInitializer {
    static final String MARK = "[HP]|";
    static final List<String> chat = new ArrayList<>();
    static String partner = null;   // mit wem telefoniert wird
    static String incoming = null;  // wer gerade anruft
    static String outgoing = null;  // wen man gerade anruft

    @Override
    public void onInitializeClient() {
        KeyBinding.Category cat = KeyBinding.Category.create(Identifier.of("handymod", "main"));
        KeyBinding open = key("open", GLFW.GLFW_KEY_P, cat);
        KeyBinding accept = key("accept", GLFW.GLFW_KEY_Y, cat);
        KeyBinding hangup = key("hangup", GLFW.GLFW_KEY_N, cat);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (open.wasPressed()) client.setScreen(new PhoneScreen());
            while (accept.wasPressed()) {
                if (incoming != null) {
                    partner = incoming;
                    incoming = null;
                    send(partner, "ACCEPT", "");
                }
            }
            while (hangup.wasPressed()) hangUp();
        });

        ClientReceiveMessageEvents.ALLOW_GAME.register((message, overlay) -> handle(message.getString()));
        ClientReceiveMessageEvents.ALLOW_CHAT.register((message, signed, sender, params, time) -> handle(message.getString()));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            partner = incoming = outgoing = null;
            chat.clear();
        });
        HudElementRegistry.addLast(Identifier.of("handymod", "call"), CallHud::render);
    }

    private static KeyBinding key(String name, int code, KeyBinding.Category cat) {
        return KeyBindingHelper.registerKeyBinding(
                new KeyBinding("key.handymod." + name, InputUtil.Type.KEYSYM, code, cat));
    }

    static void send(String to, String type, String text) {
        MinecraftClient c = MinecraftClient.getInstance();
        if (c.player == null) return;
        String me = c.player.getGameProfile().name();
        c.player.networkHandler.sendChatCommand("msg " + to + " " + MARK + me + "|" + type + "|" + text);
    }

    static void call(String name) {
        outgoing = name;
        send(name, "CALL", "");
        info("Du rufst " + name + " an...");
    }

    static void hangUp() {
        String other = partner != null ? partner : incoming != null ? incoming : outgoing;
        if (other != null) send(other, "END", "");
        partner = incoming = outgoing = null;
    }

    static void info(String s) {
        MinecraftClient c = MinecraftClient.getInstance();
        if (c.player != null) c.player.sendMessage(Text.literal("§b[Handy] §f" + s), false);
    }

    /** false = Nachricht wird nicht im normalen Chat angezeigt. */
    private static boolean handle(String raw) {
        int i = raw.indexOf(MARK);
        if (i < 0) return true;
        String[] p = raw.substring(i + MARK.length()).split("\\|", 3);
        MinecraftClient c = MinecraftClient.getInstance();
        if (p.length < 3 || c.player == null) return true;
        String from = p[0];
        if (from.equals(c.player.getGameProfile().name())) return false; // eigenes Echo
        switch (p[1]) {
            case "TEXT" -> {
                chat.add(from + ": " + p[2]);
                info("Nachricht von " + from + ": " + p[2]);
            }
            case "CALL" -> {
                if (partner != null) send(from, "END", "");
                else {
                    incoming = from;
                    info(from + " ruft an! Y = annehmen, N = ablehnen");
                }
            }
            case "ACCEPT" -> {
                if (from.equals(outgoing)) {
                    partner = from;
                    outgoing = null;
                }
            }
            case "END" -> {
                if (from.equals(partner) || from.equals(incoming) || from.equals(outgoing)) {
                    partner = incoming = outgoing = null;
                    info(from + " hat aufgelegt.");
                }
            }
        }
        return false;
    }
}
