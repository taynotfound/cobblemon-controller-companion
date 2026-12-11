package net.tay.pokecontrols;

import dev.isxander.controlify.api.ControlifyApi;
import dev.isxander.controlify.api.bind.InputBindingSupplier;
import dev.isxander.controlify.api.bind.ControlifyBindApi;
import dev.isxander.controlify.api.bind.InputBinding;
import dev.isxander.controlify.controller.ControllerEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Reads the live Controlify bindings so the help always shows what is really bound. */
public final class Buttons {
    private Buttons() {
    }

    /** Xbox-style names, which is what the ROG Ally's buttons are labelled. */
    private static final Map<String, String> NAMES = Map.ofEntries(
            Map.entry("button/south", "A"),
            Map.entry("button/east", "B"),
            Map.entry("button/west", "X"),
            Map.entry("button/north", "Y"),
            Map.entry("button/left_shoulder", "LB"),
            Map.entry("button/right_shoulder", "RB"),
            Map.entry("axis/left_trigger", "LT"),
            Map.entry("axis/right_trigger", "RT"),
            Map.entry("button/left_stick", "L3 (click left stick)"),
            Map.entry("button/right_stick", "R3 (click right stick)"),
            Map.entry("button/back", "View"),
            Map.entry("button/start", "Menu"),
            Map.entry("button/guide", "Guide"),
            Map.entry("button/dpad_up", "D-pad Up"),
            Map.entry("button/dpad_down", "D-pad Down"),
            Map.entry("button/dpad_left", "D-pad Left"),
            Map.entry("button/dpad_right", "D-pad Right"),
            Map.entry("button/left_paddle_1", "Left back button"),
            Map.entry("button/right_paddle_1", "Right back button"));

    public static Optional<ControllerEntity> controller() {
        try {
            return ControlifyApi.get().getCurrentController();
        } catch (Throwable t) {
            return Optional.empty();
        }
    }

    public static boolean usingController() {
        try {
            return ControlifyApi.get().currentInputMode().isController() && controller().isPresent();
        } catch (Throwable t) {
            return false;
        }
    }

    /** One supplier per binding id: they are looked up many times a second. */
    private static final Map<ResourceLocation, InputBindingSupplier> SUPPLIERS = new HashMap<>();
    private static final Map<String, ResourceLocation> IDS = new HashMap<>();

    public static InputBinding binding(ResourceLocation id) {
        Optional<ControllerEntity> c = controller();
        if (c.isEmpty()) {
            return null;
        }
        try {
            InputBindingSupplier supplier = SUPPLIERS.get(id);
            if (supplier == null) {
                supplier = ControlifyBindApi.get().createSupplier(id);
                SUPPLIERS.put(id, supplier);
            }
            return supplier.onOrNull(c.get());
        } catch (Throwable t) {
            return null;
        }
    }

    public static InputBinding binding(String id) {
        return binding(IDS.computeIfAbsent(id, ResourceLocation::parse));
    }

    /** Button picture + name, e.g. "(X) X", or a grey "not set". */
    public static MutableComponent label(String bindId) {
        InputBinding b = binding(bindId);
        if (b == null || b.isUnbound()) {
            return Component.literal("not set").withStyle(ChatFormatting.DARK_GRAY);
        }
        MutableComponent out = Component.empty();
        try {
            out.append(b.inputGlyph()).append(" ");
        } catch (Throwable ignored) {
            // no glyph font: the name below is enough
        }
        out.append(Component.literal(name(b)).withStyle(ChatFormatting.YELLOW));
        return out;
    }

    public static String name(InputBinding b) {
        try {
            List<ResourceLocation> inputs = b.boundInput().getRelevantInputs();
            StringBuilder sb = new StringBuilder();
            for (ResourceLocation rl : inputs) {
                if (!sb.isEmpty()) {
                    sb.append(" + ");
                }
                String path = rl.getPath();
                String n = NAMES.get(path);
                if (n == null) {
                    n = path.substring(path.indexOf('/') + 1).replace('_', ' ');
                }
                sb.append(n);
            }
            return sb.isEmpty() ? "?" : sb.toString();
        } catch (Throwable t) {
            return "?";
        }
    }
}
