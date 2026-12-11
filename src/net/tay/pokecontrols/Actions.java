package net.tay.pokecontrols;

import dev.isxander.controlify.controller.input.GamepadInputs;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

/**
 * The controller actions this mod adds to Controlify (Controlify > Controls > "Pokemon").
 *
 * Each one presses a keyboard key mapping by its translation key, looked up when pressed, so a
 * missing mod (e.g. no Traveler's Backpack) just makes that action do nothing.
 */
public final class Actions {
    private Actions() {
    }

    public record Action(String id, String label, String keyMapping, ResourceLocation defaultButton,
                         String radialItem) {
        public ResourceLocation bindId() {
            return ResourceLocation.fromNamespaceAndPath(PokeControlsMod.MOD_ID, id);
        }
    }

    /** keyMapping "help" = open this mod's help screen instead of pressing a key. */
    public static final String HELP = "help";

    public static final Action SEND_OUT = new Action("send_out", "Send out Pokémon / battle",
            "key.cobblemon.throwpartypokemon", GamepadInputs.WEST_BUTTON, "cobblemon:poke_ball");
    public static final Action SUMMARY = new Action("summary", "Party & summary",
            "key.cobblemon.summary", GamepadInputs.EAST_BUTTON, "cobblemon:poke_ball");
    public static final Action PARTY_UP = new Action("party_up", "Party: previous Pokémon",
            "key.cobblemon.upshiftparty", GamepadInputs.DPAD_LEFT_BUTTON, null);
    public static final Action PARTY_DOWN = new Action("party_down", "Party: next Pokémon",
            "key.cobblemon.downshiftparty", GamepadInputs.DPAD_DOWN_BUTTON, null);
    public static final Action HIDE_PARTY = new Action("hide_party", "Hide party bar",
            "key.cobblemon.hideparty", null, "cobblemon:great_ball");
    public static final Action BACKPACK = new Action("backpack", "Open backpack",
            "key.travelersbackpack.inventory", null, "travelersbackpack:standard");
    public static final Action DROP_ONE = new Action("drop_one", "Drop one item",
            "key.drop", null, "minecraft:dropper");
    public static final Action HELP_SCREEN = new Action("help", "Controller help (button list)",
            HELP, null, "minecraft:book");

    public static final List<Action> ALL = List.of(SEND_OUT, SUMMARY, PARTY_UP, PARTY_DOWN, HIDE_PARTY,
            BACKPACK, DROP_ONE, HELP_SCREEN);
}
