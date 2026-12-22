package com.nytrix.tab.text;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.JoinConfiguration;
import net.kyori.adventure.text.minimessage.MiniMessage;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

/**
 * MiniMessage parser with optional legacy color support and a bounded cache.
 * The cache has a hard size limit so it can never leak memory.
 */
public final class Text {

    private static final MiniMessage MM = MiniMessage.miniMessage();
    private static final int MAX_CACHE = 2048;
    private static final Map<String, Component> CACHE = new ConcurrentHashMap<>();

    private static final Pattern HEX_X = Pattern.compile("&x(&[0-9a-fA-F]){6}");
    private static final Pattern HEX_AMP = Pattern.compile("&#([0-9a-fA-F]{6})");
    private static final Pattern CODE = Pattern.compile("&([0-9a-fk-orA-FK-OR])");

    private static volatile boolean legacy = true;

    private Text() {
    }

    public static void setLegacy(boolean enabled) {
        legacy = enabled;
        CACHE.clear();
    }

    public static void clearCache() {
        CACHE.clear();
    }

    public static String escape(String input) {
        return MM.escapeTags(input);
    }

    public static Component parse(String input) {
        if (input == null || input.isEmpty()) {
            return Component.empty();
        }
        Component cached = CACHE.get(input);
        if (cached != null) {
            return cached;
        }
        Component parsed = MM.deserialize(toMiniMessage(input));
        if (CACHE.size() >= MAX_CACHE) {
            CACHE.clear();
        }
        CACHE.put(input, parsed);
        return parsed;
    }

    /** Parses text where lines are separated by '\n' and joins them with line breaks. */
    public static Component parseLines(String input) {
        if (input == null || input.isEmpty()) {
            return Component.empty();
        }
        if (input.indexOf('\n') < 0) {
            return parse(input);
        }
        List<Component> parts = new ArrayList<>();
        for (String line : input.split("\n", -1)) {
            parts.add(parse(line));
        }
        return Component.join(JoinConfiguration.newlines(), parts);
    }

    static String toMiniMessage(String input) {
        boolean hadSection = input.indexOf('\u00a7') >= 0;
        String s = hadSection ? input.replace('\u00a7', '&') : input;
        if (!legacy && !hadSection) {
            return s;
        }
        if (s.indexOf('&') < 0) {
            return s;
        }
        s = HEX_X.matcher(s).replaceAll(r -> "<#" + r.group().replace("&", "").substring(1) + ">");
        s = HEX_AMP.matcher(s).replaceAll("<#$1>");
        s = CODE.matcher(s).replaceAll(r -> tagFor(r.group(1).charAt(0)));
        return s;
    }

    private static String tagFor(char code) {
        return switch (Character.toLowerCase(code)) {
            case '0' -> "<reset><black>";
            case '1' -> "<reset><dark_blue>";
            case '2' -> "<reset><dark_green>";
            case '3' -> "<reset><dark_aqua>";
            case '4' -> "<reset><dark_red>";
            case '5' -> "<reset><dark_purple>";
            case '6' -> "<reset><gold>";
            case '7' -> "<reset><gray>";
            case '8' -> "<reset><dark_gray>";
            case '9' -> "<reset><blue>";
            case 'a' -> "<reset><green>";
            case 'b' -> "<reset><aqua>";
            case 'c' -> "<reset><red>";
            case 'd' -> "<reset><light_purple>";
            case 'e' -> "<reset><yellow>";
            case 'f' -> "<reset><white>";
            case 'k' -> "<obfuscated>";
            case 'l' -> "<bold>";
            case 'm' -> "<strikethrough>";
            case 'n' -> "<underlined>";
            case 'o' -> "<italic>";
            default -> "<reset>";
        };
    }
}
