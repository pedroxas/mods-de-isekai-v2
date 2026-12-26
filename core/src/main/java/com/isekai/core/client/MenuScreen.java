package com.isekai.core.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;

public class MenuScreen extends Screen {
    private final ListTag lines, buttons;

    private MenuScreen(CompoundTag d) {
        super(Component.literal(d.getString("title")));
        lines = d.getList("lines", Tag.TAG_COMPOUND);
        buttons = d.getList("buttons", Tag.TAG_COMPOUND);
    }

    public static void open(CompoundTag tag) { Minecraft.getInstance().setScreen(new MenuScreen(tag)); }

    private int top() { return Math.max(4, (height - (30 + lines.size() * 11 + (buttons.size() + 1) / 2 * 21)) / 2); }

    @Override
    protected void init() {
        int start = top() + 24 + lines.size() * 11;
        for (int i = 0; i < buttons.size(); i++) {
            CompoundTag b = buttons.getCompound(i);
            String cmd = b.getString("cmd");
            Button button = Button.builder(Component.Serializer.fromJson(b.getString("text")), x -> {
                if (minecraft != null && minecraft.player != null) minecraft.player.connection.sendCommand(cmd);
            }).bounds(width / 2 - 156 + (i % 2) * 158, start + (i / 2) * 21, 154, 20).build();
            button.active = b.getBoolean("active");
            addRenderableWidget(button);
        }
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        renderBackground(g);
        int y = top(), h = 30 + lines.size() * 11 + (buttons.size() + 1) / 2 * 21;
        g.fill(width / 2 - 164, y, width / 2 + 164, y + h, 0xE0140F2E);
        g.renderOutline(width / 2 - 164, y, 328, h, 0xFFE0B84A);
        g.drawCenteredString(font, title, width / 2, y + 7, 0xFFE0B84A);
        for (int i = 0; i < lines.size(); i++)
            g.drawCenteredString(font, Component.Serializer.fromJson(lines.getCompound(i).getString("text")), width / 2, y + 21 + i * 11, 0xFFFFFF);
        super.render(g, mx, my, pt);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
