# Version 1.7.22 | Minecraft 26.4
### Requires [DillonLib](https://modrinth.com/mod/dillon-lib) version 1.3 or greater.

---

# New Features

---

## Alarms, Timers and Stopwatches
- Added three new commands to create an alarm, timer or stopwatch.
  - /queso_timer - creates a countdown timer that can run either outside or inside the game's tick.
    - Example usages:
      - /queso_timer create "Preheat Oven" 5 minutes real_time
      - /queso_timer create "Check Iron Golem Farm" 20 minutes game_time
  - /queso_stopwatch - creates a stopwatch that can run either outside or inside the game's tick
    - Example usages:
      - /queso_stopwatch create "Workout" real_time
      - /queso_stopwatch create "Speedrun Timer (IGT)" game_time
  - /queso_alarm - creates an alarm which triggers at a set time (can only run in real-time)
    - Example usages:
      - /queso_alarm create "Bedtime" 12 0 am
      - /queso_alarm create "Take a Break" 1 30 pm
- These alarms can act as an ordinary alarm for the user, to help them remember something, like to take a break, get ready for bed, or check the oven for their pizza.
  - When a timer reaches 3 minutes and 1 minute, a warning message is sent to the player, reminding them of their timer.
  - When a timer is up, a final message will be sent to the player, prompting them to dismiss the timer.
  - Until the timer is dismissed (or the player leaves their current world), a ding sound will play, like a normal alarm.
- All active alarms, timers and stopwatches are displayed on the Hud via debug texts (enabled by default)
- All alarms, timers and stopwatches are discarded when the game is closed.
- Please report any bugs you may find to the mod's [GitHub page](https://github.com/Dillon8775/Quality-of-Queso/issues).

---

## Custom Item Groups
- Players can now create their own fully client-side creative mode item group using a simple .json file with Quality of Queso.
- No coding or datapack knowledge is required. To create custom item groups, do one of the following:
  - Run the "/queso_custom_item_groups open_file" command, which will open the file, and send the player a message with simplified instructions.
  - Navigate to the Quality of Queso Main Menu → Resources → Create Custom Item Groups... and the file will open for you.
- You can add any item to your custom item group, including items that have components (such as enchantments, custom names, models, etc.).
- You can use [this /give command generator](https://www.gamergeeks.net/apps/minecraft/give-command-generator) to generate an item you'd like to add and then simply copy the item in the command box to add to your custom item group list.
- To see your new item group in-game, save the file, and restart your game.
- If there are any errors in your item group, whenever you open the creative mode screen, any error message will be sent to you in chat (the game will *not* crash, it will handle it accordingly).
- The only restriction is that you cannot add items of the same type to the same item group (ex. 2 netherite chestplates will not be accepted). This is default Minecraft behavior, even the game's built-in item groups cannot do this.
- Please report any bugs you may find to the mod's [GitHub page](https://github.com/Dillon8775/Quality-of-Queso/issues).

---

## Half-Moving
- Added a new feature called Half Moving, where you can hold SHIFT and right-click any item to quickly move half of its current stack.

---

## Pro-Tips
- Added pro-tip messages to the Quality of Queso main menu screen.
- You can toggle these in the General tab.

---

# Changes

---

## Debug Huds
- Due to a overhaul of the debug system in Minecraft 26.4, Quality of Queso's debug huds have also been revamped.
- All time-related debug huds are grouped together.
- Grouped other related debug huds together in the mod.
- Added 4 new debug entries.
  - Play time - displays the player's play time for the world they are playing in (works in singleplayer and servers)
  - Potion effects - displays an in-depth list of all the player's current potion effects
  - Simple FPS - displays the player's FPS value (excluding monitor refresh rate and other redundant information, unlike Minecraft's default one)
  - Alarms, Timers and Stopwatches - (mentioned above) displays all active alarms, timers and stopwatches.
- Removed the Visual Time debug entry.

---

## Multi-Server Configs Removed
- After careful thought from me (Dillon8775, the mod creator) and MannyQUESO (co-owner of Quality of Queso), Multi-server configs have been removed from the mod, due to how buggy and inconsistent it has been ever since it was first introduced.
- You can still add blacklisted servers to stop the mod from functioning, or disable the mod entirely with the simple "Enable Mod" option (no game restart is required).
- In addition to this, the "Enable Mod" option is now a common-side option (works on both the client and server respectively now).
  - The Enable mod option itself has also been improved.

---

