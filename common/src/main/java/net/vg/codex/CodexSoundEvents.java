package net.vg.codex;

import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Codex sound events. Each one is defined in assets/codex/sounds.json from pitched vanilla sounds and has a
 * subtitle. Registered by each loader so servers can play them in the world and packs can pick them
 * (for example as a chapter celebration sound).
 */
public final class CodexSoundEvents {
    /** Registry path to event. */
    public static final Map<String, SoundEvent> ALL = new LinkedHashMap<>();
    public static final SoundEvent BOOK_OPEN = create("quest_book.open");
    public static final SoundEvent BOOK_PAGE = create("quest_book.page");
    public static final SoundEvent CHAPTER_COMPLETE = create("quest.chapter_complete");
    public static final SoundEvent DELIVER = create("quest.deliver");
    public static final SoundEvent BOARD_USE = create("quest_board.use");
    public static final SoundEvent BOARD_NOTICE = create("quest_board.notice");

    private CodexSoundEvents() { }

    /** Registry id to event, for the loaders. */
    public static Map<Identifier, SoundEvent> byId() {
        Map<Identifier, SoundEvent> out = new LinkedHashMap<>();
        ALL.forEach((path, event) -> out.put(Identifier.fromNamespaceAndPath(ModMain.MOD_ID, path), event));
        return out;
    }

    private static SoundEvent create(String path) {
        SoundEvent event = SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath(ModMain.MOD_ID, path));
        ALL.put(path, event);
        return event;
    }
}
