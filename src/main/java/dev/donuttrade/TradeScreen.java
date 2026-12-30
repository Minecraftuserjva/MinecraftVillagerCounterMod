package dev.donuttrade;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.DoubleConsumer;

public class TradeScreen extends Screen {
    private boolean confirmReset;

    public TradeScreen() {
        super(Component.literal("Donut Trade Counter"));
    }

    @Override
    protected void init() {
        confirmReset = false;
        int x = width / 2, y = height / 2 - 90;
        priceBox(x, y + 70, TradeCounter.data.emeraldCost, v -> TradeCounter.data.emeraldCost = v);
        priceBox(x, y + 94, TradeCounter.data.bottlePrice, v -> TradeCounter.data.bottlePrice = v);

        int[] steps = {-10, -1, 1, 10};
        for (int i = 0; i < steps.length; i++) {
            int step = steps[i];
            button((step > 0 ? "+" : "") + step, x - 100 + i * 51, y + 130, 47,
                    () -> TradeCounter.data.villagers = Math.max(0, TradeCounter.data.villagers + step));
        }
        button("Show/hide HUD", x - 100, y + 156, 98, () -> TradeCounter.data.hud = !TradeCounter.data.hud);
        // Two clicks, so a challenge can't be wiped by accident.
        addRenderableWidget(Button.builder(Component.literal("Reset count"), btn -> {
            if (confirmReset) {
                TradeCounter.reset();
                btn.setMessage(Component.literal("Reset count"));
            } else {
                btn.setMessage(Component.literal("Click to confirm"));
            }
            confirmReset = !confirmReset;
        }).bounds(x + 2, y + 156, 98, 20).build());
        button("Done", x - 100, y + 180, 200, this::onClose);
    }

    private void button(String label, int x, int y, int w, Runnable action) {
        addRenderableWidget(Button.builder(Component.literal(label), b -> {
            action.run();
            TradeCounter.save();
        }).bounds(x, y, w, 20).build());
    }

    private void priceBox(int x, int y, double value, DoubleConsumer setter) {
        EditBox box = new EditBox(font, x + 20, y, 80, 20, Component.literal("price"));
        box.setValue(TradeCounter.money(value));
        box.setResponder(text -> {
            double v = TradeCounter.parseMoney(text);
            box.setTextColor(v < 0 ? 0xFFFF5555 : 0xFFFFFFFF);
            if (v >= 0) {
                setter.accept(v);
                TradeCounter.save();
            }
        });
        addRenderableWidget(box);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        int x = width / 2, y = height / 2 - 90;
        g.drawCenteredString(font, title, x, y, 0xFFFFFFFF);
        g.drawCenteredString(font, "Total profit: " + TradeCounter.profitText(), x, y + 18, TradeCounter.profitColor());
        g.drawCenteredString(font, "XP bottles traded: " + TradeCounter.data.bottles, x, y + 32, 0xFFFFFFFF);
        double each = TradeCounter.data.bottlePrice - TradeCounter.data.emeraldCost;
        g.drawCenteredString(font, "Per bottle: " + (each < 0 ? "-" : "+") + TradeCounter.money(Math.abs(each)),
                x, y + 46, 0xFFAAAAAA);
        g.drawString(font, "Emerald order cost", x - 100, y + 76, 0xFFFFFFFF);
        g.drawString(font, "XP bottle sell price", x - 100, y + 100, 0xFFFFFFFF);
        g.drawCenteredString(font, "Villagers traded with: " + TradeCounter.data.villagers, x, y + 119, 0xFFFFFFFF);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
