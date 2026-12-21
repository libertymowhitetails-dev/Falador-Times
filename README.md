<div align="center">

<img src="icon.png" alt="The Falador Times" width="128">

# The Falador Times

### Gielinor's most unreliable newspaper.
### Your clan's most reliable informant.

![Version](https://img.shields.io/badge/version-1.0.0-gold)
![RuneLite](https://img.shields.io/badge/RuneLite-Plugin-orange)
![Discord](https://img.shields.io/badge/Discord-Integrated-5865F2)
![Status](https://img.shields.io/badge/status-Pending%20Plugin%20Hub%20Approval-yellow)

**Your achievements. Your failures. Everyone's business.**

</div>

---

## About

The Falador Times is a Discord-integrated RuneLite plugin that transforms your Old School RuneScape adventures into satirical newspaper reports.

From valuable drops and personal bests to embarrassing deaths and ridiculous dry streaks, our dedicated reporting team makes sure your friends never miss a story.

Nobody is safe from the press.

## Features

### Loot & Economy
- Valuable drop notifications
- Custom minimum GP value filter
- Custom item watchlist
- OSRS Wiki drop rate integration
- Item thumbnails
- Clue casket reports
- Reward chest reports

### Hall of Fame
- Collection log notifications
- Combat achievement reports
- Personal best notifications
- Quest completion reports

### Bossing & Raids
- Custom boss kill count milestones
- Recurring kill count milestones
- Chambers of Xeric reports
- Theatre of Blood reports
- Tombs of Amascut reports
- Additional raid support under development

### Pet Adoption Agency
- Dedicated pet notifications
- Pet thumbnails
- Hilarious adoption headlines

### Obituaries
- PvM death reports
- Suspected PvP death reports
- Optional opponent identification when available (off by default)
- Estimated GP lost when available

### RNG Rehabilitation Center
- Custom dry streak tracking
- Configurable dry streak multiplier
- Dry streak breaker notifications
- Persistent tracking progress

### Newspaper Headquarters
- Discord webhook integration
- Optional in-game screenshots (off by default for new configurations)
- Optional item thumbnails
- Classic and Unfiltered humor modes
- Hundreds of randomized headlines
- Department-specific newspaper formatting

### Printing Department
- Simulated notification testing
- Multiple notification categories
- Optional diagnostic logging

---

## Headline Humor

Choose how disrespectful your newspaper should be.

| Classic | Unfiltered |
| --- | --- |
| FLOOR REMAINS UNDEFEATED! | LOCAL DIPSHIT FORGETS TO EAT! |
| RNG AUDIT ORDERED! | JAGEX FINALLY GIVES A SHIT! |
| DROUGHT FINALLY ENDS! | ABOUT FUCKING TIME! |

Classic is the default humor mode.

Unfiltered contains profanity and is intended for audiences comfortable with mature humor.

---

## Discord Setup

1. Open your Discord server.
2. Navigate to Server Settings.
3. Select Integrations.
4. Open Webhooks.
5. Create a new webhook.
6. Select your desired notification channel.
7. Name the webhook The Falador Times.
8. Optionally upload the official mascot as its avatar.
9. Copy the webhook URL.
10. Paste the URL into Newspaper Headquarters in the plugin settings.
11. Open the Printing Department and send a test notification.

Never share your private webhook URL publicly.

---

## Custom Item Watchlist

Track specific items regardless of their market value when rare drop notifications are enabled.

Example:

```
Abyssal whip,Black mask,Dragon warhammer
```

Useful for clan bingo events, ironman progression and personal collection goals.

## Dry Streak Tracking

Configure specific monsters and their associated target drops.

Example:

```
Abyssal demon|Abyssal whip,Cave horror|Black mask
```

Set your desired dry streak multiplier to determine when a streak qualifies for a newspaper report.

Tracking begins when configured and does not reconstruct historical loot records.

Drop rate availability depends on the supported Wiki data.

---

## Installation

The Falador Times v1.0.0 is prepared for its first public source release.

Public installation through the RuneLite Plugin Hub is pending submission and approval.

Developers can clone this repository and run the plugin using the Gradle development client.

---

## Privacy & Security

Network requests use RuneLite’s injected HTTP client. Reports are posted to the configured HTTPS Discord webhook. NPC names are sent to the OSRS Wiki Bucket API for enabled drop-rate lookups; item thumbnails reference static.runelite.net. PK reports track recent interactions and carried inventory locally when enabled; opponent names are only included in report text when explicitly enabled. Screenshots can independently reveal names and chat. Disabling the plugin suppresses queued reports; requests already submitted may still arrive.

The plugin sends enabled notification information to the Discord webhook configured by the user.

Depending on enabled settings, reports may include:

- In-game player name
- Item drops and estimated values
- Achievements and kill counts
- Death information
- In-game screenshots

Screenshots may contain visible chat messages or other information displayed in the game client.

Only configure a webhook belonging to a trusted Discord channel.

Death classifications, opponent identification, estimated losses and drop rates may not always be exact.

---

## Reporting Issues

Please use the GitHub Issues section to report bugs or suggest improvements.

When reporting an issue, include:

- Plugin version
- Notification category
- Expected behavior
- Actual behavior
- Relevant diagnostic information

Remove private webhook URLs and other sensitive information before submitting reports.

---

## Development Status

Current version: **v1.0.0 — Pending Plugin Hub Approval**

The first release is prepared for RuneLite Plugin Hub submission; approval and continued gameplay testing remain pending.

---

## Disclaimer

The Falador Times is an independent community project.

It is not affiliated with or endorsed by Jagex, Old School RuneScape, Discord or RuneLite.

---

<div align="center">

### THE FALADOR TIMES

**Established 2007**

*Your achievements. Your failures. Everyone's business.*

No adventurer is safe from the press.

</div>