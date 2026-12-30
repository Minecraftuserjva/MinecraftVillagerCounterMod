package dev.donuttrade;

import com.google.gson.Gson;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.lwjgl.glfw.GLFW;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;

public class TradeCounter implements ClientModInitializer {
    public static class Data {
        public int bottles = 0;
        public double profit = 0; // added up per trade, at the prices of that moment
        public int villagers = 0;
        public double emeraldCost = 1500;
        public double bottlePrice = 5000;
        public boolean hud = true;
    }

    public static Data data = new Data();
    private static final Gson GSON = new Gson();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("donuttrade.json");
    private MerchantMenu lastMenu;
    private int lastCount;

    @Override
    public void onInitializeClient() {
        load();
        KeyMapping key = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "Donut Trade Counter menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_K, KeyMapping.Category.MISC));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            countBottles(client);
            while (key.consumeClick()) client.setScreen(new TradeScreen());
        });

        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("donuttrade", "hud"),
                (graphics, delta) -> drawHud(graphics));
    }

    // Counts the change in XP bottles you hold while a villager trade window is open.
    private void countBottles(Minecraft client) {
        if (!(client.screen instanceof MerchantScreen screen)) {
            lastMenu = null;
            return;
        }
        MerchantMenu menu = screen.getMenu();
        int count = bottlesIn(menu.getCarried());
        for (int i = 0; i < menu.slots.size(); i++) {
            if (i != 2) count += bottlesIn(menu.slots.get(i).getItem()); // slot 2 = trade result
        }
        if (menu == lastMenu && count != lastCount) {
            int change = Math.max(count - lastCount, -data.bottles);
            data.bottles += change;
            data.profit += change * (data.bottlePrice - data.emeraldCost);
            save();
        }
        lastMenu = menu;
        lastCount = count;
    }

    private static int bottlesIn(ItemStack stack) {
        return stack.is(Items.EXPERIENCE_BOTTLE) ? stack.getCount() : 0;
    }

    public static double profit() {
        return data.profit;
    }

    public static String profitText() {
        double p = profit();
        return (p > 0 ? "+ " : p < 0 ? "- " : "") + money(Math.abs(p));
    }

    public static int profitColor() {
        double p = profit();
        return p > 0 ? 0xFF55FF55 : p < 0 ? 0xFFFF5555 : 0xFFFFFFFF;
    }

    public static String money(double v) {
        String suffix = "";
        if (v >= 1e9) { v /= 1e9; suffix = "B"; }
        else if (v >= 1e6) { v /= 1e6; suffix = "M"; }
        else if (v >= 1e3) { v /= 1e3; suffix = "K"; }
        String s = String.format(Locale.ROOT, "%.2f", v);
        return s.replaceAll("\\.?0+$", "") + suffix;
    }

    /** Accepts 1500, 1.5k, 1,5k, 2m. Returns -1 if it can't be read. */
    public static double parseMoney(String text) {
        String s = text.trim().toLowerCase(Locale.ROOT).replace(',', '.');
        double mult = 1;
        if (s.endsWith("k")) mult = 1e3;
        else if (s.endsWith("m")) mult = 1e6;
        else if (s.endsWith("b")) mult = 1e9;
        if (mult > 1) s = s.substring(0, s.length() - 1);
        try {
            double v = Double.parseDouble(s) * mult;
            return v >= 0 && Double.isFinite(v) ? v : -1;
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private void drawHud(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        if (!data.hud || mc.options.hideGui) return;
        g.drawString(mc.font, "Profit: " + profitText(), 5, 5, profitColor());
        g.drawString(mc.font, "XP bottles: " + data.bottles, 5, 16, 0xFFFFFFFF);
        g.drawString(mc.font, "Villagers: " + data.villagers, 5, 27, 0xFFFFFFFF);
    }

    public static void reset() {
        data.bottles = 0;
        data.profit = 0;
        data.villagers = 0;
        save();
    }

    private static void load() {
        try {
            if (Files.exists(FILE)) {
                Data loaded = GSON.fromJson(Files.readString(FILE), Data.class);
                if (loaded != null) data = loaded;
            }
        } catch (Exception e) {
            System.err.println("[donuttrade] Could not load: " + e);
            // Keep the unreadable file so challenge progress is not overwritten.
            try {
                Files.copy(FILE, FILE.resolveSibling("donuttrade.broken.json"), StandardCopyOption.REPLACE_EXISTING);
            } catch (Exception ignored) {
            }
        }
    }

    public static void save() {
        try {
            Path temp = FILE.resolveSibling("donuttrade.json.tmp");
            Files.writeString(temp, GSON.toJson(data));
            Files.move(temp, FILE, StandardCopyOption.REPLACE_EXISTING);
        } catch (Exception e) {
            System.err.println("[donuttrade] Could not save: " + e);
        }
    }
}
