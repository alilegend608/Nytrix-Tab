package com.nytrix.tab;

import com.nytrix.tab.text.Text;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.YamlConfiguration;

import java.util.List;

/** Sends the texts of messages.yml. Nothing user-facing is hardcoded in Java. */
public final class Messages {

    private final NytrixTabPlugin plugin;
    private YamlConfiguration yaml = new YamlConfiguration();

    public Messages(NytrixTabPlugin plugin) {
        this.plugin = plugin;
    }

    public void reload() {
        yaml = plugin.configs().messages();
    }

    /** Raw string of a key, or a visible marker when the key is missing. */
    public String raw(String key) {
        String value = yaml.getString(key);
        return value != null ? value : "<red>Missing message: " + key;
    }

    /**
     * Sends a message. Extra arguments are token/value pairs: send(s, "key", "token", "value").
     * Values are inserted as-is, use {@link Text#escape(String)} for untrusted text.
     */
    public void send(CommandSender to, String key, String... pairs) {
        for (String line : lines(key)) {
            to.sendMessage(Text.parse(fill(line, pairs)));
        }
    }

    /** Message as a single string (lists are joined with line breaks), tokens already replaced. */
    public String text(String key, String... pairs) {
        return fill(String.join("\n", lines(key)), pairs);
    }

    private List<String> lines(String key) {
        if (yaml.isList(key)) {
            return yaml.getStringList(key);
        }
        return List.of(raw(key));
    }

    private String fill(String line, String... pairs) {
        String out = line.replace("{prefix}", yaml.getString("prefix", ""));
        for (int i = 0; i + 1 < pairs.length; i += 2) {
            out = out.replace("{" + pairs[i] + "}", pairs[i + 1]);
        }
        return out;
    }
}
