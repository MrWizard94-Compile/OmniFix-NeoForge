# Aeronautics Integration Record

## Purpose

This record captures the non-destructive instance work completed alongside
OmniFix NeoForge releases. It intentionally distinguishes a working
installation from a measured rendering-speed improvement. OmniFix 0.2.0
observes rendering and travel context; it does not replace Sodium, alter Sable,
request chunks, or claim a throughput gain.

## OmniFix installation

The verified artifact is `omnifix-neoforge-0.2.0.jar`, the sole OmniFix jar in
the instance `mods` directory. Its SHA-256 is:

```
6D1A6771B677AB4EDF84E253FC47FFBE07B6C9DBEDAB1B7D4B280F822A50E0F0
```

The same digest was produced by the final source build and found in the
running All of Create Aeronautics instance. Before replacement, the prior
0.1.0 jar was copied and hash-verified here for rollback:

```
backups/omnifix/20260822-1600/omnifix-neoforge-0.1.0.jar
SHA-256: 7EE5E5101B5D8F7309DEA5E540BE616DBBE936B56F7BBAC184900EDF7D0E5639
```

## Faithless compatibility repair

Faithless 1.21.8 contained malformed JSON and Minecraft 1.21.8 core shader
overrides. NeoForge 1.21.1 cannot load those shader overrides because their
GLSL ABI imports `dynamictransforms.glsl`, which does not exist in 1.21.1.

The original archive was preserved before modification:

```
Faithless 1.21.8.original-20260822-1351.zip
SHA-256: 527EB8A109A0955948CB01D57A05411329103A05C537119DC63DCFE153BD72E0
```

The active archive was repaired by closing the malformed JSON structures in
these assets:

- `assets/minecraft/blockstates/composter.json`
- `assets/minecraft/models/item/crying_obsidian.json`
- `assets/polytone/biome_modifiers/sunflower_plains.json`

The 30 1.21.8 core shader entries were retained byte-for-byte under
`compatibility-disabled/faithless-1.21.8-core-shaders/` within the archive.
They are no longer in an active `assets/minecraft/shaders/` path, allowing
NeoForge 1.21.1's native shaders to render the remaining Faithless content.
The resulting active archive digest is:

```
21773652873EEA2C1E30A6B3A08A1EDAB8B9D925B738F1E4DCBF2D08C6CFA336
```

Resource Pack Overrides is configured to apply
`file/Faithless 1.21.8.zip` as a required default pack. Its configuration was
backed up before this edit. This makes Faithless survive the normal reset path
after a resource reload.

## Runtime acceptance evidence

On 2026-08-22, Minecraft 1.21.1 / NeoForge 21.1.248 launched the Aeronautics
instance with OmniFix 0.2.0. At `16:07:11.113`, it logged bounded render and
travel telemetry initialization. At `16:08:54.655`, the ResourceManager
reloaded `file/Faithless 1.21.8.zip`. Faithless was visibly selected before
and after the reload, and Minecraft reached a rendered title screen again.

The final log search found zero OmniFix WARN/ERROR/FATAL lines and none of the
prior Faithless failure signatures: malformed JSON, `dynamictransforms.glsl`
import failure, or `Failed to load resources`. The reload did retain the
non-fatal Continuity unknown-block warning for `minecraft:resin_brick_wall`
and Sodium's Faithless shader-ignore notice; both are documented as existing
compatibility warnings rather than treated as failed reloads.

The instance still emits unrelated third-party warnings from existing mods and
Connector compatibility. They are outside this source project's control and
are not represented as Faithless failures.
