package com.ghostmod.autochipped.common.config;

import com.ghostmod.autochipped.AutoChipped;
import dev.architectury.platform.Platform;
import net.mezzdev.config.api.Configs;
import net.mezzdev.config.api.IConfigRegistration;
import net.mezzdev.config.api.schema.IConfigSchema;
import net.mezzdev.config.api.schema.builder.IConfigCategoryBuilder;
import net.mezzdev.config.api.schema.builder.IConfigSchemaBuilder;
import net.mezzdev.config.api.value.IConfigValue;

public final class AutoChippedConfig {

    public static final IConfigValue<Integer> WORKBENCH_POWER_CAPACITY;
    public static final IConfigValue<Integer> WORKBENCH_ENERGY_PER_TICK;
    public static final IConfigValue<Integer> WORKBENCH_BASE_TICK_PER_CRAFT;

    public static final IConfigSchema SERVER;

    public static final int E_TO_FE = 4;

    private static class DEFAULTS {
        static final int CAPACITY = 2500;
        static final int MIN_CAPACITY = 100;
        static final int MAX_CAPACITY = Short.MAX_VALUE;

        static final int ENERGY_PER_TICK = 12;
        static final int MIN_ENERGY_PER_TICK = 1;
        static final int MAX_ENERGY_PER_TICK = 1000;

        static final int TICK_PER_CRAFT = 10;
        static final int MIN_TICK_PER_CRAFT = 1;
        static final int MAX_TICK_PER_CRAFT = 100;
    }

    static {
        IConfigRegistration registration = Configs.forMod(AutoChipped.MOD_ID);
        IConfigSchemaBuilder schema = registration.createServerSchemaBuilder(
                "server.ini",
                "config.auto_chipped"
        );
        IConfigCategoryBuilder workbench = schema.addCategory("auto_workbench");

        WORKBENCH_BASE_TICK_PER_CRAFT = workbench.addInteger("craft_speed_ticks", DEFAULTS.TICK_PER_CRAFT, DEFAULTS.MIN_TICK_PER_CRAFT, DEFAULTS.MAX_TICK_PER_CRAFT).build();
        if(Platform.isFabric()) {
            WORKBENCH_POWER_CAPACITY = workbench.addInteger("capacity", DEFAULTS.CAPACITY, DEFAULTS.MIN_CAPACITY, DEFAULTS.MAX_CAPACITY).build();
            WORKBENCH_ENERGY_PER_TICK = workbench.addInteger("craft_energy", DEFAULTS.ENERGY_PER_TICK, DEFAULTS.MIN_ENERGY_PER_TICK, DEFAULTS.MAX_ENERGY_PER_TICK).build();
        } else {
            WORKBENCH_POWER_CAPACITY = workbench.addInteger("capacity", DEFAULTS.CAPACITY * E_TO_FE, DEFAULTS.MIN_CAPACITY * E_TO_FE, DEFAULTS.MAX_CAPACITY * E_TO_FE).build();
            WORKBENCH_ENERGY_PER_TICK = workbench.addInteger("craft_energy", DEFAULTS.ENERGY_PER_TICK * E_TO_FE, DEFAULTS.MIN_ENERGY_PER_TICK * E_TO_FE, DEFAULTS.MAX_ENERGY_PER_TICK * E_TO_FE).build();
        }

        SERVER = schema.build();
    }

    public static void register() {}

    private AutoChippedConfig() {}
}
