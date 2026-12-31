package net.vg.codex.client.advancements;

import net.minecraft.locale.Language;
import net.vg.codex.advancement.Tr;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Client-side lookup of Codex UI text in the current language (see {@link Tr#key}). */
public final class T {
    private static final Map<String, String> CACHE = new ConcurrentHashMap<>();
    private static Language cachedFor;

    private T() { }

    /** The English text, translated. */
    public static String s(String english) {
        if (english == null || english.isEmpty()) return english;
        Language language = Language.getInstance();
        if (language != cachedFor) { CACHE.clear(); cachedFor = language; }
        return CACHE.computeIfAbsent(english, e -> language.getOrDefault(Tr.key(e), e));
    }

    /** Translated, with %s / %1$s filled in. */
    public static String f(String english, Object... args) {
        String pattern = s(english);
        try { return String.format(pattern, args); }
        catch (java.util.IllegalFormatException bad) {
            try { return String.format(english, args); } catch (java.util.IllegalFormatException alsoBad) { return english; }
        }
    }

    /** Server text from {@code Tr.put}: the English pattern and arguments if present, else the plain English field. */
    public static String json(com.google.gson.JsonObject o, String field) {
        if (o.has(field + "_tr") && o.get(field + "_tr").isJsonObject()) {
            com.google.gson.JsonObject tr = o.getAsJsonObject(field + "_tr");
            com.google.gson.JsonArray a = tr.has("a") ? tr.getAsJsonArray("a") : new com.google.gson.JsonArray();
            Object[] args = new Object[a.size()];
            for (int i = 0; i < args.length; i++) args[i] = a.get(i).getAsString();
            return f(tr.get("t").getAsString(), args);
        }
        return o.has(field) ? server(o.get(field).getAsString()) : "";
    }

    /** A plain English message from the server. */
    public static String server(String text) {
        if (text != null && text.startsWith("Rejected: ")) return T.f("Rejected: %s", text.substring("Rejected: ".length()));
        return s(text);
    }

    /**
     * Pack-written quest text (dialogue, speaker, choice labels, celebration headings): a value that is a
     * translation key present in the loaded language (e.g. "mypack.quest.iron.intro") is shown translated,
     * anything else is shown as written.
     */
    public static String quest(String text) {
        if (text == null || text.isEmpty() || text.length() > 200 || text.indexOf(' ') >= 0 || text.indexOf('.') < 0) return text;
        Language language = Language.getInstance();
        return language.has(text) ? language.getOrDefault(text, text) : text;
    }

    /** Count text: {@code one} for 1, {@code many} otherwise; both contain %s for the number. */
    public static String n(int count, String one, String many) { return f(count == 1 ? one : many, count); }
}
