package net.tay.pokecontrols.mixin;

import com.bedrockk.molang.runtime.MoLangRuntime;
import com.bedrockk.molang.runtime.value.DoubleValue;
import com.bedrockk.molang.runtime.value.MoValue;
import com.cobblemon.mod.common.api.molang.ExpressionLike;
import net.tay.pokecontrols.Guards;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.Map;

/**
 * One broken data-pack script must not take the world down.
 *
 * Legendary Monuments ships battle_victory scripts that assume every beaten NPC is a Cobblemon
 * NPC. Radical Cobblemon Trainers' trainers and gym leaders are not, so
 * {@code q.player.set_npc_variable(t.loser.npc, ...)} threw on every win, Cobblemon then failed
 * to stop the already finished battle, and the server crashed. A script that throws is now
 * skipped (logged once) and the other scripts still run.
 */
@Mixin(targets = "com.cobblemon.mod.common.CobblemonCallbacks", remap = false)
public abstract class CallbackGuardMixin {
    @Redirect(method = "run", remap = false, at = @At(value = "INVOKE", remap = false,
            target = "Lcom/cobblemon/mod/common/api/molang/ExpressionLike;resolve(Lcom/bedrockk/molang/runtime/MoLangRuntime;Ljava/util/Map;)Lcom/bedrockk/molang/runtime/value/MoValue;"))
    private MoValue pokemonControls$safeResolve(ExpressionLike script, MoLangRuntime runtime, Map<String, MoValue> context) {
        try {
            return script.resolve(runtime, context);
        } catch (Throwable t) {
            Guards.callbackFailed(t);
            return DoubleValue.ZERO;
        }
    }
}
