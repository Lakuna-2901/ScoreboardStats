package com.github.games647.scoreboardstats.defaults;

import com.github.games647.scoreboardstats.variables.DefaultReplacer;
import com.github.games647.scoreboardstats.variables.DefaultReplacers;
import com.github.games647.scoreboardstats.variables.ReplacerAPI;

import me.clip.placeholderapi.PlaceholderAPI;

import org.bukkit.plugin.Plugin;

@DefaultReplacer(plugin = "PlaceholderAPI")
public class PlaceHolderVariables extends DefaultReplacers<Plugin> {

    public PlaceHolderVariables(ReplacerAPI replaceManager, Plugin plugin) {
        super(replaceManager, plugin);
    }

    @Override
    public void register() {
        for (String identifier : PlaceholderAPI.getRegisteredIdentifiers()) {
            String variable = identifier + "_*";
            register(variable).supply(player -> PlaceholderAPI.setPlaceholders(player, '%' + variable + '%'));
        }
    }
}
