package net.tay.pokecontrols;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * "Controller buttons": every button that matters for Cobblemon, read live from Controlify, so it
 * stays right after rebinding. Opens on joining a world (once per session, can be turned off),
 * from the pause menu, from the wheel menu, and as this mod's Config button in the mods list.
 */
public final class HelpScreen extends Screen {
    private final Screen parent;

    /** bind == null: heading (text) or note (text starting with "  "). */
    private record Row(String bind, String text) {
    }

    public HelpScreen(Screen parent) {
        super(Component.literal("Controller buttons"));
        this.parent = parent;
    }

    private static List<Row> left() {
        List<Row> r = new ArrayList<>();
        r.add(new Row(null, "Pokémon"));
        r.add(new Row(Actions.SEND_OUT.bindId().toString(), "Send out / battle / get off"));
        r.add(new Row(Actions.SUMMARY.bindId().toString(), "Party & summary"));
        r.add(new Row(Actions.PARTY_UP.bindId().toString(), "Previous Pokémon in party"));
        r.add(new Row(Actions.PARTY_DOWN.bindId().toString(), "Next Pokémon in party"));
        r.add(new Row("controlify:radial_menu", "Wheel menu (more below)"));
        r.add(new Row("fabric-key-binding-api-v1:gui.xaero_open_map", "Map"));
        r.add(new Row(null, "Wheel menu"));
        r.add(new Row(null, "  Controller help, hide party bar, backpack,"));
        r.add(new Row(null, "  drop one item, pick block, camera view, swap hands, hide HUD"));
        r.add(new Row(null, "Your Pokémon & riding"));
        r.add(new Row("controlify:sneak", "Hold + aim at your Pokémon..."));
        r.add(new Row("controlify:use", "...then this: its menu (Ride etc.)"));
        r.add(new Row("controlify:sprint", "Run / boost while riding"));
        r.add(new Row("controlify:jump", "Jump / fly up"));
        r.add(new Row(null, "  Get off: send-out button. Battle a wild one: aim + send out"));
        return r;
    }

    private static List<Row> right() {
        List<Row> r = new ArrayList<>();
        r.add(new Row(null, "In menus (battle, PC, Pokédex...)"));
        r.add(new Row(null, "  Left stick moves the cursor"));
        r.add(new Row("controlify:vmouse_lclick", "Click"));
        r.add(new Row("controlify:vmouse_rclick", "Right-click"));
        r.add(new Row("controlify:vmouse_shift_click", "Shift-click (PC: party <-> box)"));
        r.add(new Row("controlify:gui_back", "Back / close"));
        r.add(new Row("controlify:vmouse_toggle", "Cursor on / off"));
        r.add(new Row(null, "Basics"));
        r.add(new Row("controlify:attack", "Attack / mine"));
        r.add(new Row("controlify:use", "Use / place / throw ball"));
        r.add(new Row("controlify:inventory", "Inventory"));
        r.add(new Row("controlify:prev_slot", "Hotbar left"));
        r.add(new Row("controlify:next_slot", "Hotbar right"));
        r.add(new Row("controlify:open_chat", "Chat"));
        r.add(new Row("controlify:pause", "Pause"));
        return r;
    }

    @Override
    protected void init() {
        PokeConfig cfg = PokeConfig.get();
        int bw = 130;
        int gap = 6;
        int y = height - 26;
        int x = width / 2 - (bw * 3 + gap * 2) / 2;
        addRenderableWidget(Button.builder(onJoinText(), b -> {
            cfg.showHelpOnJoin = !cfg.showHelpOnJoin;
            PokeConfig.save();
            b.setMessage(onJoinText());
        }).bounds(x, y, bw, 20).build());
        addRenderableWidget(Button.builder(chatText(), b -> {
            cfg.chatHintOnJoin = !cfg.chatHintOnJoin;
            PokeConfig.save();
            b.setMessage(chatText());
        }).bounds(x + bw + gap, y, bw, 20).build());
        Button done = Button.builder(Component.literal("Done"), b -> onClose())
                .bounds(x + 2 * (bw + gap), y, bw, 20).build();
        addRenderableWidget(done);
        setInitialFocus(done);
    }

    private static Component onJoinText() {
        return Component.literal("Show on join: " + (PokeConfig.get().showHelpOnJoin ? "ON" : "OFF"));
    }

    private static Component chatText() {
        return Component.literal("Chat reminder: " + (PokeConfig.get().chatHintOnJoin ? "ON" : "OFF"));
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        g.drawCenteredString(font, title.copy().withStyle(ChatFormatting.BOLD), width / 2, 6, 0xFFFFFF);

        List<Row> l = left();
        List<Row> r = right();
        int line = 11;
        int rows = Math.max(l.size(), r.size()) + 2;
        int top = 20;
        int bottom = height - 32;
        int colW = 300;
        float scale = Math.min(1f, Math.min((bottom - top) / (float) (rows * line), (width - 16) / (float) (colW * 2 + 12)));

        g.pose().pushPose();
        g.pose().translate(width / 2f, top, 0);
        g.pose().scale(scale, scale, 1);
        int leftX = -(colW * 2 + 12) / 2;
        drawColumn(g, l, leftX, 0, line);
        drawColumn(g, r, leftX + colW + 12, 0, line);
        int noteY = (Math.max(l.size(), r.size()) + 1) * line;
        String note = Buttons.controller().isPresent()
                ? "Change buttons: Pause > Options > Controller (Controlify) > Controls > \"Pokémon\""
                : "No controller connected - buttons show once one is.";
        g.drawCenteredString(font, Component.literal(note).withStyle(ChatFormatting.GRAY), 0, noteY, 0xAAAAAA);
        g.pose().popPose();
    }

    private void drawColumn(GuiGraphics g, List<Row> rows, int x, int y, int line) {
        int labelW = 0;
        for (Row row : rows) {
            if (row.bind() != null) {
                labelW = Math.max(labelW, font.width(Buttons.label(row.bind())));
            }
        }
        labelW = Math.min(labelW, 130);
        for (Row row : rows) {
            if (row.bind() == null) {
                if (row.text().startsWith("  ")) {
                    g.drawString(font, Component.literal(row.text().trim()).withStyle(ChatFormatting.GRAY), x + 6, y, 0xAAAAAA);
                } else {
                    g.drawString(font, Component.literal(row.text()).withStyle(ChatFormatting.GOLD, ChatFormatting.UNDERLINE), x, y, 0xFFAA00);
                }
            } else {
                g.drawString(font, Buttons.label(row.bind()), x + 6, y, 0xFFFFFF);
                g.drawString(font, row.text(), x + 12 + labelW, y, 0xFFFFFF);
            }
            y += line;
        }
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return true;
    }
}
