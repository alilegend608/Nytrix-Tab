package com.nytrix.tab.rank;

import com.nytrix.tab.config.TabConfig;

/** Resolved rank of a player: the matching group plus the final prefix and suffix. */
public record RankInfo(TabConfig.Group group, String prefix, String suffix) {

    public String display() {
        return group.display();
    }

    public String groupKey() {
        return group.key();
    }

    public String nameColor() {
        return group.nameColor();
    }
}
