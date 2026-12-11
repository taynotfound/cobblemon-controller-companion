package net.tay.pokecontrols;

import dev.isxander.controlify.api.ControlifyApi;
import dev.isxander.controlify.api.bind.ControlifyBindApi;
import dev.isxander.controlify.api.entrypoint.ControlifyEntrypoint;
import dev.isxander.controlify.api.entrypoint.InitContext;
import dev.isxander.controlify.api.entrypoint.PreInitContext;
import dev.isxander.controlify.bindings.BindContext;
import dev.isxander.controlify.bindings.input.ButtonInput;
import dev.isxander.controlify.screenop.ScreenProcessor;
import dev.isxander.controlify.screenop.ScreenProcessorProvider;
import dev.isxander.controlify.virtualmouse.VirtualMouseBehaviour;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;

/** Found by Controlify through META-INF/services. */
public final class ControlifyEntry implements ControlifyEntrypoint {
    /**
     * Mouse-only screens (no vanilla widgets to step through with the stick): the controller cursor
     * is switched on in these. Container screens already get it from Controlify.
     */
    private static final List<String> CURSOR_SCREENS = List.of(
            "com.cobblemon.mod.common.client.gui.battle.BattleGUI",
            "com.cobblemon.mod.common.client.gui.interact.battleRequest.BattleConfigureGUI",
            "com.cobblemon.mod.common.client.gui.interact.moveselect.MoveSelectGUI",
            "com.cobblemon.mod.common.client.gui.interact.partyselect.PartySelectGUI",
            "com.cobblemon.mod.common.client.gui.interact.wheel.InteractWheelGUI",
            "com.cobblemon.mod.common.client.gui.pc.PCGUI",
            "com.cobblemon.mod.common.client.gui.pokedex.PokedexGUI",
            "com.cobblemon.mod.common.client.gui.pokenav.PokeNav",
            "com.cobblemon.mod.common.client.gui.startselection.StarterSelectionScreen",
            "com.cobblemon.mod.common.client.gui.summary.Summary",
            "com.cobblemon.mod.common.client.gui.trade.TradeGUI",
            "com.cobblemon.mod.common.client.gui.dialogue.DialogueScreen",
            "com.gitlab.srcmc.rctmod.client.screens.ProgressGraphScreen",
            "com.gitlab.srcmc.rctmod.client.screens.TrainerCardScreen",
            "com.jorgaomc.legendarymonuments.screens.RegiStatueScreen",
            "com.jorgaomc.legendarymonuments.screens.SystemUpgradesScreen",
            // Xaero's world map is dragged and zoomed with the mouse; its waypoint list is drawn by hand.
            "xaero.map.gui.GuiMap",
            "xaero.common.gui.GuiWaypoints",
            // Patchouli books (Cobblepedia): Controlify matches the exact class, so list every page type.
            "vazkii.patchouli.client.book.gui.GuiBookLanding",
            "vazkii.patchouli.client.book.gui.GuiBookCategory",
            "vazkii.patchouli.client.book.gui.GuiBookEntry",
            "vazkii.patchouli.client.book.gui.GuiBookEntryList",
            "vazkii.patchouli.client.book.gui.GuiBookHistory",
            "vazkii.patchouli.client.book.gui.GuiBookIndex",
            "vazkii.patchouli.client.book.gui.GuiBookWriter",
            "com.tiviacz.travelersbackpack.client.screens.ToolsScreen");

    @Override
    public void onControlifyPreInit(PreInitContext ctx) {
        ControlifyBindApi api = ctx.bindings();
        Component category = Component.literal("Pokémon (Pokemon Controller Companion)");
        for (Actions.Action action : Actions.ALL) {
            ResourceLocation icon = null;
            if (action.radialItem() != null) {
                icon = ResourceLocation.fromNamespaceAndPath(PokeControlsMod.MOD_ID, "radial/" + action.id());
                String itemId = action.radialItem();
                api.registerRadialIcon(icon, (graphics, x, y, delta) -> graphics.renderItem(stack(itemId), x, y));
            }
            final ResourceLocation radialIcon = icon;
            api.registerBinding(builder -> {
                builder.id(action.bindId())
                        .name(Component.literal(action.label()))
                        .description(Component.literal("Added by Pokemon Controller Companion"))
                        .category(category)
                        .allowedContexts(BindContext.IN_GAME);
                if (action.defaultButton() != null) {
                    builder.defaultInput(new ButtonInput(action.defaultButton()));
                }
                if (radialIcon != null) {
                    builder.radialCandidate(radialIcon);
                }
                return builder;
            });
        }
        PokeControlsMod.LOG.info("Pokemon Controller Companion: {} Controlify bindings registered", Actions.ALL.size());
    }

    @Override
    public void onControlifyInit(InitContext ctx) {
        int found = 0;
        for (String name : CURSOR_SCREENS) {
            try {
                @SuppressWarnings("unchecked")
                Class<net.minecraft.client.gui.screens.Screen> cls =
                        (Class<net.minecraft.client.gui.screens.Screen>) Class.forName(name, false,
                                ControlifyEntry.class.getClassLoader());
                ScreenProcessorProvider.registerProvider(cls, CursorProcessor::new);
                found++;
            } catch (ClassNotFoundException | LinkageError e) {
                // That mod is not installed: nothing to do.
            } catch (Throwable t) {
                PokeControlsMod.LOG.warn("Pokemon Controller Companion: no cursor for {}", name, t);
            }
        }
        PokeControlsMod.LOG.info("Pokemon Controller Companion: controller cursor enabled in {} screens", found);
    }

    @Override
    public void onControllersDiscovered(ControlifyApi api) {
    }

    private static ItemStack stack(String id) {
        Item item = BuiltInRegistries.ITEM.get(ResourceLocation.parse(id));
        return new ItemStack(item == Items.AIR ? Items.PAPER : item);
    }

    private static final class CursorProcessor extends ScreenProcessor<net.minecraft.client.gui.screens.Screen> {
        CursorProcessor(net.minecraft.client.gui.screens.Screen screen) {
            super(screen);
        }

        @Override
        public VirtualMouseBehaviour virtualMouseBehaviour() {
            return VirtualMouseBehaviour.ENABLED;
        }
    }
}
