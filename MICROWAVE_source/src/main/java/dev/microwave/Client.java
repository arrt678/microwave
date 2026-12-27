package dev.microwave;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;

final class Client {
    private static int ticks, slow, fast;
    private static final int[] HISTORY = new int[60];
    private static int samples;

    /** Average and minimum of the last 60 one-second FPS readings in the world. */
    static String stats() {
        int n = Math.min(samples, HISTORY.length);
        if (n == 0) return "Средний/мин. FPS: пока нет данных";
        int sum = 0, min = Integer.MAX_VALUE;
        for (int i = 0; i < n; i++) { sum += HISTORY[i]; min = Math.min(min, HISTORY[i]); }
        return "Средний FPS: " + sum / n + " | мин.: " + min;
    }

    static void init() {
        Settings.load();
        MinecraftForge.EVENT_BUS.addListener(Client::onScreen);
        MinecraftForge.EVENT_BUS.addListener(Client::onTick);
        MinecraftForge.EVENT_BUS.addListener(Client::onRenderLiving);
    }

    /** Visual only: far peaceful creatures are not drawn. Players and enemies always are. */
    private static void onRenderLiving(RenderLivingEvent.Pre<?, ?> event) {
        if (!Settings.cull() || !"true".equals(Settings.DATA.getProperty("active"))
                || Settings.current().ordinal() > Profile.LOW.ordinal()) return;
        Minecraft mc = Minecraft.getInstance();
        LivingEntity e = event.getEntity();
        if (mc.level == null || mc.screen != null || mc.player == null
                || e instanceof Player || e instanceof Enemy || e.hasCustomName()) return;
        int limit = Settings.current() == Profile.MICROWAVE ? 32 : 48;
        if (e.distanceToSqr(mc.player) > limit * limit) event.setCanceled(true);
    }

    private static void onScreen(ScreenEvent.Init.Post event) {
        Screen s = event.getScreen();
        if (s instanceof OptionsScreen || s instanceof PauseScreen) {
            event.addListener(Button.builder(Component.literal("MICROWAVE"),
                    b -> Minecraft.getInstance().setScreen(new MenuScreen(s)))
                    .bounds(4, 4, 90, 20).build());
        }
    }

    private static void onTick(TickEvent.ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (!Settings.DATA.containsKey("profile")) {
            if (mc.screen instanceof TitleScreen) Settings.apply(Profile.MICROWAVE);
            return;
        }
        if (++ticks < 20) return;
        ticks = 0;
        if (mc.level == null || mc.screen != null || !mc.isWindowActive()) {
            slow = fast = 0;
            return;
        }
        int fps = mc.getFps();
        HISTORY[samples++ % HISTORY.length] = fps;
        if (!Settings.dynamic() || !"true".equals(Settings.DATA.getProperty("active"))) return;
        int view = mc.options.renderDistance().get();
        slow = fps < 30 ? slow + 1 : 0;
        fast = fps > 55 ? fast + 1 : 0;
        // Climbs back towards the chosen distance once FPS stays high.
        if (slow >= 10 && view > 2) { mc.options.renderDistance().set(view - 1); slow = 0; }
        if (fast >= 60 && view < Settings.target()) { mc.options.renderDistance().set(view + 1); fast = 0; }
    }
}
