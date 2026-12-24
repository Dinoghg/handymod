package de.handy;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.render.RenderTickCounter;

public class CallHud {
    static void render(DrawContext ctx, RenderTickCounter tick) {
        MinecraftClient c = MinecraftClient.getInstance();
        String name = HandyMod.partner != null ? HandyMod.partner
                : HandyMod.incoming != null ? HandyMod.incoming : HandyMod.outgoing;
        if (name == null || c.world == null || c.player == null) return;

        int w = 90, h = 140;
        int x = ctx.getScaledWindowWidth() - w - 8, y = 8;
        ctx.fill(x - 3, y - 3, x + w + 3, y + h + 3, 0xFF111111);
        ctx.fill(x, y, x + w, y + h, 0xFF2B3A55);
        ctx.drawTextWithShadow(c.textRenderer, name, x + 4, y + 4, 0xFFFFFFFF);

        AbstractClientPlayerEntity friend = null;
        for (AbstractClientPlayerEntity p : c.world.getPlayers()) {
            if (p.getGameProfile().name().equals(name)) friend = p;
        }

        if (HandyMod.partner != null && friend != null) {
            // Freund ist geladen: Live-Bild seiner Figur
            InventoryScreen.drawEntity(ctx, x, y + 16, x + w, y + h - 14, 45, 0.0625F,
                    x + w / 2f, y + h / 2f, friend);
        } else {
            PlayerListEntry e = c.getNetworkHandler().getPlayerListEntry(name);
            if (e != null) PlayerSkinDrawer.draw(ctx, e.getSkinTextures(), x + 21, y + 40, 48);
        }

        String status = HandyMod.partner != null ? "N = auflegen"
                : HandyMod.incoming != null ? "Y = ja  N = nein" : "Klingelt...";
        ctx.drawTextWithShadow(c.textRenderer, status, x + 4, y + h - 11, 0xFF55FF55);
    }
}
