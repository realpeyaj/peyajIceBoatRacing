<div align="center">
  <img src="https://raw.githubusercontent.com/realpeyaj/peyajIceBoatRacing/main/assets/logo.png" alt="IceBoatRacing" width="88" />
  <h1>IceBoatRacing</h1>
  <p><strong>Competitive multi-arena ice boat racing for Paper 1.21.x - 26.4.</strong></p>
  <p>
    <a href="https://modrinth.com/plugin/iceboatracing"><img src="https://img.shields.io/modrinth/dt/iceboatracing?style=flat-square&label=downloads&color=35e8d9&labelColor=111113" alt="Downloads" /></a>
    <a href="https://modrinth.com/plugin/iceboatracing"><img src="https://img.shields.io/modrinth/v/iceboatracing?style=flat-square&label=version&color=35e8d9&labelColor=111113" alt="Version" /></a>
    <a href="https://papermc.io"><img src="https://img.shields.io/badge/paper-1.21.x--26.4-35e8d9?style=flat-square&labelColor=111113" alt="Paper" /></a>
    <a href="https://github.com/realpeyaj/peyajIceBoatRacing/blob/main/LICENSE"><img src="https://img.shields.io/badge/license-GPLv3-35e8d9?style=flat-square&labelColor=111113" alt="License" /></a>
    <a href="https://discord.gg/hZAaKgrHAW"><img src="https://img.shields.io/badge/discord-support-35e8d9?style=flat-square&labelColor=111113" alt="Discord" /></a>
  </p>
  <p>
    <a href="https://modrinth.com/plugin/iceboatracing">Modrinth</a> ·
    <a href="https://discord.gg/hZAaKgrHAW">Discord</a> ·
    <a href="https://github.com/realpeyaj/peyajIceBoatRacing/issues">Issues</a>
  </p>
</div>

---

![Preview](https://i.imgur.com/z8kkRxi.gif)

## Overview

A standalone racing plugin built for high-speed ice tracks. No ProtocolLib, no DecentHolograms, and no external packet plugins required. Custom boat physics only apply during active race matches so boats outside races stay completely vanilla.

| Area | Details |
|------|---------|
| **Modes** | Sprint (`DEFAULT`), multi-lap (`LAP`), `ELIMINATION`, and solo Time Trials |
| **Physics** | Ray-traced checkpoint detection at 100+ km/h and velocity-based 1-block ice staircase gliding |
| **Collisions** | Built-in PacketEvents zero-collision assist for vanilla clients + automatic OpenBoatUtils sync |
| **Ghosts & Replays** | Packet-based record ghosts and match replay playback |
| **Arena Setup** | In-game GUI (`/iceboat`), particle setup wand, and native TextDisplay leaderboard holograms |
| **Social & Cosmetics** | Parties, GUI map voting, spectator cameras, 17 particle trails, win titles, and Discord webhooks |

## Installation

**Requirements**
- Paper or Purpur `1.21.x - 26.4` (Java 21+, Java 25 on Paper 26.4)
- Optional: [PlaceholderAPI](https://modrinth.com/plugin/placeholderapi), [OpenBoatUtils](https://modrinth.com/mod/openboatutils)

**Steps**
1. Download the latest JAR from [Modrinth](https://modrinth.com/plugin/iceboatracing) and place it in `/plugins`.
2. Restart the server (do not use `/reload`).
3. Run `/iceboat` or `/race admin wand` to build your first arena, then tune settings in `config.yml`.

## Commands

| Command | Description | Permission |
|---------|-------------|------------|
| `/iceboat` | Open main racing menu | `race.use` |
| `/race join <arena>` | Join an arena | `race.use` |
| `/race leave` | Leave current race | `race.use` |
| `/racequit` | Quick alias for leaving | `race.use` |
| `/checkpoint` | Respawn at last checkpoint (`cp`, `stuck`) | `race.use` |
| `/race vote` | Open map voting menu | `race.use` |
| `/race party <create\|invite\|accept\|leave>` | Manage a race party | `race.party` |
| `/race replay <list\|watch\|stop>` | Browse and watch replays | `race.replay` |
| `/race admin wand` | Get visual setup wand | `race.admin` |
| `/race admin startvote` | Start map voting | `race.admin` |
| `/race admin reload` | Reload configuration | `race.admin` |
| `/race start <arena>` | Force start a race | `race.admin` |
| `/race stop <arena>` | Stop an active race | `race.admin` |

## PlaceholderAPI

| Placeholder | Output |
|-------------|--------|
| `%iceboat_wins%` | Total wins |
| `%iceboat_races%` | Races played |
| `%iceboat_winrate%` | Win percentage |
| `%iceboat_title%` | Current rank title |
| `%iceboat_current_arena%` | Active arena name |
| `%iceboat_in_race%` | `Yes` or `No` |
| `%iceboat_total_arenas%` | Total arena count |
| `%iceboat_best_time_<arena>%` | Personal best (`M:SS.ms`) |
| `%iceboat_best_time_clock_<arena>%` | Fixed-width personal best (`MM:SS.ms`) |
| `%iceboat_best_time_raw_<arena>%` | Personal best in raw milliseconds |
| `%iceboat_best_time_seconds_<arena>%` | Personal best in decimal seconds |
| `%iceboat_arena_record_<arena>%` | Track record (`M:SS.ms`) |
| `%iceboat_arena_record_clock_<arena>%` | Fixed-width track record (`MM:SS.ms`) |
| `%iceboat_arena_record_raw_<arena>%` | Track record in raw milliseconds |
| `%iceboat_arena_record_seconds_<arena>%` | Track record in decimal seconds |
| `%iceboat_arena_record_holder_<arena>%` | Player holding the track record |

> For ajLeaderboards, track `%iceboat_best_time_raw_<arena>%` with `reverse-sort: true`. For fixed-width hologram displays, use `_clock_`.

<details>
<summary><b>Permissions & Particle Trails</b></summary>

**Core Permissions**
- `race.use` - Join and play races (default: `true`)
- `race.party` - Create and join parties (default: `true`)
- `race.replay` - List and watch replays (default: `true`)
- `race.spectate` - Spectate active races (default: `true`)
- `race.cosmetics` - Customize boat trails (default: `true`)
- `race.admin` - Setup, edit, start, stop, and reload arenas (default: `op`)

**Trail Permissions** (`race.trail.*` grants all)
`flame`, `hearts`, `notes`, `sparks`, `magic`, `ender`, `rainbow`, `soulfire`, `water`, `snow`, `cherry`, `electric`, `sculk`, `honey`, `lava` (prefix each with `race.trail.`).

</details>

<details>
<summary><b>Configuration Overview</b></summary>

`config.yml` controls:
- Checkpoint radius, collision mode (`DEFAULT` or `GHOST`), and starting cage size (`2` or `3`)
- Starting countdown seconds and traffic-light particles
- Replay recording interval and max replays per arena
- Party size limits, invite cooldowns, and auto-join
- Elimination sounds and post-elimination spectating
- Victory fireworks and top-3 reward commands
- Trail defaults, particle rate, rank title thresholds, background music, and Discord webhooks

</details>

---

<div align="center">
  <sub>Built by <b>peyaj</b> · Licensed under <a href="https://github.com/realpeyaj/peyajIceBoatRacing/blob/main/LICENSE">GNU GPL v3</a></sub>
</div>
