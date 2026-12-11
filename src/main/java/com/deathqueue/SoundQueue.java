package com.deathqueue;

import net.minecraft.core.Holder;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Cola de secuencias de audio. Solo se reproduce una secuencia a la vez;
 * las demas esperan su turno en orden de llegada.
 */
public final class SoundQueue {

    private record Step(int tick, ResourceLocation sound) {
    }

    private static final class Sequence {
        final List<Step> steps;
        final int length;
        int elapsed = 0;
        int next = 0;

        Sequence(List<Step> steps, int length) {
            this.steps = steps;
            this.length = length;
        }
    }

    private static final ArrayDeque<Sequence> QUEUE = new ArrayDeque<>();
    private static Sequence current = null;
    private static int gapLeft = 0;

    private SoundQueue() {
    }

    /** @return secuencias que van antes que esta, o -1 si la cola esta llena. */
    public static int addEliminado(int number) {
        if (QUEUE.size() >= DQConfig.MAX_QUEUE.get()) {
            return -1;
        }
        boolean busy = current != null || !QUEUE.isEmpty();
        List<Step> steps = new ArrayList<>();
        int length;

        if (busy && DQConfig.SHORTEN_WHEN_WAITING.get()) {
            addStep(steps, 0, String.format(DQConfig.SND_NUMBER_PATTERN.get(), number));
            addStep(steps, DQConfig.SHORT_ELIMINADO_DELAY.get(), DQConfig.SND_ELIMINADO.get());
            length = DQConfig.SHORT_LENGTH.get();
        } else {
            addStep(steps, 0, DQConfig.SND_JUGADOR.get());
            addStep(steps, DQConfig.NUMBER_DELAY.get(), String.format(DQConfig.SND_NUMBER_PATTERN.get(), number));
            addStep(steps, DQConfig.ELIMINADO_DELAY.get(), DQConfig.SND_ELIMINADO.get());
            addStep(steps, DQConfig.ELIMINAR_DELAY.get(), DQConfig.SND_ELIMINAR.get());
            length = DQConfig.ELIMINACION_LENGTH.get();
        }
        return enqueue(steps, length);
    }

    /** @return secuencias que van antes que esta, o -1 si la cola esta llena. */
    public static int addPasa() {
        if (QUEUE.size() >= DQConfig.MAX_QUEUE.get()) {
            return -1;
        }
        List<Step> steps = new ArrayList<>();
        addStep(steps, 0, DQConfig.SND_PASA.get());
        return enqueue(steps, DQConfig.PASA_LENGTH.get());
    }

    public static void clear() {
        QUEUE.clear();
        current = null;
        gapLeft = 0;
    }

    public static int waiting() {
        return QUEUE.size();
    }

    public static boolean playing() {
        return current != null;
    }

    public static void tick(MinecraftServer server) {
        if (current == null) {
            if (gapLeft > 0) {
                gapLeft--;
                return;
            }
            current = QUEUE.poll();
            if (current == null) {
                return;
            }
        }

        while (current.next < current.steps.size()
                && current.steps.get(current.next).tick() <= current.elapsed) {
            play(server, current.steps.get(current.next).sound());
            current.next++;
        }

        current.elapsed++;
        if (current.elapsed >= current.length) {
            current = null;
            gapLeft = DQConfig.GAP.get();
        }
    }

    private static int enqueue(List<Step> steps, int length) {
        steps.sort(Comparator.comparingInt(Step::tick));
        int ahead = QUEUE.size() + (current != null ? 1 : 0);
        QUEUE.add(new Sequence(steps, length));
        return ahead;
    }

    private static void addStep(List<Step> steps, int tick, String id) {
        ResourceLocation loc = ResourceLocation.tryParse(id);
        if (loc == null) {
            DeathQueueMod.LOGGER.warn("[DeathQueue] ID de sonido invalido en la config: {}", id);
            return;
        }
        steps.add(new Step(tick, loc));
    }

    private static void play(MinecraftServer server, ResourceLocation id) {
        float volume = DQConfig.VOLUME.get().floatValue();
        float pitch = DQConfig.PITCH.get().floatValue();
        Holder<SoundEvent> sound = Holder.direct(SoundEvent.createVariableRangeEvent(id));

        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            player.connection.send(new ClientboundSoundPacket(
                    sound, SoundSource.MASTER,
                    player.getX(), player.getY(), player.getZ(),
                    volume, pitch, player.getRandom().nextLong()));
        }
    }
}
