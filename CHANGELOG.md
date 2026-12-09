# Changelog

# Tsuki Unreleased

## Feature

- Furnace fuel values now come from the `neoforge:furnace_fuels` data map
  - Data packs can now override or extend these values
- The Cooking Pot's "stack inputs" option now follows the interacting player's client setting
  - The preference is sent to the server through a new `tsuki:cooking_pot_stacking` payload, so it also works on dedicated servers

## Change

- Yata No Kagami noclip no longer redirects `Player#isSpectator()`
  - Re-implemented through `aiStep`, `touch` and `updatePlayerPose` hooks
  - Fixes conflicts with other mods that redirect the same method
- Fire Blade now ignites the target for 30 seconds instead of 10 minutes
- Seed drops from grass and ferns are now much rarer
  - Grass drops fell from 62.5% to 15%, fern drops from 62.5% to 25%
- Exhausted maple sap logs now revert to normal maple logs on a random tick
  - Sap logs that can still be tapped stay carved
- Magatama and Yata No Kagami equipment checks now use a per-player, per-tick cache
  - Fixes the hotbar and Curios being rescanned on every helper call
  - Magatama and Yata No Kagami are now also detected in the offhand

## Performance

- Machine tick handlers now run on the server only; clients are updated through block entity sync
- Shoji panels are no longer rendered outside the view frustum
- Ambient effects only run their expensive checks after the random gate passes
  - Foxfire (Kitunebi) and maple spiles no longer look up nearby players/recipes on every rendered frame
- Repeated rendering work is cached
  - Drink display model offsets and the stone mortar texture
- Futon daytime acceleration no longer scans every player in the level each tick
  - Sleepers are tracked in a set and cleaned up on logout/dimension change
- Curios integration resolves the mod-loaded state once instead of on every equipment check
- Crop splints no longer request random ticks, since they never handled them
- The Mythic Pickaxe no longer rewrites its custom data on every experience gain once it has been initialised

## Bug Fix

- Fixed inventory and block changes running on the client for the Chopping Board, Obon, Shaker, Nabe, Teishoku, Teishoku (Finished) and Broom
  - These now run on the server only, fixing client-side desync and client-only block destruction
- Fixed stored items being lost when the Chopping Board / Obon could not put them into a full inventory
- Fixed the Cooking Pot serving recipe mutating the crafting grid input stack in place
- Fixed the Cooking Pot sharing meal and container stacks with the item used to place it
- Fixed the Distiller and Fermenter accepting recipes with more than three results
  - Recipes with missing `ingredients`/`results` fields no longer crash the game
- Fixed the Distiller tray support state not updating when the heat source below changes
- Fixed bamboo not growing because random ticks were never scheduled for it
- Fixed the Mythic Pickaxe level-up loop hanging when the configured EXP threshold is 1 or lower
- Fixed the Noren and Teishoku (Finished) blocks being destroyed on the client as well as on the server
- Fixed Chopping Board cutting particles using `Math.random()` instead of the level's random source
- Fixed Maid Restaurant using one cached container ingredient for every item with the same container item, ignoring item components
- Maid Restaurant now collects finished output before checking heat/fluid, so a cold or fluid-mismatched machine does not strand meals
- Fixed component-carrying meals and machine outputs being merged with stacks that only shared the same item
  - Applies to the Cooking Pot, Stone Mortar, Distiller and Fermenter
- Fixed the Nabe and Teishoku being eaten on the client as well as on the server
- Fixed pepper and vanilla crop splints being broken on the client when their support block changed
- Fixed crops replacing dirt with farmland on the client
- Fixed the broom throwing when used without a player, such as from a dispenser
- Fixed experience splitting using `Math.random()` instead of the level's random source
- Fixed Kaleidoscope Tavern shaker recipes remaining stale after a client recipe reload
- Fixed `c:foods/dough` forming a tag cycle with Kaleidoscope Cookery's `c:dough` tag
- Fixed Maid Restaurant failing to feed a machine when an ingredient was split across several inventory slots

## Compat

