package net.godwand.progression;

import net.minecraft.server.level.ServerPlayer;

import java.lang.reflect.Proxy;
import java.util.Locale;

/** Registers the per-player gate from God Wand API 4 by reflection, so the addon still builds against older jars. */
final class SkillGateBridge {
    private SkillGateBridge() {}

    static void install() {
        try {
            Class<?> gateType = Class.forName("net.godwand.api.SkillGate");
            Object gate = Proxy.newProxyInstance(gateType.getClassLoader(), new Class<?>[]{gateType}, (proxy, method, args) ->
                    switch (method.getName()) {
                        case "allows" -> Progression.knows((ServerPlayer) args[0], ((Enum<?>) args[1]).name().toLowerCase(Locale.ROOT));
                        case "hashCode" -> System.identityHashCode(proxy);
                        case "equals" -> proxy == args[0];
                        default -> "godwand_progression skill gate";
                    });
            Class.forName("net.godwand.api.GodWandApi").getMethod("registerSkillGate", gateType).invoke(null, gate);
            Progression.LOG.info("Skill progression is active");
        } catch (ReflectiveOperationException | LinkageError e) {
            Progression.LOG.warn("This God Wand has no skill gate API (needs God Wand 1.10.0 or newer); every skill stays unlocked.");
        }
    }
}
