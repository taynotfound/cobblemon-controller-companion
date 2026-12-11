package net.tay.pokecontrols;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentContents;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.contents.PlainTextContents;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Makes Cobblemon's "Press M" / "Press R" texts name the controller button. The key name is
 * replaced by a live piece of text that is resolved every time it is drawn: the controller button
 * while a controller is in use, the keyboard key otherwise. So texts Cobblemon built once at
 * start-up (the "Check out the starters!" popup) still switch when you pick up the controller.
 */
public final class KeyLabels {
    private KeyLabels() {
    }

    private static KeyMapping lastMapping;
    private static InputConstants.Key lastKey;

    public static void remember(KeyMapping mapping, InputConstants.Key key) {
        lastMapping = mapping;
        lastKey = key;
    }

    /** Called from Key.getDisplayName(); only acts right after Cobblemon's boundKey(). */
    public static Component wrap(InputConstants.Key key, Component original) {
        KeyMapping mapping = lastMapping;
        if (mapping == null || key != lastKey || original == null) {
            return null;
        }
        lastMapping = null;
        lastKey = null;
        // Cobblemon asks for these every frame (e.g. "Press R to battle" over each wild Pokemon),
        // so reuse the same live text instead of building a new one each time. A fresh wrapper is
        // still returned, in case a caller appends to it.
        String cacheKey = mapping.getName() + "|" + key.getName();
        LiveContents contents = WRAPPED.get(cacheKey);
        if (contents == null) {
            contents = new LiveContents(bindIdFor(mapping.getName()), original);
            WRAPPED.put(cacheKey, contents);
        }
        return MutableComponent.create(contents);
    }

    private static final Map<String, LiveContents> WRAPPED = new HashMap<>();
    /** Controller button labels, rebuilt once a second instead of on every draw. */
    private static final Map<String, Component> RESOLVED = new HashMap<>();
    private static int ticks;

    /** Called every client tick. */
    public static void tick() {
        if (++ticks >= 20) {
            ticks = 0;
            RESOLVED.clear();
        }
    }

    /** Controller label for this binding, or null to show the keyboard key. */
    private static Component resolve(String bindId) {
        if (RESOLVED.containsKey(bindId)) {
            return RESOLVED.get(bindId);
        }
        Component c = null;
        try {
            if (Buttons.usingController()) {
                var b = Buttons.binding(bindId);
                if (b != null && !b.isUnbound()) {
                    c = Buttons.label(bindId);
                }
            }
        } catch (Throwable ignored) {
            // fall back to the keyboard name
        }
        RESOLVED.put(bindId, c);
        return c;
    }

    static String bindIdFor(String keyName) {
        for (Actions.Action a : Actions.ALL) {
            if (a.keyMapping().equals(keyName)) {
                return a.bindId().toString();
            }
        }
        return "fabric-key-binding-api-v1:" + keyName;
    }

    private record LiveContents(String bindId, Component keyboard) implements ComponentContents {
        private Component current() {
            Component c = KeyLabels.resolve(bindId);
            return c != null ? c : keyboard;
        }

        @Override
        public <T> Optional<T> visit(FormattedText.StyledContentConsumer<T> consumer, Style style) {
            return current().visit(consumer, style);
        }

        @Override
        public <T> Optional<T> visit(FormattedText.ContentConsumer<T> consumer) {
            return current().visit(consumer);
        }

        @Override
        public Type<?> type() {
            return PlainTextContents.TYPE;
        }
    }
}
