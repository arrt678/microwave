package dev.microwave;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

final class MenuScreen extends Screen {
    private final Screen parent;

    MenuScreen(Screen parent) {
        super(Component.literal("MICROWAVE ULTRA OPTIMIZER"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int left = width / 2 - 155;
        Profile[] all = Profile.values();
        for (int i = 0; i < all.length; i++) {
            Profile p = all[i];
            add(p.name().replace('_', '-'), left + (i % 2) * 160, 46 + (i / 2) * 21, 150, () -> Settings.apply(p));
        }
        add("МАКСИМАЛЬНЫЙ FPS", left, 132, 310, () -> {
            Settings.apply(Profile.MICROWAVE);
            minecraft.options.renderDistance().set(2);
            minecraft.options.framerateLimit().set(260);
            Settings.DATA.setProperty("target", "2");
            Settings.save();
            minecraft.options.save();
        });
        add("ОПТИМИЗИРОВАТЬ МОЙ ПК", left, 153, 310, () -> Settings.apply(Settings.detect()));
        add("ВЕРНУТЬ МОИ НАСТРОЙКИ", left, 174, 310, Settings::restore);
        add("Авторегулировка: " + (Settings.dynamic() ? "ВКЛ" : "ВЫКЛ"), left, 195, 150, () -> {
            Settings.DATA.setProperty("dynamic", String.valueOf(!Settings.dynamic()));
            Settings.save();
        });
        add("Дальние мирные мобы: " + (Settings.cull() ? "СКРЫТЫ" : "ВИДНЫ"), left + 160, 195, 150, () -> {
            Settings.DATA.setProperty("cull", String.valueOf(!Settings.cull()));
            Settings.save();
        });
        add("Готово", left, 216, 310, this::onClose);
    }

    private void add(String text, int x, int y, int w, Runnable action) {
        addRenderableWidget(Button.builder(Component.literal(text), b -> {
            action.run();
            if (minecraft.screen == this) rebuildWidgets();
        }).bounds(x, y, w, 20).build());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        super.render(g, mouseX, mouseY, partial);
        Runtime rt = Runtime.getRuntime();
        long used = (rt.totalMemory() - rt.freeMemory()) >> 20;
        g.drawCenteredString(font, title, width / 2, 12, 0xFFFFFF);
        g.drawCenteredString(font, "FPS: " + minecraft.getFps() + " | RAM: " + used + "/" + (rt.maxMemory() >> 20)
                + " МБ | " + Settings.current().name(), width / 2, 26, 0xFFFF55);
        int chunks = minecraft.level == null ? 0 : minecraft.level.getChunkSource().getLoadedChunksCount();
        g.drawCenteredString(font, Client.stats() + " | чанков: " + chunks, width / 2, 36, 0xAAAAAA);
    }

    @Override
    public void onClose() { minecraft.setScreen(parent); }
}
