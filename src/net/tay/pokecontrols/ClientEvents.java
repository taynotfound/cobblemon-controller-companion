package net.tay.pokecontrols;

import dev.isxander.controlify.api.bind.InputBinding;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public final class ClientEvents {
    private ClientEvents() {
    }

    /** Key mappings this mod is holding down right now, so it only ever releases its own presses. */
    private static final Set<String> held = new HashSet<>();
    /** Actions whose button has been up while in game, so the next press is a real new press. */
    private static final Set<String> armed = new HashSet<>();
    private static final Map<String, KeyMapping> keyCache = new HashMap<>();
    private static Field clickCount;
    private static boolean holdingForward;

    private static int ticksSinceJoin = -1;
    private static boolean helpShownThisSession;

    // ---------------------------------------------------------------- tick

    public static void onTick(ClientTickEvent.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        try {
            KeyLabels.tick();
            forwardButtons(mc);
            rideForward(mc);
            joinHelp(mc);
        } catch (Throwable t) {
            PokeControlsMod.LOG.warn("Pokemon Controller Companion tick failed", t);
        }
    }

    /**
     * Controller button held -> its keyboard key mapping held, press -> one click.
     *
     * A press only counts if the button was seen released while in game first. Without that, B
     * (which also closes screens) reopened the party screen the moment it closed it: the button
     * was still down on the first tick back in the world and looked like a new press.
     */
    private static void forwardButtons(Minecraft mc) {
        boolean active = mc.player != null && Buttons.usingController();
        // Radial menu picks arrive while its screen is still closing, so allow that screen too.
        boolean inGame = mc.screen == null
                || mc.screen.getClass().getName().contains("RadialMenuScreen");
        // In a battle only the send-out button does something: it hides the battle screen.
        boolean inBattle = BattleMinimize.isBattleScreen(mc.screen);
        for (Actions.Action action : Actions.ALL) {
            boolean allowed = active && (inGame || (inBattle && action == Actions.SEND_OUT));
            InputBinding b = active ? Buttons.binding(action.bindId()) : null;
            boolean raw = b != null && b.digitalNow();
            String id = action.id();
            String key = action.keyMapping();
            boolean wasHeld = held.contains(id);
            if (!allowed) {
                armed.remove(id);
            } else if (!raw) {
                armed.add(id);
            }
            if (allowed && raw && !wasHeld && armed.contains(id)) {
                armed.remove(id);
                held.add(id);
                if (inBattle) {
                    BattleMinimize.tryMinimize(mc.screen);
                } else if (Actions.HELP.equals(key)) {
                    mc.setScreen(new HelpScreen(mc.screen instanceof PauseScreen ? mc.screen : null));
                } else {
                    KeyMapping km = key(key);
                    if (km != null) {
                        km.setDown(true);
                        click(km);
                    }
                }
            } else if (wasHeld && !(allowed && raw)) {
                held.remove(id);
                KeyMapping km = Actions.HELP.equals(key) ? null : key(key);
                if (km != null) {
                    km.setDown(false);
                }
            }
        }
    }

    /**
     * Cobblemon's riding sprint/boost (horse, dolphin, rocket types) checks the keyboard "Walk
     * Forwards" key, which Controlify never presses: it moves you with the stick instead. While
     * riding a Pokemon, stick forward now also holds that key.
     */
    private static void rideForward(Minecraft mc) {
        boolean want = false;
        if (PokeConfig.get().rideForwardFix && mc.player != null && mc.screen == null && Buttons.usingController()) {
            Entity vehicle = mc.player.getVehicle();
            if (vehicle != null && vehicle.getClass().getName().startsWith("com.cobblemon.")) {
                InputBinding fwd = Buttons.binding("controlify:walk_forward");
                want = fwd != null && fwd.analogueNow() > 0.3f;
            }
        }
        if (want != holdingForward) {
            mc.options.keyUp.setDown(want);
            holdingForward = want;
        }
    }

    // ---------------------------------------------------------------- join: chat line + popup

    public static void onLogin(ClientPlayerNetworkEvent.LoggingIn event) {
        ticksSinceJoin = 0;
    }

    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        ticksSinceJoin = -1;
        held.clear();
        armed.clear();
        holdingForward = false;
    }

    private static void joinHelp(Minecraft mc) {
        if (ticksSinceJoin < 0 || mc.player == null) {
            return;
        }
        ticksSinceJoin++;
        if (ticksSinceJoin == 40 && PokeConfig.get().chatHintOnJoin) {
            mc.player.displayClientMessage(chatHint(), false);
        }
        // Wait until nothing else is open (e.g. Cobblemon's starter picker on a new world).
        if (ticksSinceJoin >= 60 && !helpShownThisSession && PokeConfig.get().showHelpOnJoin && mc.screen == null) {
            helpShownThisSession = true;
            mc.setScreen(new HelpScreen(null));
        }
        if (ticksSinceJoin > 100000) {
            ticksSinceJoin = 101;
        }
    }

    private static Component chatHint() {
        MutableComponent c = Component.literal("[Controller] ").withStyle(ChatFormatting.GOLD);
        c.append(Buttons.label(Actions.SEND_OUT.bindId().toString())).append(white(" send out  "));
        c.append(Buttons.label(Actions.SUMMARY.bindId().toString())).append(white(" party  "));
        c.append(Buttons.label(Actions.PARTY_UP.bindId().toString())).append(white("/"));
        c.append(Buttons.label(Actions.PARTY_DOWN.bindId().toString())).append(white(" pick Pokémon  "));
        c.append(Buttons.label("controlify:radial_menu")).append(white(" wheel menu (\"Controller help\" = all buttons)"));
        return c;
    }

    private static MutableComponent white(String s) {
        return Component.literal(s).withStyle(ChatFormatting.WHITE);
    }

    // ---------------------------------------------------------------- pause menu button

    public static void onScreenInit(ScreenEvent.Init.Post event) {
        Screen screen = event.getScreen();
        if (screen instanceof PauseScreen pause && pause.showsPauseMenu()) {
            event.addListener(Button.builder(Component.literal("Controller buttons"),
                            b -> Minecraft.getInstance().setScreen(new HelpScreen(screen)))
                    .bounds(4, 4, 120, 20).build());
        }
    }

    // ---------------------------------------------------------------- key helpers

    private static KeyMapping key(String name) {
        KeyMapping cached = keyCache.get(name);
        if (cached != null) {
            return cached;
        }
        for (KeyMapping km : Minecraft.getInstance().options.keyMappings) {
            if (km.getName().equals(name)) {
                keyCache.put(name, km);
                return km;
            }
        }
        return null;
    }

    /** One press for consumeClick() users (Cobblemon's keys, vanilla drop). */
    private static void click(KeyMapping km) {
        try {
            if (clickCount == null) {
                clickCount = KeyMapping.class.getDeclaredField("clickCount");
                clickCount.setAccessible(true);
            }
            clickCount.setInt(km, clickCount.getInt(km) + 1);
        } catch (Throwable t) {
            PokeControlsMod.LOG.warn("Pokemon Controller Companion: could not press {}", km.getName(), t);
        }
    }
}
