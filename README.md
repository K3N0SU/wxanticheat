# WXAnticheat

A server-side anticheat plugin for Paper that looks at combat, movement and input-timing patterns. It reads
client packets through PacketEvents, runs 26 deterministic checks plus three statistical analyzers off the
main thread, and turns their output into a per-player confidence score that decays over time.

By default it only alerts staff and records evidence. Automatic punishment exists but is off, and when it is
on it still requires several independent checks across at least two categories to agree over a sustained
period.

It does not try to catch plain autoclickers or high CPS.

![Check pipeline](docs/check-pipeline.png)

## Features

- Combat checks: Reach, KillAura, AimAssist, SilentAim, TriggerBot, RotationSpoof, Criticals,
  ShieldMacro, WTapMacro, SprintReset, plus AntiKnockback and Velocity (both off by default).
- Movement checks: Speed, Fly, AirWalk, Glide, Strafe, Spider, Jesus, NoFall, NoSlow, Step, Timer, Blink,
  TeleportExploit, Elytra. Movement is compared against a simple vanilla physics model with an
  uncertainty margin for latency and knockback.
- Behavioral analyzers for aim, macro timing and reaction time. They compute features such as entropy,
  autocorrelation, GCD of rotation steps and sequence self-similarity, and score them with a logistic
  model. Their severity is capped so they can only support other evidence.
- Per-category confidence (combat, movement, behavioral) with configurable decay, mapped to five tiers.
- Grace windows after join, teleport, velocity and world change; movement tolerances widen with the
  player's ping. Creative, spectator, flying and op players are exempt by default.
- Fly and AirWalk set the player back to their last grounded position (`prevention.cancel-fly`).
- Evidence bundles (a short timeline of position, rotation, speed, ping and flags) saved as JSON and
  viewable in game with `/wx replay`.
- Optional feature logging and a training script to fit your own model weights.
- Config is checked on load and reload; problems are logged as warnings.
- `FlagEvent` and `ViolationEvent` Bukkit events, and a `WXApi` service for other plugins.

## Requirements

- Paper 1.21.x (compiled against the 1.21.4 API; `api-version: 1.21`). Folia is not supported.
- Java 21
- PacketEvents is shaded and relocated into the jar; nothing else needs to be installed.

## Install

1. Put `WXAnticheat-<version>.jar` in `plugins/` and start the server.
2. Edit the files in `plugins/WXAnticheat/` and run `/wx reload`.
3. Staff with `wxac.alerts` run `/wx alerts` to start receiving alerts. The toggle resets when they log out.

## Commands

`/wx`, aliases `/wxac` and `/anticheat`.

| Command | Permission | Description |
|---|---|---|
| `/wx alerts` | `wxac.alerts` | Toggle alerts for yourself (from console: toggle console alerts) |
| `/wx verbose <player\|off>` | `wxac.admin` | Show every flag for one player (players only) |
| `/wx profile <player>` | `wxac.admin` | Confidence per category, tier, ping and the last 8 violations |
| `/wx replay list` | `wxac.admin` | The 15 most recent evidence files |
| `/wx replay view <id>` | `wxac.admin` | Print an evidence timeline |
| `/wx check list` | `wxac.admin` | All checks and whether they are enabled |
| `/wx check enable\|disable <name>` | `wxac.admin` | Toggle a check until the next reload or restart |
| `/wx reload` | `wxac.admin` | Reload all config files |
| `/wx debug` | `wxac.admin` | Worker queue stats, tracked players, model in use |

## Permissions

| Node | Default | Description |
|---|---|---|
| `wxac.admin` | op | All `/wx` subcommands. Includes `wxac.alerts` |
| `wxac.alerts` | op | Receive alerts |
| `wxac.bypass` | false | Exempt from all checks |

## Configuration

Four files are created in `plugins/WXAnticheat/`.

### config.yml

