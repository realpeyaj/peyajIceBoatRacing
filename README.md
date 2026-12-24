<div align="center">
  <img src="https://raw.githubusercontent.com/realpeyaj/peyajIceBoatRacing/main/assets/logo.png" alt="IceBoatRacing" width="72" />
  <br /><br />
  <a href="https://github.com/realpeyaj/peyajIceBoatRacing"><img src="https://tr7zw.github.io/uikit/social_buttons_icon/Github-Button-64.png" alt="GitHub" width="44" /></a>
  &nbsp;
  <a href="https://discord.gg/hZAaKgrHAW"><img src="https://tr7zw.github.io/uikit/social_buttons_icon/Discord-Button-64.png" alt="Discord" width="44" /></a>
  &nbsp;
  <a href="https://modrinth.com/plugin/iceboatracing"><img src="https://tr7zw.github.io/uikit/social_buttons_icon/Modrinth-Button-64.png" alt="Modrinth" width="44" /></a>
  <br /><br />
  <p><strong>IceBoatRacing</strong> is a standalone, competitive multi-arena ice boat racing plugin for Paper and Purpur servers.</p>
</div>

<table>
  <tr>
    <td width="50%" valign="top">
      <strong>High-Speed Physics</strong><br />
      Ray-traced checkpoints at <code>100+ km/h</code> and velocity-based 1-block ice staircase gliding strictly inside active races.
    </td>
    <td width="50%" valign="top">
      <strong>Zero-Collision Assist</strong><br />
      Built-in PacketEvents anti-rubberband passing for vanilla clients plus automatic OpenBoatUtils sync across <code>1.21–26.4</code>.
    </td>
  </tr>
  <tr>
    <td width="50%" valign="top">
      <strong>Multi-Arena &amp; Modes</strong><br />
      Run Sprint, multi-lap Looping, Elimination, and solo Time Trials simultaneously with traffic-light starts and <code>/checkpoint</code>.
    </td>
    <td width="50%" valign="top">
      <strong>In-Game Visual Setup</strong><br />
      Build arenas with <code>/iceboat</code>, a live particle setup wand, and native TextDisplay leaderboard holograms with zero extra plugins.
    </td>
  </tr>
  <tr>
    <td width="50%" valign="top">
      <strong>Ghosts &amp; Replays</strong><br />
      Race against packet-based server record ghost boats and watch replays of finished matches with multiple spectator cameras.
    </td>
    <td width="50%" valign="top">
      <strong>Social, Cosmetics &amp; Hooks</strong><br />
      Parties, GUI map voting, 17 particle trails, win titles, top-3 rewards, Discord webhooks, and PlaceholderAPI support.
    </td>
  </tr>
</table>

<details>
<summary><strong>Quick Setup (Paper / Purpur)</strong></summary>

<br />

**Installation**
1. Place `IceBoatRacing.jar` in your `plugins/` folder (Paper or Purpur `1.21.x–26.4`; Java 21+, Java 25 for `26.4`).
2. Restart the server (do not use `/reload`).
3. No dependencies required — PacketEvents and TextDisplay holograms are built in. *(Optional: PlaceholderAPI, OpenBoatUtils)*

**Creating Your First Arena**
1. Run `/iceboat` to open the Admin Panel (or `/race admin wand`) and create an arena.
2. Use the setup wand with live particle previews to set the **Lobby**, **Spawns**, **Checkpoints**, **Finish Box**, and **Leaderboard Hologram**.
3. Pick Sprint, Lap, or Elimination mode inside the editor menu and adjust cages, trails, rewards, or Discord webhooks in `config.yml`.

*Custom boat physics only apply during active race matches — boats outside races stay 100% vanilla.*

</details>

<details>
<summary><strong>Commands</strong></summary>

<br />

| Command | Description | Access |
| :--- | :--- | :--- |
| `/iceboat` | Open main racing and admin GUI menu | Player |
| `/race join <arena>` | Join an arena | Player |
| `/race leave` | Leave current race (`/racequit`) | Player |
| `/checkpoint` | Respawn at your last checkpoint (`/cp`, `/stuck`) | Player |
| `/race vote` | Open the map voting GUI | Player |
| `/race party <create\|invite\|accept\|leave>` | Create and manage a race party | Player |
| `/race replay <list\|watch\|stop>` | Browse and watch completed race replays | Player |
| `/race admin wand` | Get the visual particle arena setup wand | Admin |
| `/race admin startvote` | Start a server-wide map voting round | Admin |
| `/race admin reload` | Reload `config.yml`, messages, and arenas | Admin |
| `/race <start\|stop> <arena>` | Force start or stop a race | Admin |

</details>

<details>
<summary><strong>PlaceholderAPI &amp; Trails</strong></summary>

<br />

| Placeholder | Output |
| :--- | :--- |
| `%iceboat_wins%` / `%iceboat_races%` / `%iceboat_winrate%` | Wins, races played, win percentage |
| `%iceboat_title%` / `%iceboat_current_arena%` / `%iceboat_in_race%` | Rank title, active arena, `Yes`/`No` |
| `%iceboat_total_arenas%` | Total configured arenas |
| `%iceboat_best_time_<arena>%` | Personal best (`M:SS.ms`) |
| `%iceboat_best_time_clock_<arena>%` | Fixed-width personal best (`MM:SS.ms`) for holograms |
| `%iceboat_best_time_raw_<arena>%` | Raw milliseconds for ajLeaderboards (`reverse-sort: true`) |
| `%iceboat_best_time_seconds_<arena>%` | Personal best in decimal seconds |
| `%iceboat_arena_record_<arena>%` | Track record (`_clock_`, `_raw_`, `_seconds_`, `_holder_`) |

**Trail Permissions** (`race.trail.*` grants all): `flame`, `hearts`, `notes`, `sparks`, `magic`, `ender`, `rainbow`, `soulfire`, `water`, `snow`, `cherry`, `electric`, `sculk`, `honey`, `lava` (prefix with `race.trail.`).

</details>

<br />

<p align="center">
  <a href="https://modrinth.com/plugin/iceboatracing"><img src="https://img.shields.io/modrinth/dt/iceboatracing?style=for-the-badge&label=Downloads&color=35e8d9&labelColor=111818" alt="Modrinth Downloads" /></a>
  &nbsp;
  <a href="https://bstats.org/plugin/bukkit/IceBoatRacing/33031"><img src="https://img.shields.io/bstats/servers/33031?style=for-the-badge&label=Paper&color=35e8d9&labelColor=111818" alt="bStats Paper" /></a>
  &nbsp;
  <a href="https://github.com/realpeyaj/peyajIceBoatRacing/blob/main/LICENSE"><img src="https://img.shields.io/badge/License-GPLv3-35e8d9?style=for-the-badge&labelColor=111818" alt="License" /></a>
</p>
