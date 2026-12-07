## Description
A port of the Scape and Run: Parasites Minecraft mod from Forge 1.12.2 to Forge 1.16.5.

### Parasite Canister (`canisterbag.json` / `ItemParasiteCanister`)
- **1.12.2 Behavior:** Crafting 9 Assimilated Flesh (`data/srparasites/recipes/canisterbag.json`) originally output `srparasites:parasitecanister` with metadata `"data": 3` (pre-filled with 3 charges).
- **1.16.5 Change:** Item metadata on crafting results is unsupported in 1.16.5 JSON recipes, so `"data": 3` was stripped during resource migration and `parasitecanister` is kept as a single item.
- **Java TODO:** When porting `ItemParasiteCanister.java`, ensure crafting via `canisterbag.json` initializes the canister's NBT/fill charge to `3` (either via `Item#onCraftedBy` or a custom `IRecipeSerializer`).



Source installation information for modders
-------------------------------------------
This code follows the Minecraft Forge installation methodology. It will apply
some small patches to the vanilla MCP source code, giving you and it access 
to some of the data and functions you need to build a successful mod.

Note also that the patches are built against "un-renamed" MCP source code (aka
SRG Names) - this means that you will not be able to read them directly against
normal code.

Setup Process:
==============================

Step 1: Open your command-line and browse to the folder where you extracted the zip file.

Step 2: You're left with a choice.
If you prefer to use Eclipse:
1. Run the following command: `./gradlew genEclipseRuns`
2. Open Eclipse, Import > Existing Gradle Project > Select Folder 
   or run `gradlew eclipse` to generate the project.

If you prefer to use IntelliJ:
1. Open IDEA, and import project.
2. Select your build.gradle file and have it import.
3. Run the following command: `./gradlew genIntellijRuns`
4. Refresh the Gradle Project in IDEA if required.

If at any point you are missing libraries in your IDE, or you've run into problems you can 
run `gradlew --refresh-dependencies` to refresh the local cache. `gradlew clean` to reset everything 
{this does not affect your code} and then start the process again.

Mapping Names:
=============================
By default, the MDK is configured to use the official mapping names from Mojang for methods and fields 
in the Minecraft codebase. These names are covered by a specific license. All modders should be aware of this
license, if you do not agree with it you can change your mapping names to other crowdsourced names in your 
build.gradle. For the latest license text, refer to the mapping file itself, or the reference copy here:
https://github.com/MinecraftForge/MCPConfig/blob/master/Mojang.md

Additional Resources: 
=========================
Community Documentation: https://docs.minecraftforge.net/en/1.16.x/gettingstarted/
LexManos' Install Video: https://youtu.be/8VEdtQLuLO0
Forge Forums: https://forums.minecraftforge.net/
Forge Discord: https://discord.minecraftforge.net/
