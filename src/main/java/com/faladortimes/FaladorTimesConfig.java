
package com.faladortimes;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.ConfigSection;


@ConfigGroup("faladortimes")
public interface FaladorTimesConfig extends Config {

    @ConfigSection(name = "Newspaper Headquarters", description = "Discord connection and report appearance", position = 0, closedByDefault = false)
    String headquarters = "headquarters";

    @ConfigSection(name = "Loot & Economy", description = "Loot reports, filters and drop rates", position = 1, closedByDefault = true)
    String loot = "loot";

    @ConfigSection(name = "Hall of Fame", description = "Achievements and personal records", position = 2, closedByDefault = true)
    String fame = "fame";

    @ConfigSection(name = "Bossing & Raids", description = "Boss milestones and raid rewards", position = 3, closedByDefault = true)
    String bossing = "bossing";

    @ConfigSection(name = "Pet Adoption Agency", description = "Pet collection reports", position = 4, closedByDefault = true)
    String pets = "pets";

    @ConfigSection(name = "Obituaries", description = "PvM and PvP death reports", position = 5, closedByDefault = true)
    String obituaries = "obituaries";

    @ConfigSection(name = "RNG Rehabilitation Center", description = "Dry streak tracking", position = 6, closedByDefault = true)
    String rng = "rng";

    @ConfigSection(name = "Printing Department", description = "Simulated test reports", position = 7, closedByDefault = true)
    String printing = "printing";


	@ConfigItem(
			keyName = "webhookUrl",
			name = "Discord Webhook URL",
			description = "Your private Discord webhook URL",
			secret = true,
			section = headquarters, position = 0
	)
	default String webhookUrl() {
		return "";
	}


	@ConfigItem(
			keyName = "testNotification",
			name = "Send Test Notification",
			description = "Toggle on to send a test message to Discord",
			section = printing, position = 0
	)
	default boolean testNotification() {
		return false;
	}

	@ConfigItem(
			keyName = "rareDrops",
			name = "Rare Drop Notifications",
			description = "Report rare drops to Discord",
			section = loot, position = 0
	)
	default boolean rareDrops() {
		return true;
	}

	@ConfigItem(
			keyName = "collectionLogs",
			name = "Collection Log Notifications",
			description = "Report new collection log slots",
			section = fame, position = 0
	)
	default boolean collectionLogs() {
		return true;
	}

	@ConfigItem(
			keyName = "combatAchievements",
			name = "Combat Achievements",
			description = "Report completed combat achievements",
			section = fame, position = 1
	)
	default boolean combatAchievements() {
		return true;
	}

	@ConfigItem(
			keyName = "bossMilestones",
			name = "Boss KC Milestones",
			description = "Report boss kill count milestones",
			section = bossing, position = 0
	)
	default boolean bossMilestones() {
		return true;
	}

	@ConfigItem(
			keyName = "pvmDeaths",
			name = "PvM Death Reports",
			description = "Report embarrassing PvM deaths",
			section = obituaries, position = 0
	)
	default boolean pvmDeaths() {
		return true;
	}

	@ConfigItem(
			keyName = "pvpDeaths",
			name = "PK Death Reports",
			description = "Report PvP deaths",
			section = obituaries, position = 1
	)
	default boolean pvpDeaths() {
		return true;
	}

	@ConfigItem(keyName = "includeOpponentNames", name = "Include Opponent Names",
			description = "Share observed opponent names in suspected PvP reports; attribution is unconfirmed",
			section = obituaries, position = 2)
	default boolean includeOpponentNames() { return false; }

	@ConfigItem(
			keyName = "kcMilestones",
			name = "KC Milestones",
			description = "Comma-separated boss kill count milestones",
			section = bossing, position = 1
	)
	default String kcMilestones() {
		return "1,10,25,50,100,250,500,1000";
	}

	@ConfigItem(
			keyName = "recurringMilestone",
			name = "Recurring KC Milestone",
			description = "Report every X kills. Set to 0 to disable.",
			section = bossing, position = 2
	)
	default int recurringMilestone() {
		return 500;
	}

	@ConfigItem(
			keyName = "useValueFilter",
			name = "Enable GP Value Filter",
			description = "Report drops above the minimum GP value",
			section = loot, position = 1
	)
	default boolean useValueFilter() {
		return true;
	}

	@ConfigItem(
			keyName = "minimumLootValue",
			name = "Minimum Loot Value",
			description = "Minimum total item stack value in GP",
			section = loot, position = 2
	)
	default int minimumLootValue() {
		return 1000000;
	}

	@ConfigItem(
			keyName = "itemWatchlist",
			name = "Item Watchlist",
			description = "Comma-separated item names to always report",
			section = loot, position = 3
	)
	default String itemWatchlist() {
		return "Twisted bow, Tumeken's shadow, Scythe of vitur";
	}

	@ConfigItem(
			keyName = "showItemImage",
			name = "Show Item Image",
			description = "Include an item icon in Discord reports",
			section = headquarters, position = 1
	)
	default boolean showItemImage() {
		return true;
	}


