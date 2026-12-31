package net.vg.codex.advancement;

import net.minecraft.network.chat.Component;
import java.util.Locale;

/**
 * Translation keys for Codex text. A key is derived from the English text ("Claim All" -> codex.ui.claim_all),
 * so the English stays readable in code and is the fallback when a key is missing.
 * scripts/lang/build_lang.py extracts every T.s/T.f/T.n/Tr.m/Tr.c literal and must use the same rule.
 */
public final class Tr {
    private Tr() { }

    public static String key(String english) {
        String s = english.replaceAll("%(\\d+\\$)?[sd]", " x ").replace("+", " plus ").replace("<", " lt ").replace(">", " gt ").toLowerCase(Locale.ROOT);
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if ((c >= 'a' && c <= 'z') || (c >= '0' && c <= '9')) b.append(c);
            else if (b.length() > 0 && b.charAt(b.length() - 1) != '_') b.append('_');
        }
        if (b.length() > 48) b.setLength(48);
        while (b.length() > 0 && b.charAt(b.length() - 1) == '_') b.setLength(b.length() - 1);
        int letters = 0; boolean upper = true;
        for (int i = 0; i < english.length(); i++) { char c = english.charAt(i); if (Character.isLetter(c)) { letters++; upper &= Character.isUpperCase(c); } }
        if (letters > 1 && upper) b.append("_caps");
        return "codex.ui." + b;
    }

    /** Marks English text for extraction; translated where it is shown (T.s on the client). */
    public static String m(String english) { return english; }

    /**
     * Writes {@code field} as formatted English (old clients, logs) and {@code field_tr} with the English pattern
     * and arguments, so the client can show it in its own language.
     */
    public static void put(com.google.gson.JsonObject target, String field, String english, Object... args) {
        target.addProperty(field, args.length == 0 ? english : String.format(english, args));
        com.google.gson.JsonObject tr = new com.google.gson.JsonObject(); tr.addProperty("t", english);
        com.google.gson.JsonArray a = new com.google.gson.JsonArray(); for (Object arg : args) a.add(String.valueOf(arg)); tr.add("a", a);
        target.add(field + "_tr", tr);
    }

    /** Server-built text: the client shows it in its own language, English if the key is missing. */
    public static Component c(String english, Object... args) {
        return Component.translatableWithFallback(key(english), english, args);
    }
}