| Key | Default | Description |
|---|---|---|
| `debug` | `false` | Extra console logging |
| `prevention.cancel-fly` | `true` | Set back players flagged by Fly or AirWalk, even with enforcement off |
| `enforcement.enabled` | `false` | Run punishment commands automatically |
| `enforcement.punish-at-confidence` | `99.0` | Minimum overall confidence (0-100) for punishment |
| `enforcement.require-correlation` | `true` | Also require the correlation gate below |
| `enforcement.commands` | a kick command | Console commands to run. Placeholders: `%player%`, `%uuid%`, `%confidence%` |
| `enforcement.punish-once` | `true` | Punish a player at most once per session |
| `enforcement.broadcast` / `broadcast-message` | `true` / ... | Tell staff with `wxac.alerts` when a player is punished |
| `performance.worker-threads` | `0` | Analysis threads; `0` means CPU cores minus 2 (at least 1) |
| `confidence.decay.combat` / `movement` / `behavioral` | `1.5` / `1.5` / `0.75` | Points removed per second |
| `confidence.correlation.min-distinct-systems` | `3` | Different checks that must have flagged |
| `confidence.correlation.min-distinct-categories` | `2` | Categories those checks must span |
| `confidence.correlation.min-sustain-millis` | `120000` | Time between the first and last contributing flag |
| `confidence.tiers.alert` / `strong` / `high` / `extreme` | `50` / `75` / `90` / `99` | Tier thresholds, must increase |
| `confidence.alert-tier` | `ALERT` | Tier at which staff alerts start |
| `confidence.evidence-tier` | `STRONG` | Tier at which an evidence file is written |
| `alerts.throttle-millis` | `1500` | Minimum gap between alerts for the same player and check |
| `exemptions.join-grace-millis` | `5000` | No analysis after joining |
| `exemptions.teleport-grace-millis` | `2000` | No analysis after a teleport |
| `exemptions.velocity-grace-millis` | `1500` | No analysis after server-applied velocity |
| `exemptions.world-change-grace-millis` | `4000` | No analysis after changing world |
| `exemptions.exempt-creative` / `exempt-spectator` / `exempt-op` / `exempt-flying` | `true` | Players skipped entirely |

`performance.worker-threads` takes effect on restart. Changes to decay apply to players who join after the
reload.

### checks.yml

One entry per check: `enabled` and `weight`. The weight is how many confidence points a flag of severity
1.0 adds. Unknown check names and negative weights are reported on load.

```yaml
checks:
  reach: { enabled: true, weight: 6.0 }
  antiknockback: { enabled: false, weight: 6.0 }
```

### behavioral.yml

| Key | Default | Description |
|---|---|---|
| `behavioral.min-samples` | `64` | Samples needed before a player is analysed |
| `behavioral.analysis-cooldown-millis` | `3000` | Minimum time between analyses per player |
| `behavioral.sensitivity` | `1.0` | Multiplier on model output |
| `behavioral.max-severity-per-analysis` | `0.6` | Cap on behavioral severity (0-1) |
| `model.log-features` | `false` | Append feature vectors to `training/features.csv` |
| `model.bias` | `-3.5` | Logistic model intercept |
| `model.weights` | `{}` | Per-feature weight overrides |

### messages.yml

`prefix`, `messages.no-permission` and `messages.reloaded`, using `&` colour codes.

## Training your own model

1. Set `model.log-features: true` and reload.
2. Play normally with trusted players and record known cheating sessions on a test server.
3. Fill in the `label` column of `plugins/WXAnticheat/training/features.csv` with `legit` or `cheat`.
4. Train:

   ```
   pip install -r ml/requirements.txt
   python ml/train_model.py features.csv
   ```

5. Copy the generated `model.json` into `plugins/WXAnticheat/` and restart the server. When the file is
   present it replaces the weights in `behavioral.yml`.

## Using it from another plugin

```java
WXApi api = Bukkit.getServicesManager().load(WXApi.class);
double confidence = api.confidence(player.getUniqueId());
```

`FlagEvent` is fired on every flag and `ViolationEvent` when a player's tier goes up. Both are called on the
main thread.

## Data files

- `evidence/*.json` - evidence bundles
- `training/features.csv` - feature log, only when enabled
- `model.json` - optional trained model

## Building from source

```
./gradlew build
```

The shaded jar is `build/libs/WXAnticheat-<version>.jar`. `./gradlew runServer` starts a Paper test server with
the plugin.

## Tests

```
./gradlew test
```

29 JUnit 5 tests cover the statistics helpers, ring buffers and math utilities, confidence decay and the
correlation gate, the logistic model and `model.json` loading, the physics helpers, and validation of the
shipped config files. The checks themselves are not unit tested; they need a live server and real clients.

## Limitations

- Detection thresholds have not been tuned against a large player base. Keep enforcement off until you have
  watched alerts on your own server for a while.
- AntiKnockback and Velocity are disabled by default because they do not yet compare against the exact
  velocity the server sent.
- The physics model is a simplified version of vanilla movement, not a full collision simulation.

## License

MIT, see [LICENSE](LICENSE).
