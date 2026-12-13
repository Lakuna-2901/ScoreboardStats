# ScoreboardStats

ScoreboardStats is a [Bukkit](https://github.com/Bukkit/Bukkit) plugin
  that uses the sidebar from scoreboard feature which was introduced into
  [Minecraft](https://minecraft.net) since version
  [1.5](https://mcupdate.tumblr.com/post/45267771887/minecraft-1-5).
This plugin simplifies, adds many new features and possible ways to improve
  the use of it.

Project page:

  https://dev.bukkit.org/bukkit-mods/scoreboardstats/

  https://www.curse.com/bukkit-plugins/minecraft/scoreboardstats

### For Plugin Developers

https://github.com/games647/ScoreboardStats/wiki

Feel free to contribute there too.
  Just click the edit button after you login into your Github account

### Building

ScoreboardStats uses Maven 3 to manage building configurations,
  general project details and dependencies.
You can compile this project yourself by using Maven.


* Just import the project from [Github](https://github.com/).
  Your IDE would detect the Maven project.
* If not: Download it from [here](https://maven.apache.org/download.cgi)
  You will find executable in the bin folder.
* Run (using IDE, console or something else)


## Paper 1.21.1 port (1.0.0-lakuna.1)

This fork ports ScoreboardStats 1.0.0 (games647 / TuxCoding, MIT, see
LICENSE) to Paper 1.21.1 / Java 21.

* The ProtocolLib packet layer was replaced with the Bukkit scoreboard
  API (a per-player scoreboard). ProtocolLib is no longer required, but
  this plugin now owns the player's sidebar while it is shown, so it no
  longer coexists with other sidebar plugins the way the packet version
  intended to.
* Variable replacers whose upstream plugins/APIs no longer exist
  (ASkyBlock, BukkitGames, CraftConomy3, Factions, GriefPrevention,
  Heroes, McCombatLevel, McPrison, mcMMO, MyPet, PlayerPoints,
  SimpleClans, uSkyBlock) and the InSigns sign listener are excluded
  from compilation; their sources remain in the tree for reference.
  Bukkit, global, general, ping, BungeeCord, Vault and PlaceholderAPI
  variables are compiled in.
* Several bugs in the original HEAD that prevented the sidebar from
  ever appearing were fixed: the refresh queue never accepted players,
  the main sidebar used the temp-scoreboard title, `disabled-worlds`
  was read from a misspelled config path, the temp interval key case
  did not match the config, fixed-score config items were never
  displayed, and every PvP variable was registered under the name
  `kills`. The world-time variable that overwrote `chestplate` is now
  named `time`.
* Build with Maven on Java 21: `mvn clean package`. The plugin jar is
  `plugin/target/ScoreboardStats-1.0.0-lakuna.1.jar`.
