package com.deathqueue;

import net.minecraftforge.common.ForgeConfigSpec;

/**
 * Archivo: config/deathqueue-common.toml
 * Todos los tiempos estan en TICKS (20 ticks = 1 segundo).
 */
public final class DQConfig {

    public static final ForgeConfigSpec SPEC;

    public static final ForgeConfigSpec.DoubleValue VOLUME;
    public static final ForgeConfigSpec.DoubleValue PITCH;

    public static final ForgeConfigSpec.ConfigValue<String> SND_JUGADOR;
    public static final ForgeConfigSpec.ConfigValue<String> SND_NUMBER_PATTERN;
    public static final ForgeConfigSpec.ConfigValue<String> SND_ELIMINADO;
    public static final ForgeConfigSpec.ConfigValue<String> SND_ELIMINAR;
    public static final ForgeConfigSpec.ConfigValue<String> SND_PASA;

    public static final ForgeConfigSpec.IntValue NUMBER_DELAY;
    public static final ForgeConfigSpec.IntValue ELIMINADO_DELAY;
    public static final ForgeConfigSpec.IntValue ELIMINAR_DELAY;
    public static final ForgeConfigSpec.IntValue ELIMINACION_LENGTH;
    public static final ForgeConfigSpec.IntValue PASA_LENGTH;
    public static final ForgeConfigSpec.IntValue GAP;
    public static final ForgeConfigSpec.IntValue MAX_QUEUE;

    public static final ForgeConfigSpec.BooleanValue SHORTEN_WHEN_WAITING;
    public static final ForgeConfigSpec.IntValue SHORT_ELIMINADO_DELAY;
    public static final ForgeConfigSpec.IntValue SHORT_LENGTH;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();

        b.comment("Reproduccion").push("playback");
        VOLUME = b.comment("Volumen de los sonidos")
                .defineInRange("volume", 0.6D, 0.0D, 10.0D);
        PITCH = b.comment("Pitch de los sonidos")
                .defineInRange("pitch", 1.0D, 0.5D, 2.0D);
        b.pop();

        b.comment("IDs de los sonidos (los de sounds.json del resource pack)").push("sounds");
        SND_JUGADOR = b.define("jugador", "minecraft:audio.jugador");
        SND_NUMBER_PATTERN = b.comment("%d se reemplaza por el numero de jugador")
                .define("numberPattern", "minecraft:audio.%d");
        SND_ELIMINADO = b.define("eliminado", "minecraft:audio.eliminado");
        SND_ELIMINAR = b.define("eliminar", "minecraft:sfx.eliminar");
        SND_PASA = b.comment("Cambia este ID por el nombre real que tengas en sounds.json")
                .define("pasa", "minecraft:audio.jugadorpasa");
        b.pop();

        b.comment("Secuencia de eliminacion (ticks desde que empieza su turno)").push("eliminacion");
        NUMBER_DELAY = b.comment("Cuando suena el numero (40 = 2 s)")
                .defineInRange("numberDelay", 40, 0, 12000);
        ELIMINADO_DELAY = b.comment("Cuando suena 'eliminado' (70 = 3.5 s)")
                .defineInRange("eliminadoDelay", 70, 0, 12000);
        ELIMINAR_DELAY = b.comment("Cuando suena sfx.eliminar (90 = 4.5 s)")
                .defineInRange("eliminarDelay", 90, 0, 12000);
        ELIMINACION_LENGTH = b.comment("Duracion total del turno (120 = 6 s). Hasta que no pasa, no empieza el siguiente")
                .defineInRange("length", 120, 1, 12000);
        b.pop();

        b.comment("Secuencia de 'jugador pasa'").push("pasa");
        PASA_LENGTH = b.comment("Duracion total del turno (100 = 5 s; el audio dura 4.84 s)")
                .defineInRange("length", 100, 1, 12000);
        b.pop();

        b.comment("Cola").push("queue");
        GAP = b.comment("Ticks de pausa extra entre una secuencia y la siguiente")
                .defineInRange("gap", 0, 0, 12000);
        MAX_QUEUE = b.comment("Maximo de secuencias esperando (el resto se descarta)")
                .defineInRange("maxQueue", 50, 1, 10000);
        b.pop();

        b.comment("Version corta para cuando hay varias en espera").push("short");
        SHORTEN_WHEN_WAITING = b.comment("Si es true, una eliminacion que entra mientras ya hay otra sonando o en espera",
                        "solo reproduce numero + eliminado (sin 'jugador' ni sfx.eliminar)")
                .define("enabled", false);
        SHORT_ELIMINADO_DELAY = b.comment("Cuando suena 'eliminado' en la version corta (35 = 1.75 s)")
                .defineInRange("eliminadoDelay", 35, 0, 12000);
        SHORT_LENGTH = b.comment("Duracion total de la version corta (55 = 2.75 s)")
                .defineInRange("length", 55, 1, 12000);
        b.pop();

        SPEC = b.build();
    }

    private DQConfig() {
    }
}
