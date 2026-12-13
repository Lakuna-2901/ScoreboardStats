package com.github.games647.scoreboardstats.scoreboard;

import com.github.games647.scoreboardstats.SbManager;
import com.github.games647.scoreboardstats.ScoreboardStats;
import com.github.games647.scoreboardstats.config.Settings;
import com.github.games647.scoreboardstats.config.VariableItem;
import com.github.games647.scoreboardstats.variables.ReplaceManager;
import com.github.games647.scoreboardstats.variables.ReplacerException;
import com.github.games647.scoreboardstats.variables.UnknownVariableException;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.OptionalInt;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Criteria;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;

/**
 * Manage the sidebars with the Bukkit scoreboard API.
 *
 * <p>The original implementation sent raw scoreboard packets through
 * ProtocolLib so it could coexist with other scoreboard plugins. The
 * packet layouts it used no longer exist on modern Paper, so this port
 * uses a per-player Bukkit scoreboard instead and no longer needs
 * ProtocolLib. The trade-off is that this plugin now owns the player's
 * sidebar while it is shown.
 */
public class SidebarManager extends SbManager {

    private final Map<UUID, Scoreboard> boards = new HashMap<>();
    private final Map<UUID, String> showing = new HashMap<>();

    public SidebarManager(ScoreboardStats plugin) {
        super(plugin);
    }

    @Override
    public void onUpdate(Player player) {
        if (SB_NAME.equals(showing.get(player.getUniqueId()))) {
            sendUpdate(player);
        } else if (!TEMP_SB_NAME.equals(showing.get(player.getUniqueId()))) {
            createScoreboard(player);
        }
    }

    @Override
    public void unregisterAll() {
        super.unregisterAll();
        boards.clear();
        showing.clear();
    }

    @Override
    public void unregister(Player player) {
        boards.remove(player.getUniqueId());
        showing.remove(player.getUniqueId());
        if (player.isOnline()) {
            player.setScoreboard(Bukkit.getScoreboardManager().getMainScoreboard());
        }
    }

    @Override
    public void createScoreboard(Player player) {
        if (!isAllowed(player) || TEMP_SB_NAME.equals(showing.get(player.getUniqueId()))) {
            return;
        }

        Objective objective = freshObjective(player, SB_NAME,
                Settings.getMainScoreboard().getTitle());
        updateVariables(objective, player, true);
        showing.put(player.getUniqueId(), SB_NAME);

        scheduleShowTask(player, true);
    }

    @Override
    public void createTopListScoreboard(Player player) {
        if (!isAllowed(player) || plugin.getStatsDatabase() == null
                || SB_NAME.equals(showing.get(player.getUniqueId()))) {
            return;
        }

        String title = ChatColor.translateAlternateColorCodes('&', Settings.getTempTitle());
        Objective objective = freshObjective(player, TEMP_SB_NAME, title);
        String color = ChatColor.translateAlternateColorCodes('&', Settings.getTempColor());
        for (Map.Entry<String, Integer> entry : plugin.getStatsDatabase().getTop()) {
            objective.getScore(stripLength(color + entry.getKey())).setScore(entry.getValue());
        }
        showing.put(player.getUniqueId(), TEMP_SB_NAME);

        scheduleShowTask(player, false);
    }

    @Override
    public void update(Player player, String title, int newScore) {
        Scoreboard board = boards.get(player.getUniqueId());
        if (board == null) {
            return;
        }
        Objective objective = board.getObjective(SB_NAME);
        if (objective != null) {
            objective.getScore(title).setScore(newScore);
        }
    }

    @Override
    public void sendUpdate(Player player) {
        Scoreboard board = boards.get(player.getUniqueId());
        if (board == null || !SB_NAME.equals(showing.get(player.getUniqueId()))) {
            return;
        }
        Objective objective = board.getObjective(SB_NAME);
        if (objective != null) {
            String title = Settings.getMainScoreboard().getTitle();
            if (!title.equals(objective.getDisplayName())) {
                objective.setDisplayName(title);
            }
            updateVariables(objective, player, false);
        }
    }

    private Objective freshObjective(Player player, String name, String title) {
        Scoreboard board = boards.computeIfAbsent(player.getUniqueId(),
                key -> Bukkit.getScoreboardManager().getNewScoreboard());
        Objective old = board.getObjective(name);
        if (old != null) {
            old.unregister();
        }
        Objective objective = board.registerNewObjective(name, Criteria.DUMMY, title);
        objective.setDisplaySlot(DisplaySlot.SIDEBAR);
        player.setScoreboard(board);
        return objective;
    }

    private void updateVariables(Objective objective, Player player, boolean complete) {
        // Fixed-score items from the config (no variable attached)
        for (VariableItem item : Settings.getMainScoreboard().getItemsByName().values()) {
            if (item.getVariable() == null) {
                objective.getScore(item.getDisplayText()).setScore(item.getScore());
            }
        }

        Iterator<VariableItem> iter = Settings.getMainScoreboard().getItemsByVariable().values().iterator();
        while (iter.hasNext()) {
            VariableItem variableItem = iter.next();
            String variable = variableItem.getVariable();
            try {
                ReplaceManager replaceManager = plugin.getReplaceManager();
                OptionalInt newScore = replaceManager.scoreReplace(player, variable, complete);
                if (newScore.isPresent()) {
                    objective.getScore(variableItem.getDisplayText()).setScore(newScore.getAsInt());
                }
            } catch (UnknownVariableException ex) {
                iter.remove();
                Settings.getMainScoreboard().getItemsByName().remove(variableItem.getDisplayText());
                plugin.getLog().info(UNKNOWN_VARIABLE, variableItem);
            } catch (ReplacerException e) {
                iter.remove();
                plugin.getLog().error("Error on replace", e);
            }
        }
    }
}