- Kaleidoscope Tavern
  - Tsuki's shaker can now use Kaleidoscope Tavern's shaker (mixology) recipes
  - Tavern recipes allow extra shaker inputs and bypass Tsuki's native base/flavour rules when a Tavern recipe matches
  - Kaleidoscope Tavern spirits are recognised as base drinks dynamically through their bottle type and brew level, so new Tavern spirits work without a hard-coded list
  - Bridged Tavern shaker recipes are listed in JEI and EMI under their Tavern recipe ids
  - Tavern bottles below Tavern's shaker brew level are rejected by Tsuki's shaker, matching Tavern's own shaker
  - Tavern drinks require their Tavern container when poured onto a drink display
  - Tavern shaker recipes are refreshed when the client receives updated recipes
- Every Compat (Wood Good)
  - Sakura, maple, ume and bamboo are registered as Every Compat wood types
  - Existing Tsuki stairs, slabs, fences, gates, pressure plates and buttons are mapped to their wood type
- Cooking for Blockheads
  - Tsuki's chopping board, stone mortar, fermenter, distiller and cooking pot can provide kitchen ingredients
  - Tsuki's common ingredients are exposed through `cookingforblockheads:ingredients`
- Create: Central Kitchen
  - Create packagers can unpack cooking pot recipes directly into Tsuki's cooking pot
  - Farmer's Delight and Kaleidoscope Cookery pot recipes are also exposed to packagers and Maid Restaurant, since they are converted into native cooking pot recipes on the server
  - Create mechanical arms can insert serving containers into and extract meals from Tsuki's cooking pot
    - Mirrors Central Kitchen's Farmer's Delight cooking pot arm point
  - Packagers can unpack the item ingredients of cooking pot recipes that also require a fluid, because the fluid can be supplied separately (for example by Create Fluid Logistics)
- Create Fluid Logistics
  - Tsuki's fluid machines are valid targets for the Mechanical Fluid Gun
  - Fluid packages can fill Tsuki's cooking pot, fermenter, distiller and maple cauldron through their fluid handlers
- Jade
  - The stone mortar now shows its recipe progress in the tooltip
- Maid Restaurant
  - Tsuki's cooking pot is registered as a restaurant work block and cooking capability
  - The chopping board, shaker, fermenter, distiller and stone mortar now also expose Maid Restaurant cooking capabilities
  - The stone mortar capability respects each recipe's per-craft input count
  - The shaker capability now accumulates shake progress instead of completing a drink in a single tick
- Better Combat
  - Katanas, tachi, kodachi, shinai, knives, hammers, pickaxes and the broom now use Better Combat weapon attributes
- Aquaculture 2 / Tide 2
  - Their raw and cooked fish are accepted by Tsuki's fish tags and recipes
- Serene Seasons
  - Tsuki crops and seeds are assigned to spring, summer, autumn and winter crop tags
  - Sakura and ume saplings are limited to spring, and maple saplings to autumn
- Diet
  - Diet group tags are generated from Tsuki's existing TFC FoodInfo nutrient data for both AppleSeed Edition and Diet Revived
  - Sugar classification is indirected through `tsuki:diet_sugars`, which data packs can replace to override the defaults
- Youkai's Homecoming (unofficial 1.21.1 port) / Youkais' Feasts
  - Green and black tea leaves are now interchangeable through `c:tea_leaves/green` and `c:tea_leaves/black`
  - Added the general `c:tea_leaves` tag on top of the green and black sub-tags
  - Tsuki tea recipes now use the tea leaf tags, so Youkai's Homecoming tea leaves can be used in them
  - Rice, cabbage, onion, tomato, cucumber, dough, egg, milk, raw fish, soybean, red bean and grape tags are now shared
  - Youkai's Homecoming raw and cooked fish (tuna, crab, eel) are now accepted by Tsuki's fish tags
  - Public `c:` aliases such as `c:foods/raw_fish`, `c:foods/rice`, `c:foods/milk` and `c:milks` are now provided for other mods
  - Tsuki cooked rice and natto are exposed to Youkai's corresponding tags
  - Cucumber, soybean and grape compatibility now uses the shared/common item tags where Youkai provides them
- Crabber's Delight
  - Tsuki shrimp is now part of `crabbersdelight:raw_seafood`
  - Crabber's Delight shrimp is now accepted by Tsuki's `c:shrimp` recipes
- Thaumaturge
  - Generated aspect data for all Tsuki items and entities

## Others

- Optional integrations are declared as compile-only dependencies and only register when every required mod is loaded
- Optional integrations are registered through a single registry, and a failing integration is logged instead of preventing Tsuki from starting
- The compat page in the in-game guide was updated for the new integrations

