package net.tay.pokecontrols;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.neoforged.fml.loading.FMLPaths;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** config/pokemon_controls.json. Also editable in game on the help screen. */
public final class PokeConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    /** Open the button list once per game session, a few seconds after joining a world. */
    public boolean showHelpOnJoin = true;
    /** Post a one-line button reminder in chat when joining a world. */
    public boolean chatHintOnJoin = true;
    /** While riding a Pokemon, the left stick also counts as the "Walk Forwards" key (sprint/boost need it). */
    public boolean rideForwardFix = true;

    private static PokeConfig instance = new PokeConfig();

    public static PokeConfig get() {
        return instance;
    }

    private static Path file() {
        return FMLPaths.CONFIGDIR.get().resolve("pokemon_controls.json");
    }

    public static void load() {
        try {
            Path f = file();
            if (Files.exists(f)) {
                PokeConfig read = GSON.fromJson(Files.readString(f, StandardCharsets.UTF_8), PokeConfig.class);
                if (read != null) {
                    instance = read;
                }
            }
        } catch (Exception e) {
            PokeControlsMod.LOG.warn("Pokemon Controller Companion: config unreadable, using defaults", e);
        }
        save();
    }

    public static void save() {
        try {
            Files.writeString(file(), GSON.toJson(instance), StandardCharsets.UTF_8);
        } catch (Exception e) {
            PokeControlsMod.LOG.warn("Pokemon Controller Companion: could not save config", e);
        }
    }
}
