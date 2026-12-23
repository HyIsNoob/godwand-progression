package net.godwand.progression;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/** Registers the per-player gate from God Wand API 4 by reflection, so the addon still builds against older jars. */
final class SkillGateBridge {
    private SkillGateBridge() {}

    static void install() {
        Class<?> api;
        try {
            api = Class.forName("net.godwand.api.GodWandApi");
            Class<?> gateType = Class.forName("net.godwand.api.SkillGate");
            Object gate = proxy(gateType, "allows", args -> {
                ServerPlayer player = (ServerPlayer) args[0];
                String skill = id(args[1]);
                return Progression.knows(player, skill) || Scrolls.allows(player, skill);
            });
            api.getMethod("registerSkillGate", gateType).invoke(null, gate);
            Progression.LOG.info("Skill progression is active");
        } catch (ReflectiveOperationException | LinkageError e) {
            Progression.LOG.warn("This God Wand has no skill gate API (needs God Wand 1.10.0 or newer); every skill stays unlocked.");
            return;
        }
        try {
            Class<?> listenerType = Class.forName("net.godwand.api.GodWandApi$SkillCastListener");
            Object listener = proxy(listenerType, "onSkillCast", args -> {
                if (args[1] instanceof ServerPlayer player) Scrolls.onCast(player, id(args[2]));
                return null;
            });
            api.getMethod("registerCastListener", listenerType).invoke(null, listener);
            Map<String, Method> domains = new HashMap<>();
            for (String[] d : new String[][]{{"ice_domain", "hasActiveIceDomain"}, {"crimson_shrine", "hasActiveCrimsonShrine"}, {"purple", "hasActiveEventHorizon"}}) {
                try { domains.put(d[0], api.getMethod(d[1], LivingEntity.class)); } catch (NoSuchMethodException ignored) {}
            }
            Scrolls.domainUp = (player, skill) -> {
                Method m = domains.get(skill);
                try { return m != null && (boolean) m.invoke(null, player); } catch (ReflectiveOperationException e) { return false; }
            };
        } catch (ReflectiveOperationException | LinkageError e) {
            Progression.LOG.warn("This God Wand has no cast listener API; scrollCasts cannot spend cards and stays off.");
            Progression.scrollCasts = () -> false;
        }
    }

    private static String id(Object skill) { return ((Enum<?>) skill).name().toLowerCase(Locale.ROOT); }

    private interface Body { Object run(Object[] args); }

    private static Object proxy(Class<?> type, String method, Body body) {
        InvocationHandler handler = (proxy, m, args) -> switch (m.getName()) {
            case "hashCode" -> System.identityHashCode(proxy);
            case "equals" -> proxy == args[0];
            case "toString" -> "godwand_progression " + method;
            default -> m.getName().equals(method) ? body.run(args) : null;
        };
        return Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, handler);
    }
}
