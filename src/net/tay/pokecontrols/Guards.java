package net.tay.pokecontrols;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/** Logging for the crash guards (kept out of the mixin classes; called from the server thread). */
public final class Guards {
    private Guards() {
    }

    private static final Set<String> REPORTED = ConcurrentHashMap.newKeySet();

    public static void callbackFailed(Throwable t) {
        Throwable cause = t.getCause() != null ? t.getCause() : t;
        String text = String.valueOf(t.getMessage()).replace('\n', ' ');
        String head = text.length() > 160 ? text.substring(0, 160) + "..." : text;
        if (REPORTED.add(head)) {
            PokeControlsMod.LOG.warn("Pokemon Controller Companion: skipped a failing Cobblemon callback script ({}). {}",
                    cause.toString(), head);
        }
    }

    public static void stopFailed(Throwable t) {
        PokeControlsMod.LOG.warn("Pokemon Controller Companion: Showdown had already closed this battle ({}); ending it anyway.",
                t.toString());
    }
}
