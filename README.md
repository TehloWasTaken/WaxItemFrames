> **This is an unofficial fork.** It continues [Wax Item Frames](https://modrinth.com/mod/wax-item-frames) by [lamaprogramer](https://modrinth.com/user/lamaprogramer), which currently stops at Minecraft 1.21.6. The idea, the original code and the icon are all theirs. I only keep the mod working on newer versions. Please report problems with this fork [here](https://github.com/TehloWasTaken/WaxItemFrames/issues), not to the original author.

# Wax Item Frames Continued

Protect item frames by waxing them, just like signs. The item in a waxed frame can't be rotated or knocked out until you unwax it.

## Features

- **Wax a frame:** sneak + right-click it with honeycomb. This uses one honeycomb.
- **Unwax a frame:** sneak + right-click it with any axe. This costs one durability.

A waxed frame still drops when the block behind it is removed, unless you change the setting below.

## Requirements

- Minecraft Java Edition 26.1 to 26.4, one file for all of them
- Fabric Loader 0.19.0 or newer, and [Fabric API](https://modrinth.com/mod/fabric-api)
- Only the server needs the mod. It also works in singleplayer.

## Settings

Change this in `config/wax-item-frames.json`, then restart:

| Setting | Default | What it does |
|---|---|---|
| `fix_item_frame_when_waxed` | `false` | Keeps waxed frames in place when the block behind them is removed |

## Switching from the original

Remove the original jar and add this one. Don't install both: they use the same mod ID. Your settings and waxed frames are kept.

## Changes from the original

- Works on Minecraft 26.1 to 26.4
- Axes now break when they run out of durability from unwaxing
- A damaged or empty config file falls back to the defaults

## Credits

- **Original mod, code and icon:** lamaprogramer / Iamaprogrammer ([Modrinth](https://modrinth.com/mod/wax-item-frames), [GitHub](https://github.com/lamaprogramer/WaxItemFrames))
- **Fork maintainer:** TehloWasTaken ([GitHub](https://github.com/TehloWasTaken/WaxItemFrames))

Released under the MIT License, the same as the original.

## Building

Needs Java 25. The jar ends up in `build/libs`.

```
./gradlew build
```

The mod is compiled against the oldest supported version. To run the game tests on a newer one:

```
./gradlew runGameTest -Pminecraft_version=26.4 -Pfabric_version=0.169.4+26.4
```
