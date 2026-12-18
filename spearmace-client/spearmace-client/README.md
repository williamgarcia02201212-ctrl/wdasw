# SpearMace Client (Fabric, Java 21)

Baseline target: Minecraft 1.21.4, Fabric Loader 0.16.x, Yarn mappings. Verify the versions in gradle.properties.

Build: `./gradlew build` (add the Gradle wrapper with `gradle wrapper`), jar lands in build/libs.
Open ClickGUI: Right Shift (rebindable in Options > Controls > SpearMace). Left-click toggles a module, right-click expands its settings and keybind.
Profiles: config/spearmace/profiles/*.json

## Layout
- module/        Module base, ModuleManager (tick, keybinds, HUD dispatch)
- module/modules one file per module, each with its own settings
- setting/       Bool / Number / Mode settings, JSON-serialisable
- config/        ProfileManager
- gui/           ClickGuiScreen
- util/          InvUtil (version-sensitive calls), RotationUtil, TargetUtil
- mixin/         Velocity + click counting

## Adding a module
Extend Module, call add(new XSetting(...)) in the field initialisers, override onTick/onHud, then register it in ModuleManager.

## Porting to newer versions (e.g. 1.21.11, which adds spears)
Touch points: InvUtil.select/selected (1.21.5+ use get/setSelectedSlot), the Screen mouse/key signatures in ClickGuiScreen
(changed in 1.21.9 to Click/KeyInput event objects), HudRenderCallback (newer Fabric API prefers HudElementRegistry),
InputUtil.isKeyPressed's window argument, EntityVelocityUpdateS2CPacket getters, and the doAttack signature.
Spear detection is by item id suffix "_spear", so it works without compile-time spear classes.

## Getting the mod jar
This project is already a Fabric mod (fabric.mod.json + mixins); the .jar is what you drop into `mods/`.
- Windows: run `build.bat`. Mac/Linux: run `./build.sh`. Needs JDK 21 + Gradle installed once.
- Or push the folder to a GitHub repo: the included Actions workflow builds it and attaches the jar as a downloadable artifact.
Then put `build/libs/spearmace-client-1.0.0.jar` in `.minecraft/mods` with Fabric Loader 0.16+ and Fabric API for 1.21.4.
