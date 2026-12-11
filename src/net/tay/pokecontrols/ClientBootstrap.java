package net.tay.pokecontrols;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;

/** Client-only wiring. */
public final class ClientBootstrap {
    private ClientBootstrap() {
    }

    public static void init(IEventBus modBus, ModContainer container) {
        PokeConfig.load();
        NeoForge.EVENT_BUS.addListener(ClientTickEvent.Pre.class, ClientEvents::onTick);
        NeoForge.EVENT_BUS.addListener(ClientPlayerNetworkEvent.LoggingIn.class, ClientEvents::onLogin);
        NeoForge.EVENT_BUS.addListener(ClientPlayerNetworkEvent.LoggingOut.class, ClientEvents::onLogout);
        NeoForge.EVENT_BUS.addListener(ScreenEvent.Init.Post.class, ClientEvents::onScreenInit);
        // Mods list > Pokemon Controller Companion > Config opens the button list + settings.
        container.registerExtensionPoint(IConfigScreenFactory.class,
                (IConfigScreenFactory) (mod, parent) -> new HelpScreen(parent));
        PokeControlsMod.LOG.info("Pokemon Controller Companion active");
    }
}
