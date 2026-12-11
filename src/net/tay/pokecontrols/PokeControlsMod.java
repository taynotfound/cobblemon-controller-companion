package net.tay.pokecontrols;

import com.mojang.logging.LogUtils;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import org.slf4j.Logger;

/**
 * Pokemon Controller Companion.
 *
 * Makes Cobblemon playable with a controller through Controlify, without touching Cobblemon's jar:
 * controller buttons for Cobblemon's own keys, a cursor in Cobblemon's mouse-only screens, the
 * riding "forward" fix, and an in-game list of every button.
 */
@Mod(PokeControlsMod.MOD_ID)
public final class PokeControlsMod {
    public static final String MOD_ID = "pokemon_controls";
    static final Logger LOG = LogUtils.getLogger();

    public PokeControlsMod(IEventBus modBus, ModContainer container) {
        if (FMLEnvironment.dist == Dist.CLIENT) {
            try {
                ClientBootstrap.init(modBus, container);
            } catch (Throwable t) {
                LOG.warn("Pokemon Controller Companion could not start - running without it", t);
            }
        }
    }
}
