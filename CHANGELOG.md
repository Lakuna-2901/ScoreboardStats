# Changelog

## 1.0.0-lakuna.1 (Paper 1.21.1 port)

- Paper 1.21.1 / Java 21: paper-api, `api-version: '1.21'`,
  maven-compiler-plugin 3.13.0, shade 3.5.3, HikariCP 5.1.0,
  commons-lang -> commons-lang3, slf4j provided by the server.
- Replaced the ProtocolLib packet scoreboard layer with the Bukkit
  scoreboard API (per-player scoreboard); ProtocolLib dependency and
  the packet classes were removed. Trade-off: the plugin owns the
  player's sidebar while shown.
- Pruned dead integrations from compilation (sources kept): ASkyBlock,
  BukkitGames, CraftConomy3, Factions, GriefPrevention, Heroes,
  McCombatLevel, McPrison, mcMMO, MyPet, PlayerPoints, SimpleClans,
  uSkyBlock replacers and the InSigns sign listener. Vault (VaultAPI
  1.7) and PlaceholderAPI (2.11.6, `getRegisteredIdentifiers`) updated;
  ping now uses `Player#getPing`; BungeeCord channel renamed to
  `bungeecord:main`; armor durability uses `Damageable` item meta.
- Fixed original HEAD bugs: refresh queue `addToQueue` condition was
  inverted so no player was ever queued; main sidebar showed the temp
  title; `disabled-worlds` read from `disabled-disabledWorlds`;
  `Interval-disappear` key case mismatch; fixed-score config items
  never displayed; `SidebarConfig.clear()` left stale items; PvP
  variables all registered as `kills`; top-list task period was 0;
  duplicate `chestplate` variable (world time) renamed to `time`;
  `plugin.yml` main class / command / permission names were generated
  from Maven placeholders that produced invalid values; toggle
  permission is now declared with default true; reload no longer
  creates the PvP database when PvP stats are disabled.
- Tests migrated from PowerMock/JUnit 4 to JUnit 5 + Mockito 5.
- LICENSE (MIT, games647 and contributors) is kept and bundled in the
  jar.
