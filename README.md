# moon fragments

a quick mod built with claude for my daughter. it gives you botw/totk star fragments (called moon fragments) in minecraft.

neoforge 1.21.11.

## what happens

- at night, a moon fragment sometimes falls near you and is marked with a pillar of light.
- fragments burn up in the sun
- now and then you might see a moon fragment shower
- fragments are shared. anyone can grab them. be quick or be polite.

## what can you do with these... fragments?

- tools (sword, pickaxe, axe, shovel, hoe, spear) and armor (helmet, chestplate, leggings, boots). usual recipes, fragment instead of ingot.
- netherite durability, stats between diamond and netherite, gold-level enchantability. fireproof. glowing.
- a dress and a mini skirt.
- a block of moon fragment. 9 fragments, light level 15, works under a beacon.

## enchantments

- **shrinksh**: armor only, -10% size per piece.
- **growge**: armor only, +10% size per piece.
- four pieces is ±40%. mixing them cancels out. one per piece.

## faq

1. common commands?

```
/moonfragments summon                    # one falls near you
/moonfragments summon <x> <z>            # one falls exactly there
/moonfragments shower [count] [seconds]  # a shower, centred on you
/moonfragments config                    # list settings
/moonfragments config <setting> [value|default]
```

e.g. `/moonfragments config breakBlocks true`. craters, if `mobGriefing` allows.

2. do you play croquette?

```
no
```

## commands and settings

minecraft needs this mod's configuration to be in two files because some settings are needed at different moments while a world starts up. all of the settings in the files are also editable via commands. all commands need op. `config` commands need level 3.

### world: `serverconfig/moonfragments-server.toml`

per world, so it lives in the world's save folder (`saves/<world>/serverconfig/` in singleplayer). changes apply at once so the next fragment or shower uses them. fragments already falling or lying around stay as they are.

| setting                | default | range      | what it does                                                                                                                                                                                                          |
| ---------------------- | ------- | ---------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `explosionPower`       | 4.0     | 0.0–10.0   | size of impact when a fragment hits the ground. tnt is 4.0. 0 turns the explosion off but leaves visuals and sound.                                                                                                   |
| `breakBlocks`          | false   | true/false | whether the impact digs a crater. even when true, blocks only break if the `mobGriefing` gamerule is on.                                                                                                              |
| `damageEntities`       | false   | true/false | whether the impact hurts and knocks back players, mobs and anything else nearby.                                                                                                                                      |
| `chancePerNight`       | 0.5     | 0.0–100.0  | average fragments per player per night. 0.5 is about every other night. it's a dice roll spread over the whole night, so some nights get two and some get none. 0 turns nightly fragments off (showers still happen). |
| `minDistance`          | 24      | 0–256      | closest a fragment lands to the player, in blocks.                                                                                                                                                                    |
| `maxDistance`          | 64      | 1–256      | farthest a fragment lands from the player, in blocks. the spot also has to be in a loaded chunk, so very large values mostly mean more misses. if it's below `minDistance`, `minDistance` is used for both.           |
| `showerChancePerNight` | 0.05    | 0.0–1.0    | chance of a shower each night. 0.05 is about 1 night in 20. 1.0 is every night. 0 turns natural showers off (`/moonfragments shower` still works).                                                                    |
| `showerMinFragments`   | 15      | 1–200      | fewest fragments in a natural shower.                                                                                                                                                                                 |
| `showerMaxFragments`   | 20      | 1–200      | most fragments in a natural shower. if it's below `showerMinFragments`, `showerMinFragments` is used for both.                                                                                                        |
| `showerAnounce`        | true    | true/false | chat message for every player in the dimension when a shower starts.                                                                                                                                                  |

### common: `config/moonfragments-common.toml`

these are part of the game's data, so changes only apply after `/reload` or a restart. on a server, the server's copy decides, so players' own copies don't matter there.

| setting             | default | what it does                                                                                          |
| ------------------- | ------- | ----------------------------------------------------------------------------------------------------- |
| `enchantingTable`   | false   | moonfragment enchants offered by the enchanting table.                                                |
| `randomLoot`        | true    | moonfragment enchants appear on enchanted books and gear from chests, fishing and other random loot.  |
| `librarianBooks`    | true    | moonfragment enchants appear on enchanted books sold by librarian villagers.                          |
| `villagerEquipment` | false   | moonfragment enchants appear on enchanted armor sold by villagers (armorers).                         |
| `mobSpawnEquipment` | true    | moonfragment enchants appear on enchanted armor that zombies, skeletons and other mobs spawn wearing. |

enchants and items are compatible with `/enchant` or `/give`.

## plays well with

- [lambdynamiclights](https://modrinth.com/mod/lambdynamiclights): optional. fragments and gear light up when held, dropped or worn. not bundled.
- minimaps (xaero's, journeymap, voxelmap): fragments show up as icons.
- sodium: yes.
