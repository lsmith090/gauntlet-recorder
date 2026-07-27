# Gauntlet Recorder

A flight recorder for Gauntlet runs. Records each run (regular and Corrupted) to a plain-text log
for after-the-fact analysis - no overlay, nothing to configure: install, enter the Gauntlet, and it
starts recording.

What it records:

- **Positions, every tick** - you, the Hunllef, every tornado, and every lit floor tile
  (crimson telegraph and damaging orange), so a fight can be reconstructed in space:
  where the hazards were, and where you stood.
- **Resource nodes** - every ore, phren, fish, grym, and linum node as its room loads,
  for studying prep routes against what was actually available.
- **Inventory and equipment changes** - the full prep loop (gathering, crafting, cooking,
  potion-making, gear upgrades) as item deltas.
- **Game-object clicks and system messages** - raw Gauntlet interactions and non-player action
  feedback, so room reveals and other signals can be matched after a run without recording chat.
- **NPC animations and projectiles** - every NPC animation change and each projectile once,
  with ids, so boss attack styles and special attacks can be read directly rather than inferred.
- **NPC scene entry/exit** - each NPC's spawn and despawn, plus a sweep of NPCs already present
  at Gauntlet entry. Purely a disk log for after-the-fact analysis (this plugin has no overlay);
  nothing is shown in-game.
- **Boss HP, every tick** - the raw HP-HUD data alongside the overhead health bar, so exact
  boss HP over the fight is recoverable, not modeled from damage.
- **Hitsplats, player animations, vitals and prayers** - every damage/heal splat on any actor,
  the player's own animation changes, HP/prayer levels on change (with an entry baseline), and
  prayer toggles as per-tick deltas - so damage dealt/taken, attack method and prayer usage are
  all recorded here too, with no companion combat-log plugin required.
- **Run boundaries and outcome** - Gauntlet enter/exit, boss-room entry, kill or death.

Logs are written to `.runelite/gauntlet-recorder/<player>/`, one file per session. Each line is
tab-delimited and starts with the game tick and a timestamp, so events line up with any other
tick-stamped log you keep.

## License

BSD 2-Clause - see [LICENSE](LICENSE).
