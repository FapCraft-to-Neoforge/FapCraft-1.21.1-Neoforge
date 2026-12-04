package com.chm.sexmod.client;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

/**
 * Опциональная проверка теневого прохода Iris без compile-time зависимости.
 */
public final class IrisCompat {
    private static final MethodHandle IS_SHADOW_PASS = resolveShadowPassHandle();

    private IrisCompat() {
    }

    public static boolean isRenderingShadowPass() {
        if (IS_SHADOW_PASS == null) {
            return false;
        }
        try {
            return (boolean) IS_SHADOW_PASS.invokeExact();
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static MethodHandle resolveShadowPassHandle() {
        try {
            Class<?> apiClass = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
            MethodHandles.Lookup lookup = MethodHandles.publicLookup();
            MethodHandle getInstance = lookup.findStatic(apiClass, "getInstance", MethodType.methodType(apiClass));
            Object api = getInstance.invoke();
            if (api == null) {
                return null;
            }
            MethodHandle isShadow = lookup.findVirtual(apiClass, "isRenderingShadowPass", MethodType.methodType(boolean.class));
            return isShadow.bindTo(api);
        } catch (Throwable ignored) {
            return null;
        }
    }
}
