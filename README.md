# [GraveStone mod - Extended](http://gravestone.nightkosh.com/) [![Curseforge](http://cf.way2muchnoise.eu/full_gravestone-mod-extended_downloads.svg)](https://minecraft.curseforge.com/projects/gravestone-mod-extended) [![Curseforge](http://cf.way2muchnoise.eu/versions/For%20MC_gravestone-mod-extended_all.svg)](https://minecraft.curseforge.com/projects/gravestone-mod-extended)

This is an addition to the [Gravestone mod - Graves](https://github.com/NightKosh/Gravestone-mod-Graves).  In minecraft 1.7.10 and earlier it was a standalone mod, but I decide ti split it on two parts in next versions of minecraft. This module adds additional features to the graves, new blocks, items, mobs, potions, enchantments and structures to the original mod.

For more information visit [official site](http://gravestone.nightkosh.com/) or [minecraft forum](http://www.minecraftforum.net/forums/mapping-and-modding/minecraft-mods/1288082-gravestone-mod)

## Minecraft versions
"Master branch" contains mod sources for the latest version of the Minecraft I'm working on. Any previous versions contains in an own branches.

## Requirements
1. [NeoForge](https://neoforged.net/) (check "build.gradle" file to know required NeoForge version)
2. [Jdk 25.0.1](https://jdk.java.net/archive/) (do not forget to enable its support in your IDE)
3. [Gradle 9.2.1](https://gradle.org/releases/)

## Dependencies.
**Be careful some of these API/MODS may not be updated yet, or may be bugged!**

## Dependencies - MODS.

1. [Gravestone mod - Graves](https://minecraft.curseforge.com/projects/gravestone-mod-graves/files) 

## Dependencies - API.

1. [Sophisticated wolves API](https://github.com/NightKosh/Sophisticated-wolves-API) (will be loaded as git submodule)
2. ~~[Thaumcraft API](https://github.com/Azanor/thaumcraft-api) (will be loaded as git submodule)~~

## Get started

1. Clone mod repository
2. ~~Download NeoForge and copy "gradlew.bat", "gradlew" files and "gradle" directory to mod folder(and any other files which may requires)~~
3. Download required mods and place them to the "external_libs" folder (look to the "build.gradle" to "dependencies" section for the mods versions):
   * [Gravestone mod - Graves](https://www.curseforge.com/minecraft/mc-mods/gravestone-mod-graves/files/2634989)
   * [Advanced Fishing](https://www.curseforge.com/minecraft/mc-mods/advanced-fishing/files/2628531)
4. Download mod's API
   * Download [submodules](https://git-scm.com/book/en/v2/Git-Tools-Submodules)
      * Run next commands from mod folder:
      ```
        git submodule init
        git submodule update
      ```
   * ~~Download other API's manually and place them into "src/main/java/" folder~~
5. Download MDK from NeoForge
6. Import mod to your ide as "new Gradle project"


## Gradle commands
1. Running client
    ```
        gradlew runClient
    ```
2. Running Server
    ```
        gradlew runServer
    ```
3. Build mod as .jar file
    ```
        gradlew build
    ```
4. Run tests

    Reload the Gradle project in IntelliJ IDEA after upgrading. Gradle imports
    `src/gameTest` as a separate source set. The test mod and its world preset
    are loaded only by the GameTest server and stay out of the release JAR.

    | Command | Checks |
    | --- | --- |
    | `gradlew check` | Compile GameTests, process their resources and run fast checks, including grave placement |
    | `gradlew build` | Run `check` and build the mod without starting Minecraft |
    | `gradlew runGameTestServer` | Run all Minecraft integration tests |
    | `gradlew runGameTestServer -Ptests=graves` | Run one group (`graves`, `catacombs`, `equipment` or `items`) |
    | `gradlew checkAll` | Run fast checks and the GameTest server |

    Use `.\gradlew.bat` in PowerShell or `./gradlew` on Linux and macOS.
    Groups correspond to the subdirectories under
    `src/gameTest/resources/data/gravestone_extended_tests/test_instance`.

For more information, look at "minecraft NeoForge" README.txt file (it's not included to this repository) or [this link](https://docs.neoforged.net/)



## Useful commands

## Apply an enchantment on item:
### Weapon enchantments:
1. Vampiric Touch
    ```
        /enchant @s gravestone_extended:vampiric_touch 1
    ```
2. Poisoned Blade
    ```
        /enchant @s gravestone_extended:poisoned_blade 2
    ```
3. Withered Blade
    ```
        /enchant @s gravestone_extended:withered_blade 2
    ```
4. Shadow of Death
    ```
        /enchant @s gravestone_extended:shadow_of_death 5
    ```
5. True Strike
    ```
        /enchant @s gravestone_extended:true_strike 2
    ```

### Shield enchantments:
1. Mirror of Pain
    ```
        /enchant @s gravestone_extended:mirror_of_pain 3
    ```

### Tools enchantments:
1. Bone Rain
    ```
        /enchant @s gravestone_extended:bone_rain 1
    ```
2. Crimson Copy
    ```
        /enchant @s gravestone_extended:crimson_copy 3
    ```

### Armor enchantments:
1. Gilded Sheen
    ```
        /enchant @s gravestone_extended:gilded_sheen 1
    ```
2. Web Crawler
    ```
        /enchant @s gravestone_extended:web_crawler 1
    ```
3. Frozen Nether
    ```
        /enchant @s gravestone_extended:frozen_nether 2
    ```

### Curse enchantments:
1. Curse of Awkwardness
    ```
        /enchant @s gravestone_extended:curse_of_awkwardness 1
    ```
2. Curse of Fragility
    ```
        /enchant @s gravestone_extended:curse_of_fragility 3
    ```

### Structures generation:
1. Grave
    ```
        /place feature gravestone_extended:single_grave_manual ~ ~ ~
    ```
2. Opened grave
    ```
        /place feature gravestone_extended:opened_grave_manual ~ ~ ~
    ```
3. Catacombs
    ```
        /place structure gravestone_extended:catacombs ~ ~ ~
    ```
    ```
        /place feature gravestone_extended:catacombs/graveyard
        /place feature gravestone_extended:catacombs/portal
        /place feature gravestone_extended:catacombs/corridor
        /place feature gravestone_extended:catacombs/trap_corridor
        /place feature gravestone_extended:catacombs/grave_corridor
        /place feature gravestone_extended:catacombs/trap_corridor
        /place feature gravestone_extended:catacombs/spiders_corridor
        /place feature gravestone_extended:catacombs/crossing
        /place feature gravestone_extended:catacombs/stairs
        /place feature gravestone_extended:catacombs/creeper_room
        /place feature gravestone_extended:catacombs/ender_hall
        /place feature gravestone_extended:catacombs/grave_hall
        /place feature gravestone_extended:catacombs/statues_hall
        /place feature gravestone_extended:catacombs/bridge
        /place feature gravestone_extended:catacombs/treasury
        /place feature gravestone_extended:catacombs/wither_hall
    ```

### Village structures generation:
1. Cemetery
    ```
        /place jigsaw gravestone_extended:cemetery/plains minecraft:building_entrance 1 ~ ~1 ~
        /place jigsaw gravestone_extended:cemetery/plains/zombie minecraft:building_entrance 1 ~ ~1 ~
    ```
    ```
        /place jigsaw gravestone_extended:cemetery/desert minecraft:building_entrance 1 ~ ~1 ~
        /place jigsaw gravestone_extended:cemetery/desert/zombie minecraft:building_entrance 1 ~ ~1 ~
    ```
    ```
        /place jigsaw gravestone_extended:cemetery/savanna minecraft:building_entrance 1 ~ ~1 ~
        /place jigsaw gravestone_extended:cemetery/savanna/zombie minecraft:building_entrance 1 ~ ~1 ~
    ```
    ```
        /place jigsaw gravestone_extended:cemetery/taiga minecraft:building_entrance 1 ~ ~1 ~
        /place jigsaw gravestone_extended:cemetery/taiga/zombie minecraft:building_entrance 1 ~ ~1 ~
    ```
    ```
        /place jigsaw gravestone_extended:cemetery/snowy minecraft:building_entrance 1 ~ ~1 ~
        /place jigsaw gravestone_extended:cemetery/snowy/zombie minecraft:building_entrance 1 ~ ~1 ~
    ```
2. Undertaker house
    ```
        /place jigsaw gravestone_extended:undertaker/plains minecraft:building_entrance 1 ~ ~1 ~
        /place jigsaw gravestone_extended:undertaker/plains/zombie minecraft:building_entrance 1 ~ ~1 ~
    ```
    ```
        /place jigsaw gravestone_extended:undertaker/desert minecraft:building_entrance 1 ~ ~1 ~
        /place jigsaw gravestone_extended:undertaker/desert/zombie minecraft:building_entrance 1 ~ ~1 ~
    ```
    ```
        /place jigsaw gravestone_extended:undertaker/savanna minecraft:building_entrance 1 ~ ~1 ~
        /place jigsaw gravestone_extended:undertaker/savanna/zombie minecraft:building_entrance 1 ~ ~1 ~
    ```
    ```
        /place jigsaw gravestone_extended:undertaker/taiga minecraft:building_entrance 1 ~ ~1 ~
        /place jigsaw gravestone_extended:undertaker/taiga/zombie minecraft:building_entrance 1 ~ ~1 ~
    ```
    ```
        /place jigsaw gravestone_extended:undertaker/snowy minecraft:building_entrance 1 ~ ~1 ~
        /place jigsaw gravestone_extended:undertaker/snowy/zombie minecraft:building_entrance 1 ~ ~1 ~
    ```
3. Memorials
    ```
       /place jigsaw gravestone_extended:memorial/plains minecraft:building_entrance 1 ~ ~1 ~
       /place jigsaw gravestone_extended:memorial/desert minecraft:building_entrance 1 ~ ~1 ~
       /place jigsaw gravestone_extended:memorial/savanna minecraft:building_entrance 1 ~ ~1 ~
       /place jigsaw gravestone_extended:memorial/snowy minecraft:building_entrance 1 ~ ~1 ~
       /place jigsaw gravestone_extended:memorial/taiga minecraft:building_entrance 1 ~ ~1 ~
    ```
