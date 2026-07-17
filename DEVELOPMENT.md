# Development

Build/modify notes for Gauntlet Recorder. Plugin Hub users don't need any of this.

## Build & run

Needs a JDK 11; the Gradle wrapper bootstraps Gradle itself.

```sh
brew install openjdk@11
export JAVA_HOME="$(brew --prefix openjdk@11)/libexec/openjdk.jdk/Contents/Home"
export PATH="$JAVA_HOME/bin:$PATH"

./gradlew run     # launches a developer-mode RuneLite client with the plugin loaded
```

First run downloads Gradle and the RuneLite client dependency (a few minutes); later runs are fast.

### Jagex account login in the dev client

The developer client can't take an email/password - it reads a credentials file the Jagex Launcher
writes (needs RuneLite launcher >= 2.6.3):

1. Configure the launcher: `/Applications/RuneLite.app/Contents/MacOS/RuneLite --configure`
2. Under **Client arguments** add `--insecure-write-credentials`, save.
3. Launch RuneLite once through the Jagex Launcher (normal login) -> writes `~/.runelite/credentials.properties`.
4. `./gradlew run` now reads that file and logs into the account.
5. When done, remove the argument and `rm ~/.runelite/credentials.properties`. **That file bypasses
   login - never commit or share it.**

You can't be logged into the same account from `./gradlew run` and the normal RuneLite client at once.

## Log format

A fresh file per login session at `~/.runelite/gauntlet-recorder/<player>/recorder-<millis>.txt`
(same pattern as the Combat Logger, so no single file grows unbounded). Append-only, tab-delimited.
Every line:

```
<gameTick>\t<wallClockISO>\t<TYPE>\t<fields...>
```

`gameTick` is `client.getTickCount()` - the same counter the
[Combat Logger](https://github.com/SuperNerdEric/combat-logger) uses, so the two logs join on tick.
Position lines carry five columns: `tplX  tplY  plane  rawX  rawY`.

| TYPE | fields | when |
|------|--------|------|
| `PLAYER` | coords | every tick inside the Gauntlet |
| `BOSS` | coords, npcId, hpInfo, ratio, scale | every tick (npcId 9035-9038 encodes attack style; hpInfo = raw HP-HUD varp 1682, packing decoded offline; ratio/scale = overhead health bar. All three absent in pre-0.2.0 logs; varbit 6099 was tried first and reads 0 in the Gauntlet) |
| `TORNADO` | coords, npcId | every tick, one line per live tornado |
| `RESOURCE` | coords, objId, type | once on spawn (ore / phren / fish / grym / linum) |
| `OBJECT_CLICK` | target coords, objId, menuAction, option, target | on any game-object interaction inside the Gauntlet; a click is an attempt, not proof the action succeeded |
| `GAME_MESSAGE` | chatType, message | on `GAMEMESSAGE` or `SPAM` inside the Gauntlet; player/public/private/friends/clan chat is excluded |
| `INV` | player coords, then `itemId:delta` per changed item | on every inventory change in the raid - the full gather/craft/cook/potion loop (+ gained, - spent), tagged with the player's tile |
| `WORN` | player coords, then `itemId:delta` per changed item | on every worn-equipment change - catches gear/weapon upgrades done while equipped (invisible to `INV`), so the actual worn tier is recoverable |
| `NPC_SPAWN` / `NPC_DESPAWN` | coords, npcId, npcIndex | on `NpcSpawned`/`NpcDespawned` inside the Gauntlet - when an NPC enters/leaves the client scene. Whether demi-bosses preload at raid entry or appear at door-open is decided offline from this stream joined to room reveals |
| `NPC_SEEN` | coords, npcId, npcIndex | once per NPC already in scene at `GAUNTLET_ENTER` - covers spawn events that fired before the raid varp flipped |
| `KILL` / `DEATH` | coords | on `ActorDeath` - the Hunllef dying (KILL) or the player dying (DEATH); self-marks the run outcome without the combat log |
| `FLOORTILE` | coords, id | every crimson (36047) or orange (36048) tile, each boss-room tick |
| `GROUND` | coords, objId | boss-room ground-object discovery dump - off by default |
| `GAUNTLET_ENTER` / `GAUNTLET_EXIT` / `BOSS_ROOM_ENTER` | - | on state transition |
| `STARTUP` / `LOGIN` / `SHUTDOWN` | note | lifecycle markers |

**Coordinate frames.** `tpl*` (template) is un-instanced via `WorldPoint.fromLocalInstance`, the same
transform the Combat Logger uses, so `(tplX>>4, tplY>>4)` names the same 7x7 arena cell in both logs -
but template space reuses one room stamp across many instanced prep rooms, so prep resources can
collapse onto shared tiles. `raw*` is the real position in the instanced region
(`WorldPoint.fromLocal`), unique per room. Use `tpl*` to align with the combat log; use `raw*` to tell
physically-distinct prep rooms apart.

**Floor tiles.** `36047` = crimson telegraph, `36048` = orange/damaging; crimson leads orange by ~5-8
ticks on the same tile. Both are logged each boss-room tick, so the file carries the full
warning/live grid state.

## Source layout

- `src/main/java/com/gauntletrecorder/GauntletRecorderPlugin.java` - the plugin
- `src/main/java/com/gauntletrecorder/GauntletRecorderConfig.java` - config toggles
- `src/main/java/com/gauntletrecorder/GauntletIds.java` - Gauntlet object / NPC / varp ids
- `src/test/java/com/gauntletrecorder/GauntletRecorderTest.java` - the `./gradlew run` launcher

## Publishing to the Plugin Hub

Push to a public GitHub repo, then fork [runelite/plugin-hub](https://github.com/runelite/plugin-hub),
run its `create_new_plugin.py` (writes `plugins/gauntlet-recorder` with `repository=` and the full
`commit=` hash), and open a PR. Their CI builds against the live client and runs checkstyle /
forbidden-apis.