## Configuration
- Due to how Minecraft renders it's sky, the Dark Disc option has been removed from the mod.
- Due to new DillonLib changes, the Quality of Queso main menu button is now placed in the new Dillon's Mods screen.
- The "Miscellaneous" category has been removed, and any previous "Miscellaneous" option has been moved to a more appropriate category that better fits the options description.
- The "Accessibility" category has been renamed to "Miscellaneous". Any option that was listed under the Accessibility tab now sits under the new Miscellaneous tab.
- Moved the "Red Armor Tint" option to the new Miscellaneous tab.
- Added a new Miscellaneous option where you can determine which side the mod's debug text appears on (requires a restart to take effect).
- Added a new Miscellaneous option called Reposition Bulk Craft Button, which allows the user to determine if the bulk craft button should be placed next to the crafting grid, regardless of the Layout setting.
- Enabling the Force Anti-Rage Quit option now disables Minecraft's Quit Shortcuts option (to prevent the user from ALT-F4ing the game).
- Added a new category called "Dings and Alarms", which holds options like the Elytra Alarm, Mob Hit Ding, and settings for the new alarms, timers and stopwatches.
- Added a new category called "Debug Text" for the mod's debug text, which provides a cleaner description of what each debug text does
  - You can still configure the mod's debug text via F3 + F6, but the new category in the mod's settings makes things easier to understand.
  - Additionally, the "Local Time" and "Alarms, Timers and Stopwatches" debug texts are enabled by default, and apply to Minecraft's "Default" F3 profile.
- Revamped the Fov effects category.
- Cleaned up all configuration files, so you may see that some of your options have been reset.
- Removed the "Universal" options file, as Multi-Server configs have been removed.
- Removed some mixin options.

---

## Commands
- The /itemframesearcher command has been renamed to /queso_item_frame_searcher.
- Increased the maximum search radius for the /queso_item_frame_searcher command to 512 blocks to match the GUI's limit.
- All Quality of Queso commands now intentionally start with /queso to make it easier to access all the mod's commands.
- Added a /help parameter for each Quality of Queso command.

---

## Management
- As mentioned above, added a new feature called Half Moving, where you can quickly move half of a stack by shift + right-clicking.
- Additionally, scroll moving logic has been improved to track the slot you are hovering as the source slot to pull to.
- Management buttons now have a blue focused texture.
- Revamped the default management button layout.
- You can now drop locked hotbar slots without disabling the Prevent Dropping option by holding ALT.
- You can no longer quick equip if your cursor is holding something.
- Highlight Matching Items is now a customizable keybind, hold CTRL + H to highlight matching items.
- Highlighted slots now only highlight slots in a container if the user is attempting to drop out a certain type of item in said container.
- The Bulk Trade and Bulk Craft button have been merged into one button.
  - They both work the same as before, but the Bulk Trade button now uses the Bulk Craft texture, instead of having its own dedicated texture.
- Drag Sorting is now disabled by default.

---

## UI
- Added more features to the Enhanced Cursor.
- Completely revamped Quality of Queso's main menu screen, and the Hud positions screen.
- You can now modify the visual clock position in the Hud Positions screen.
- You can now backup all Quality of Queso config files by shift-clicking the folder button in the Quality of Queso main menu.
- The Open World Directory and Blacklist Server buttons have been combined into one button, appearing in the Dillon's Mods screen and the Quality of Queso main menu. Additionally, the button will also play a open book sound if pressed in a world/server.
- If the [Essential]() mod is loaded, the Open Screenshots Folder button will play the Essential's screenshot sound.
- Removed the option to determine where the View Last Known Ender Chest button should appear. It now only appears in the Quality of Queso main menu.

---

## Optimizations
- Massive optimizations, improvements and tweaks to screen handling, singular moving, tooltips, and other backend features.

---

## Bugs Fixed
- [Bug #45](https://github.com/Dillon8775/Quality-of-Queso/issues/45): Save search text doesn't work.
- [Bug #46](https://github.com/Dillon8775/Quality-of-Queso/issues/46): The game crashes when the Sort button is disabled.
- [Bug #47](https://github.com/Dillon8775/Quality-of-Queso/issues/47): Disabling Fluid fov modification effects the player's Fov when entering the death screen.
- [Bug #48](https://github.com/Dillon8775/Quality-of-Queso/issues/48): Client config files load on the server.
- [Bug #49](https://github.com/Dillon8775/Quality-of-Queso/issues/49): Pressing E in other container-like screens always closes the screen, even if a search box is focused (ex. anvil screens)
- [Bug #50](https://github.com/Dillon8775/Quality-of-Queso/issues/50) - Missing tooltip translations with query management.