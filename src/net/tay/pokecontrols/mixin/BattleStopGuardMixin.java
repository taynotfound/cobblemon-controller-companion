package net.tay.pokecontrols.mixin;

import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import net.tay.pokecontrols.Guards;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * When a battle errors after Showdown has already finished it, Cobblemon's stop() tries to tell
 * Showdown again, that throws ("Cannot read property 'write' of undefined") and the whole server
 * goes down. Swallow that one message so stop() can go on to end the battle normally.
 */
@Mixin(targets = "com.cobblemon.mod.common.api.battles.model.PokemonBattle", remap = false)
public abstract class BattleStopGuardMixin {
    @Redirect(method = "stop", remap = false, at = @At(value = "INVOKE", remap = false,
            target = "Lcom/cobblemon/mod/common/api/battles/model/PokemonBattle;writeShowdownAction([Ljava/lang/String;)V"))
    private void pokemonControls$safeStop(PokemonBattle battle, String[] messages) {
        try {
            battle.writeShowdownAction(messages);
        } catch (Throwable t) {
            Guards.stopFailed(t);
        }
    }
}
