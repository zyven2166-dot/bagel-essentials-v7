# Totally Legit (Demo Edition)

A server-side Fabric streamer utility for **Minecraft 1.21.11 / Java 21**.
It creates clearly labelled staged effects. It is not a real economy system.

## Safety and inventory guarantees

- All payment values, prices, donation totals, TPS text, and giveaway prizes are simulations.
- Every generated prop has `[DEMO — NOT REAL]` in its lore.
- `/legit reveal <player>` adds `[NOT REAL]` to generated demo items.
- The shop does **not** take diamonds, currency, or other player items.
- No real inventory item is deleted, consumed, renamed, or modified.
- The demo restart timer never restarts the server.
- No custom blocks, entities, or registered item types are added.

## Requirements

- Minecraft 1.21.11
- Java 21 JDK
- Fabric Loader 0.18.x
- Fabric API 0.141.x for 1.21.11
- Gradle 9.2+ (Loom 1.14 requires Gradle 9.2)

## Build

1. Extract the ZIP.
2. Open a terminal in the `totally-legit` project directory.
3. Run `gradle wrapper` if the project does not contain a wrapper yet.
4. Run `gradlew build` on Windows, or `./gradlew build` on macOS/Linux.
5. The mod JAR will be in `build/libs/`.

The build requires internet access the first time so Gradle can download Minecraft, Yarn, Loom, Loader, and Fabric API dependencies.

## Install

1. Install Fabric Loader for Minecraft 1.21.11 on the dedicated server.
2. Put the matching Fabric API JAR in the server's `mods` folder.
3. Put `totally-legit-1.1.0.jar` in the server's `mods` folder.
4. Start the server. Vanilla clients do not need the mod or a resource pack.

## Commands

| Command | Description |
|---|---|
| `/pay <player> <amount>` | Broadcasts a staged payment, plays sounds, and drops a demo bill prop for 10 seconds. |
| `/legit item <id>` | Gives a prop: `bill`, `receipt`, `excalibur`, `chestplate`, `mending`, `fortune`, `diamonds`, or `trial`. |
| `/legit shop` | Shows the staged demo shop and prices. |
| `/legit buy <id>` | Grants a demo item without collecting real payment. |
| `/legit spin` | Plays a fixed cosmetic spin-themed animation (no random prize). |
| `/legit giveaway` | Starts a 60-second staged giveaway and selects an online player for a demo diamond. |
| `/legit restart` | Starts a five-minute countdown; the server does not restart. |
| `/legit reveal <player>` | Marks generated demo props in the target's inventory. |
| `/legit config` | Prints current module toggles. |
| `/legit reload` | Reloads JSON config (permission level 2). |

## Config

On first launch, the mod creates `config/totally-legit.json`.
It contains module toggles and `actuallyRealItemIds`. An ID in that set is blocked from fake-item creation.

## Current implementation notes

This is a source project, not a verified release binary. It provides command-driven shop interactions rather than an interactive chest GUI. The HUD currently provides a donation boss bar and simulated TPS action-bar readout; it does not inject fabricated player profiles into the tab list or create an actual vanilla advancement toast. Those require additional protocol/advancement work and should be tested against the exact server build before being advertised as supported.
