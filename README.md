# Randomized Zero Cycle

Practice zero cycles against any first node you like. This Fabric mod for Minecraft 1.16.1 changes the first node the Ender Dragon flies to after it spawns. After that first node, the fight is normal.

It needs Fabric Loader 0.14.22 or newer, and doesn't need Fabric API. It's meant for singleplayer practice, alongside tools like MiniPracticeKit and Mescht's Zero Practice Map.

## Commands

Type `/rzc` and a space, and tab completion lists every setting. Highlight one with the arrow keys, Tab or the mouse to see what it does and what it's set to. Any setting without a value, such as `/rzc yOffset`, explains itself in chat. `/rzc` alone shows everything at once, and you can click a setting to change it.

| Command | What it does |
| --- | --- |
| `/rzc` | Shows all settings |
| `/rzc mode <mode>` | Changes how the first node is picked |
| `/rzc spawnHeight <0 to 255>` | Height the dragon spawns at. Vanilla is 128. |
| `/rzc yOffset <-128 to 128>` | Raises or lowers the first node |
| `/rzc spawnMsg <on/off>` | Shows the first node in chat when the dragon spawns |
| `/rzc deathMsg <on/off>` | Shows the mode, first node and spawn height in chat when the dragon dies |
| `/rzc nodeMarker <on/off>` | Shows a column of particles at the first node until the dragon dies. It fades to 25% opacity as you get close. |
| `/rzc nodeMarker color <color>` | Takes a name (`red`), a hex code (`FF8000`) or three numbers (`255 128 0`) |
| `/rzc reload` | Reads the config file again |

## Modes

**Vanilla** leaves the choice to the game. The dragon starts from whichever is taller of the two towers straight east and west of the fountain, then rolls for a direction. An iron cage adds 4 blocks, so the caged 82 tower beats the 85. `spawnHeight` doesn't change which nodes are possible.

| Starting tower | 7/8 chance | 1/8 chance |
| --- | --- | --- |
| East (42, 0) | 28, -29 | 20, 0 |
| West (-42, -1) | -29, 28 | -20, 0 |

**ExpandedZeroCycle** gives all 10 towers a 7/8 node and a 1/8 node, and picks a tower at random. The nodes are placed so that a skilled player can reach y 91 at any of them in time, starting from the tower when it's the 85 high one. The 1/8 nodes are the harder ones.

**FullyRandom** picks a random spot in a ring around the fountain. Set the ring with `/rzc mode FullyRandom <min> <max>`, up to 150 blocks out.

**TwelveVanillaNodes** picks one of the 12 outer nodes the dragon circles through later in the fight.

**ChooseXZ** always uses the spot you set with `/rzc mode ChooseXZ <x> <z>`.

In every mode, the node's height is the one the game rolled, plus `yOffset`.

## Config file

Settings are saved in `config/randomized-zero-cycle.json`. The `towers` list holds the nodes for ExpandedZeroCycle, and can only be edited there. Run `/rzc reload` after editing it. If the file can't be read, your settings stay as they were and a copy is kept as `randomized-zero-cycle.json.invalid`.

## Building

```
git clone https://github.com/TheAntVenom/RandomizedZeroCycle.git
cd RandomizedZeroCycle
./gradlew build
```

The jar ends up in `build/libs`.
