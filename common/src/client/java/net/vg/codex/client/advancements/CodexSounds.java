package net.vg.codex.client.advancements;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import java.util.ArrayList;
import java.util.List;

/** Small UI sounds for the quest book. All of them respect the Codex sound setting. */
public final class CodexSounds {
    private record Note(long at, SoundEvent sound, float pitch, float volume) { }
    private static final List<Note> QUEUE = new ArrayList<>();
    private static long jingleAt, blipAt, pageAt;
    private CodexSounds() { }

    /** Note block pitch for a note number (0 = F#3, 12 = F#4, 24 = F#5). */
    private static float note(int n) { return (float) Math.pow(2, (n - 12) / 12.0); }
    private static void play(SoundEvent sound, float pitch, float volume) {
        if (!CodexClientSettings.sounds) return;
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(sound, pitch, volume));
    }
    private static void later(int ticks, SoundEvent sound, float pitch, float volume) {
        QUEUE.add(new Note(System.nanoTime() + ticks * 50_000_000L, sound, pitch, volume));
    }

    /** Quest finished: a rising C major bell arpeggio with a chime on top of the last note. */
    public static void jingle() {
        long now = System.nanoTime();
        if (!CodexClientSettings.sounds || now - jingleAt < 2_000_000_000L) return;
        jingleAt = now;
        SoundEvent bell = SoundEvents.NOTE_BLOCK_BELL.value(), chime = SoundEvents.NOTE_BLOCK_CHIME.value();
        play(bell, note(6), 0.45F);
        later(3, bell, note(10), 0.45F);
        later(6, bell, note(13), 0.45F);
        later(9, bell, note(18), 0.5F);
        later(9, chime, note(18), 0.35F);
    }
    public static boolean jingled() { return System.nanoTime() - jingleAt < 2_000_000_000L; }

    /** Opening the book or switching chapters. */
    public static void pageTurn() {
        long now = System.nanoTime();
        if (now - pageAt < 150_000_000L) return;
        pageAt = now;
        play(net.vg.codex.CodexSoundEvents.BOOK_PAGE, 0.97F + (float) Math.random() * 0.08F, 0.6F);
    }

    /** Opening the quest book: the cover drops open, then a page settles. */
    public static void open() {
        long now = System.nanoTime();
        if (now - pageAt < 150_000_000L) return;
        pageAt = now;
        play(net.vg.codex.CodexSoundEvents.BOOK_OPEN, 1F, 0.55F);
        later(3, net.vg.codex.CodexSoundEvents.BOOK_PAGE, 1.1F, 0.4F);
    }

    /** Chapter celebration: a small bell, a rising bell arpeggio and a chime that rings out. */
    public static void chapter() {
        if (!CodexClientSettings.sounds) return;
        jingleAt = System.nanoTime();
        SoundEvent bell = SoundEvents.NOTE_BLOCK_BELL.value(), chime = SoundEvents.NOTE_BLOCK_CHIME.value();
        play(net.vg.codex.CodexSoundEvents.CHAPTER_COMPLETE, 1F, 0.6F);
        later(4, bell, note(13), 0.4F);
        later(7, bell, note(17), 0.4F);
        later(10, bell, note(20), 0.45F);
        later(14, bell, note(25), 0.5F);
        later(14, chime, note(25), 0.4F);
        later(18, SoundEvents.AMETHYST_BLOCK_CHIME, 1.2F, 0.8F);
    }

    /** Items handed in for a delivery task. */
    public static void deliver() {
        play(net.vg.codex.CodexSoundEvents.DELIVER, 1F, 0.7F);
        later(2, SoundEvents.ITEM_PICKUP, 0.8F, 0.25F);
    }

    private static SimpleSoundInstance lastBlip;

    /**
     * Story text voice: a soft harp pluck about nine times a second. The speaker sets the base pitch, and each
     * letter nudges it a little (vowels a bit higher), so the same word always sounds the same. The previous
     * pluck is cut off when the next one starts, which keeps it short instead of ringing.
     */
    public static void blip(String speaker, int letter) {
        long now = System.nanoTime();
        if (!CodexClientSettings.sounds || !CodexClientSettings.voice || now - blipAt < 110_000_000L) return;
        blipAt = now;
        int voice = Math.floorMod(speaker.hashCode(), 5);
        int lower = Character.toLowerCase(letter);
        int offset = switch (lower) {
            case 'a' -> 2; case 'e' -> 3; case 'i' -> 4; case 'o' -> 1; case 'u' -> 0;
            default -> Math.floorMod(lower * 7, 5) - 2;
        };
        var sounds = Minecraft.getInstance().getSoundManager();
        if (lastBlip != null) sounds.stop(lastBlip);
        lastBlip = SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_HARP.value(), note(6 + voice + offset), 0.1F);
        sounds.play(lastBlip);
    }

    /** Rewards claimed: a heavy thump, then the paper sliding out. */
    public static void stamp() {
        play(SoundEvents.BOOK_PUT, 0.6F, 0.9F);
        later(2, SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, 1.15F, 0.55F);
        later(4, SoundEvents.EXPERIENCE_ORB_PICKUP, 1.0F, 0.25F);
    }

    /** Quest accepted: a quick pen scratch. */
    public static void sign() {
        play(SoundEvents.VILLAGER_WORK_CARTOGRAPHER, 1.25F, 0.5F);
    }

    public static void tick(Minecraft minecraft) {
        if (QUEUE.isEmpty()) return;
        long now = System.nanoTime();
        QUEUE.removeIf(n -> { if (n.at > now) return false; play(n.sound, n.pitch, n.volume); return true; });
    }
}
