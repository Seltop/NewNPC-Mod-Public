package com.nyfaria.newnpcmod.client.screenshot;

import net.irisshaders.iris.Iris;

import java.io.IOException;
import java.lang.reflect.Method;

public class IrisAPIHelper {
    private static boolean CHECKED = false;
    private static Class<?> IRIS_CLAZZ;
    private static Class<?> IRIS_CONFIG_CLAZZ;
    private static Method IRIS_CONFIG_ACCESSOR;
    private static Method IRIS_CONFIG_IS_SHADERS_ENABLED;
    private static Method IRIS_CONFIG_SET_SHADERS_ENABLED;

    public IrisAPIHelper() {
    }

    private static void load() {
        if (!CHECKED) {
            try {
                IRIS_CLAZZ = Class.forName("net.irisshaders.iris.Iris");
            } catch (ClassNotFoundException ignored) {
            }
            CHECKED = true;
        }

    }

    public static boolean isAvailable() {
        load();
        return IRIS_CLAZZ != null;
    }

    public static boolean areShadersEnabled() {
        return isAvailable() && Iris.getIrisConfig().areShadersEnabled();
    }

    public static void setShadersEnabledAndApply(boolean value) {
        if (isAvailable()) {
            try {
                Iris.getIrisConfig().setShadersEnabled(value);
                Iris.getIrisConfig().save();
                Iris.reload();
            } catch (IOException var2) {
                IOException e = var2;
                e.printStackTrace();
            }

        }
    }
}
