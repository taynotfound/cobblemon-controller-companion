package net.tay.pokecontrols;

import net.minecraft.client.gui.screens.Screen;

import java.lang.reflect.Method;

/**
 * Cobblemon's battle screen only hides itself ("minimise", so you can walk around) when it sees
 * the send-out key typed as a character. Controlify never types characters, so the controller
 * button did nothing there. This calls the screen's own minimise code instead, with the same
 * checks Cobblemon makes (screen fully faded in, send-out cooldown over).
 */
public final class BattleMinimize {
    private BattleMinimize() {
    }

    public static final String BATTLE_GUI = "com.cobblemon.mod.common.client.gui.battle.BattleGUI";

    private static boolean looked;
    private static Method minimize;
    private static Object sendBinding;
    private static Method canAction;
    private static Object client;
    private static Method getOverlay;
    private static Method getOpacity;

    public static boolean isBattleScreen(Screen screen) {
        return screen != null && screen.getClass().getName().equals(BATTLE_GUI);
    }

    /** Returns true if the battle screen was minimised. */
    public static boolean tryMinimize(Screen screen) {
        if (!isBattleScreen(screen) || !lookUp(screen.getClass())) {
            return false;
        }
        try {
            if (getOpacity != null) {
                Object overlay = getOverlay.invoke(client);
                if (overlay != null && ((Number) getOpacity.invoke(overlay)).doubleValue() < 1.0) {
                    return false;
                }
            }
            if (canAction != null && !(Boolean) canAction.invoke(sendBinding)) {
                return false;
            }
            return (Boolean) minimize.invoke(screen);
        } catch (Throwable t) {
            PokeControlsMod.LOG.warn("Pokemon Controller Companion: could not minimise the battle", t);
            minimize = null;
            return false;
        }
    }

    private static boolean lookUp(Class<?> gui) {
        if (!looked) {
            looked = true;
            try {
                minimize = gui.getDeclaredMethod("minimizeBattle");
                minimize.setAccessible(true);
            } catch (Throwable t) {
                PokeControlsMod.LOG.warn("Pokemon Controller Companion: BattleGUI.minimizeBattle not found", t);
            }
            ClassLoader cl = gui.getClassLoader();
            try {
                Class<?> psb = Class.forName("com.cobblemon.mod.common.client.keybind.keybinds.PartySendBinding", false, cl);
                sendBinding = psb.getField("INSTANCE").get(null);
                canAction = psb.getMethod("canAction");
            } catch (Throwable t) {
                canAction = null;
            }
            try {
                Class<?> cc = Class.forName("com.cobblemon.mod.common.client.CobblemonClient", false, cl);
                client = cc.getField("INSTANCE").get(null);
                getOverlay = cc.getMethod("getBattleOverlay");
                getOpacity = getOverlay.getReturnType().getMethod("getOpacity");
            } catch (Throwable t) {
                getOpacity = null;
            }
        }
        return minimize != null;
    }
}