# Tsuki 1.9.1

Most of changes were dome by [rianfalltwilight-lab](https://www.curseforge.com/members/rianfalltwilight)

## Feature

- Wall Light & Ceiling Light now render with their GeckoLib geo models when held or in the inventory
- New model for Piña Colada
- Soulbound Magatama & Yata No Kagami are restored to their original Curios slot after respawn when possible

## Change

- Guide delivery is now tracked per player UUID in the world save
  - The "missing guide mod" notice is shown only once per player
  - This should fix the weird persistent data lost bug
- Magatama effects are synced on lifecycle events instead of every tick
  - Maybe have un-synced bugs, but this change gives much performance improvement.
  
- Futon daytime acceleration now restores the dimension's previous `dayTimePerTick`
- Sprinkler
  - Wetting is spread over 20 ticks instead of every sprinkler on the same tick
  - Skips unloaded chunks, already-moist farmland and non-growable blocks
  - Bonemeal growth re-reads the block state between stages
- Orange Magatama food use is now also applied on the client, matching the server

## Performance

- Machine recipe lookups now reuse cached results
- Cooking Pot no longer rescans every compact recipes each tick
- Light beam rendering uses scalar math and reused vertices, with fewer allocations
- Red Magatama target list is cached instead of being reparsed for every entity
- Sprinkler no longer force-loads chunks or sends block updates for already-wet farmland

## Bug Fix

- Fixed the game freezing when looking at large Shoji doors (#19)
- Fixed the Wall Light and Ceiling Light item models
- Fixed soulbound items duplicating when `keepInventory` is enabled
- Fixed Sprinkler growth stages overwriting each other 
- Fixed automation inserting items into the Cooking Pot / Stone Mortar output slots
- Fixed the Shaker dropping items on the client
- Fixed the "missing guide mod" message being sent on every login

## Security

- The easter egg reward is now limited to UUID
- Light configuration packets now require the matching menu, position and interaction distance

## Others

- Optimize images
- Updated author and credits metadata

# Tsuki 1.9.0

## **BREAKING CHANGE**

*   **Change TerraBlender to Lithostitched**
*   Add Ageratum Guide Support, now GuideME is Optional
    *   But GuideME still have a better display

# Tsuki 1.8.1

## Feature

- Ceiling Light & Wall Light: Shoots dynamic beams in different polygons, from Maple Tree mod

## Change

- Change the default value of bambooSpread to false
- Move giveGuide from persistentData to advancement

## Bug Fix

- [Critical] The Pot could duplicate almost every item due to Create's wrong impl
- The model of the straw hat is too small
- The Soulbound of Magatama ignores Curios slots

# Tsuki 1.8.0

## Feature

- Hot Spring
  - Naturally generated in the world
  - Summon poof particles
  - Recover health
- Yata No Kagami
  - New charm, like the Magatama
  - Crafted with Steel Ingot and Copper Blocks
  - Pass through blocks when creative flying
- New models of some cocktails
  - Some cocktail recipes are changed to be consistent with the models
- More Wood blocks
- New Music disc: [るいご - ウォルフライエブライニクルシュリーク](https://nepiapororecords.bandcamp.com/track/--65)
- Drinking Cola will generate a harmless explosion to push the player high
- Link wine fluids to the wine bottles
- Configs of Bamboo spread


## Change

- The light level of Sakura Leaves was reduced from 8 to 3
- Re-add Sheath Katana recipes
  - To compat epic combat & better combat
- Change the Base Drinks of Shaker into tags
- Remove cocktail recipes of Create Mechanical Mixer
  - Because Mechanical Mixer deals wrong on these recipes
- Remove initializeClient
- Optimize images

## Bug Fix

- Ores lost tags
- Leaves could suffocate players
- Bamboo Lantern did not drop itself
- All fluids used the wrong textures
- The client sometimes crashed with NPE when connecting to the server
- The Lighthouse Illumination GUI does not close after pressing 'Apply'

## Others

- Add license of Bamboo
- Add license of Carpet

# Tsuki 1.7.0

## Feature

- Sprinker: Irrigates farmland and accelerates crop growth, from Maple Tree mod
- Lighthouse Illumination: Shoots dynamic beams in different polygons, from Maple Tree mod

# Tsuki 1.6.1

## Feature

- Allow Sakura Guide Crafting without GuideME to compat Abyss Sonata.
- Improve Guide.

## Bug Fix

- Knives have a wrong tag.

# Tsuki 1.6.0

## Refactor

- **Re-arrange the common config 重构配置文件**
  - **For Modpack Creator & Server Hoster，please re-configure all configuration!**
  - **对于整合包创作者与服主，请务必重新配置所有配置！**

## Feature

- Sync Japanese Cooking Pot dropping behavior to Farmer's Delight Cooking Pot.
  - Breaking Japanese Cooking Pot will remain the display meal.
  - Shapeless crafting Japanese Cooking Pot with the containers could serve the meal inside it.
- Refactor curry rice recipe into Japanese Cooking Pot to avoid bowl-return loops.
- Sakura leaves provide 8 light level.
- Futons can be used to accelerate daytime.
  - Nighttime use still follows vanilla bed sleep behavior.
- Orange Magatama effect is configurable.
- Bamboo Spread is configurable.

## Bug Fix

- Mushroom Rice recipe override Matsutake Rice recipe.
- Farmers Delight compatibility tags for cabbage and rice is missing.
- Tsuki fishing does not appear in fishing.
- Spectator interaction with Tsuki machine containers causing client disconnects from invalid custom menu open packets.

# Tsuki 1.5.6

## Bug Fix

- Fix: Bamboo shoot do not apply random tick.

# Tsuki 1.5.5

## Bug Fix

- Fix handheld item model.
- Fix Recipes.

# Tsuki 1.5.4

## Feature

- Add config of green magatama & red magatama.

# Tsuki 1.5.3

## Bug Fix

- Fix Emi Display

# Tsuki 1.5.2

## Bug Fix

- [Critical] Break trunk of Ume Tree when Ume Leaves is Age 5 cause the game crash.

# Tsuki 1.5.1

## Feature

- Cooking Pot now support ItemFluidHandler.

# Tsuki 1.5.0

## Feature

- Magatama: Powerful tools as the rewards of progress
- Kakeziku: Japanese style paintings, from Bamboo mod

## Bug Fix

- The models of fluid lost their blockstates.

# Tsuki 1.4.6

## Bug Fix

- Fix the recipe of rice flour.

# Tsuki 1.4.5

## Feature

- Add hinge blockstate to Shoji.
- Shoji could be interactive in the adjacent block when opening.
- Slight change the box and model of shoji to avoid z-fighting.
- Slight change the recipe of soda water.
- Move the sliced cabbage into c:crops/cabbage and change the recipe to match Farmers Delight.
- Change drink display to sneak + right-click.


## Bug Fix

- Stone Mortar Parser cannot parse list ingredients.
- Farmers Delight's rice have a wrong brown rice tag.
- The components of armors will be lost after dyeing.
- The compat recipe of chopping board doesn't work.

# Tsuki 1.4.4

## Compat

- Support Youkai's homecoming unofficial.

## Bug Fix

- The FacingSlab renders a wrong model.
- The loot tables of slabs are all wrong.

# Tsuki 1.4.3

## Feature

- Make all loot tables data-driven
- Add tooltip to the Shaker
- Change the logic of the Stone Mortar
- \[WIP!\] Add new models

## Compat

- The Japanese Cooking Pot could cook Kaileidoscope's Stir-fry Pot Recipe & Youkai's Feasts Recipe
- The Cutting Board could process Farmer's Delight's & Kaleidoscope's Cutting Board Recipe

## Bug Fix

- Remove minecraft:bamboo -> tsuki:bamboo_block
- Slightly change the language

# Tsuki 1.4.2

## Feature

- More Cocktails and ingredients
- Now all cocktails have tooltips
- Sunflower: 3-block Plant, always facing the sun, gets glowstone when harvested
- Easter Egg

## Compat

- Support KubeJS
- Support Botanypots

## Bug Fix

- Taro is not edible
- Bamboo block lost the wood tag
- Create compat recipes doesn't load correctly
- Fluid marked as input in JEI

# Tsuki 1.4.1

## Bug Fix

- The map color of leaves lost.
- The tea tag may not exist, making a warning log
- Biome translation key lost
- Shaker in the wrong creative tab
- Maple Forest has a wrong generator parameter.
- The model of the kimono contains a wrong pivot.