	@ConfigItem(
			keyName = "includeLootScreenshot",
			name = "Include In-Game Screenshots",
			description = "Share game screenshots with your Discord channel; may include chat and other player names",
			section = headquarters, position = 2
	)
	default boolean includeLootScreenshot() {
		return false;
	}

	@ConfigItem(
			keyName = "questCompletions",
			name = "Quest Completion Notifications",
			description = "Report completed quests to Discord",
			section = fame, position = 2
	)
	default boolean questCompletions() {
		return true;
	}

	@ConfigItem(keyName = "petNotifications", name = "Pet Notifications",
			description = "Report recognized new pet collection log slots", section = pets, position = 0)
	default boolean petNotifications() { return true; }

	@ConfigItem(keyName = "testPetNotification", name = "Send Test Pet Notification",
			description = "Send a clearly labeled simulated pet report", section = printing, position = 1)
	default boolean testPetNotification() { return false; }

	@ConfigItem(keyName = "clueNotifications", name = "Clue Casket Notifications",
			description = "Report valuable or watchlisted clue rewards using the existing GP filter", section = loot, position = 5)
	default boolean clueNotifications() { return true; }

	@ConfigItem(keyName = "coxNotifications", name = "Chambers of Xeric Notifications",
			description = "Report valuable or watchlisted personal Chambers of Xeric rewards", section = bossing, position = 3)
	default boolean coxNotifications() { return true; }

	@ConfigItem(keyName = "tobNotifications", name = "Theatre of Blood Notifications",
			description = "Report valuable or watchlisted personal Theatre of Blood rewards", section = bossing, position = 4)
	default boolean tobNotifications() { return true; }

	@ConfigItem(keyName = "toaNotifications", name = "Tombs of Amascut Notifications",
			description = "Report valuable or watchlisted personal Tombs of Amascut rewards", section = bossing, position = 5)
	default boolean toaNotifications() { return true; }

	@ConfigItem(keyName = "tfaNotifications", name = "The Fractured Archive Notifications",
			description = "Report valuable or watchlisted personal The Fractured Archive rewards", section = bossing, position = 6)
	default boolean tfaNotifications() { return true; }

	@ConfigItem(keyName = "otherRewardNotifications", name = "Other Reward Chest Notifications",
			description = "Report valuable or watchlisted chest and activity rewards", section = loot, position = 6)
	default boolean otherRewardNotifications() { return true; }

	@ConfigItem(keyName = "showDropRates", name = "Show Drop Rates",
			description = "Show known NPC drop rates in loot reports", section = loot, position = 4)
	default boolean showDropRates() { return true; }
    @ConfigItem(keyName = "personalBestNotifications", name = "Personal Best Notifications",
            description = "Report explicit new personal best completion messages", section = fame, position = 3)
    default boolean personalBestNotifications() { return true; }
    @ConfigItem(keyName = "dryStreakNotifications", name = "Dry Streak Notifications",
            description = "Track configured NPC/item pairs and report dry streak breaks", section = rng, position = 0)
    default boolean dryStreakNotifications() { return false; }

    @ConfigItem(keyName = "dryStreakTargets", name = "Dry Streak Targets",
            description = "Comma-separated NPC|Item pairs, e.g. Abyssal demon|Abyssal whip", section = rng, position = 1)
    default String dryStreakTargets() { return ""; }

    @ConfigItem(keyName = "dryStreakMultiplier", name = "Dry Streak Multiplier",
            description = "Minimum multiple of listed drop rate in missed kills before reporting", section = rng, position = 2)
    default int dryStreakMultiplier() { return 2; }
    enum HeadlineHumor { CLASSIC, UNFILTERED }

    @ConfigItem(keyName = "headlineHumor", name = "Headline Humor", description = "Choose classic headlines or profanity-filled headlines", section = headquarters, position = 3)
    default HeadlineHumor headlineHumor() { return HeadlineHumor.CLASSIC; }
    enum TestReportType { RARE_DROP, PVM_DEATH, PK_DEATH, PET, PERSONAL_BEST, COMBAT_ACHIEVEMENT, COLLECTION_LOG, BOSS_MILESTONE, CLUE_CASKET, CHAMBERS_OF_XERIC, THEATRE_OF_BLOOD, TOMBS_OF_AMASCUT, FRACTURED_ARCHIVE, REWARD_CHEST, QUEST, DRY_STREAK }
    @ConfigItem(keyName = "testReportType", name = "Notification Type", description = "Select a simulated report", section = printing, position = 2)
    default TestReportType testReportType() { return TestReportType.RARE_DROP; }
    @ConfigItem(keyName = "sendTestReport", name = "Send Test Report", description = "Send a labeled simulation without changing gameplay tracking", section = printing, position = 3)
    default boolean sendTestReport() { return false; }
    @ConfigItem(keyName = "diagnosticLogging", name = "Diagnostic Logging", description = "Show detailed loot, Wiki and death tracking logs", section = printing, position = 4)
    default boolean diagnosticLogging() { return false; }
}
