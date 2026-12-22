package com.nytrix.tab.board;

import com.nytrix.tab.text.Text;
import io.papermc.paper.scoreboard.numbers.NumberFormat;
import net.kyori.adventure.text.Component;
import org.bukkit.scoreboard.Criteria;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * One private scoreboard per player. It carries the sidebar (one team per line, so a line
 * can hold any MiniMessage text) and the sorting teams that order the TAB list.
 * Only changed lines are written to the scoreboard.
 */
public final class PlayerBoard {

    public static final int MAX_LINES = 15;
    public static final String SORT_PREFIX = "ntx";
    private static final String LINE_PREFIX = "nsb";
    private static final String OBJECTIVE = "nytrix";

    private final Scoreboard scoreboard;
    private Objective sidebar;
    private String lastTitle;
    private final String[] lastLines = new String[MAX_LINES];
    private int lineCount;

    public PlayerBoard(Scoreboard scoreboard) {
        this.scoreboard = scoreboard;
    }

    public Scoreboard scoreboard() {
        return scoreboard;
    }

    public boolean hasSidebar() {
        return sidebar != null;
    }

    // ------------------------------------------------------------------ sidebar

    public void updateSidebar(String title, List<String> lines, boolean hideNumbers) {
        if (sidebar == null) {
            createSidebar(hideNumbers);
        }
        if (!title.equals(lastTitle)) {
            sidebar.displayName(Text.parse(title));
            lastTitle = title;
        }
        int count = Math.min(lines.size(), MAX_LINES);
        boolean recount = count != lineCount;
        for (int i = count; i < lineCount; i++) {
            removeLine(i);
        }
        for (int i = 0; i < count; i++) {
            String text = lines.get(i);
            boolean changed = !text.equals(lastLines[i]);
            if (changed) {
                lineTeam(i).prefix(Text.parse(text));
                lastLines[i] = text;
            }
            if (changed || recount) {
                sidebar.getScore(entry(i)).setScore(count - i);
            }
        }
        lineCount = count;
    }

    private void createSidebar(boolean hideNumbers) {
        Objective old = scoreboard.getObjective(OBJECTIVE);
        if (old != null) {
            old.unregister();
        }
        sidebar = scoreboard.registerNewObjective(OBJECTIVE, Criteria.DUMMY, Component.empty());
        sidebar.setDisplaySlot(DisplaySlot.SIDEBAR);
        if (hideNumbers) {
            sidebar.numberFormat(NumberFormat.blank());
        }
        lastTitle = null;
        lineCount = 0;
        Arrays.fill(lastLines, null);
    }

    private Team lineTeam(int index) {
        String name = LINE_PREFIX + index;
        Team team = scoreboard.getTeam(name);
        if (team == null) {
            team = scoreboard.registerNewTeam(name);
        }
        String entry = entry(index);
        if (!team.hasEntry(entry)) {
            team.addEntry(entry);
        }
        return team;
    }

    private void removeLine(int index) {
        scoreboard.resetScores(entry(index));
        Team team = scoreboard.getTeam(LINE_PREFIX + index);
        if (team != null) {
            team.unregister();
        }
        lastLines[index] = null;
    }

    private static String entry(int index) {
        return "\u00a7" + Character.forDigit(index, 16) + "\u00a7r";
    }

    public void clearSidebar() {
        if (sidebar == null) {
            return;
        }
        try {
            sidebar.unregister();
        } catch (IllegalStateException ignored) {
            // already unregistered by someone else
        }
        for (int i = 0; i < MAX_LINES; i++) {
            Team team = scoreboard.getTeam(LINE_PREFIX + i);
            if (team != null) {
                team.unregister();
            }
        }
        sidebar = null;
        lastTitle = null;
        lineCount = 0;
        Arrays.fill(lastLines, null);
    }

    // ------------------------------------------------------------------ TAB sorting

    /** Puts a player into the sorting team that decides the position in the TAB list. */
    public void assignSort(String entry, String teamName, String prefix, String suffix) {
        Team current = scoreboard.getEntryTeam(entry);
        if (current != null && current.getName().equals(teamName)) {
            return;
        }
        if (current != null && current.getName().startsWith(SORT_PREFIX)) {
            current.removeEntry(entry);
            if (current.getSize() == 0) {
                current.unregister();
            }
        }
        Team team = scoreboard.getTeam(teamName);
        if (team == null) {
            team = scoreboard.registerNewTeam(teamName);
            team.prefix(Text.parse(prefix));
            team.suffix(Text.parse(suffix));
        }
        team.addEntry(entry);
    }

    public void removeSortEntry(String entry) {
        Team team = scoreboard.getEntryTeam(entry);
        if (team != null && team.getName().startsWith(SORT_PREFIX)) {
            team.removeEntry(entry);
            if (team.getSize() == 0) {
                team.unregister();
            }
        }
    }

    public void clearSortTeams() {
        List<Team> teams = new ArrayList<>(scoreboard.getTeams());
        for (Team team : teams) {
            if (team.getName().startsWith(SORT_PREFIX)) {
                team.unregister();
            }
        }
    }
}
