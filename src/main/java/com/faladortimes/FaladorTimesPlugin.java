
package com.faladortimes;

import com.google.inject.Provides;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import javax.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.events.ConfigChanged;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.HttpUrl;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import java.io.IOException;

import net.runelite.api.Client;
import net.runelite.api.ChatMessageType;
import net.runelite.api.events.ChatMessage;
import net.runelite.client.util.Text;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.HashSet;
import java.util.Set;

import net.runelite.client.game.ItemManager;
import net.runelite.client.game.ItemStack;
import net.runelite.client.events.NpcLootReceived;
import net.runelite.client.plugins.loottracker.LootReceived;
import java.util.concurrent.ThreadLocalRandom;
import java.util.Locale;
import java.util.Map;
import java.util.LinkedHashMap;

import net.runelite.client.ui.DrawManager;
import net.runelite.api.GameState;
import net.runelite.api.Player;
import net.runelite.api.InventoryID;
import net.runelite.api.Item;
import net.runelite.api.ItemContainer;
import net.runelite.api.events.ActorDeath;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.api.Skill;
import net.runelite.api.coords.WorldPoint;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import javax.imageio.ImageIO;
import okhttp3.MultipartBody;
import java.util.concurrent.ScheduledExecutorService;

@Slf4j
@PluginDescriptor(
		name = "The Falador Times",
		description = "Reporting the achievements and questionable decisions of Gielinor.",
		tags = {"discord", "loot", "collection", "boss", "death"}
)
public class FaladorTimesPlugin extends Plugin
{
    private static final String[] LOOT_RAW = {
        "JAGEX FINALLY GIVES A SHIT!",
        "LOCAL LUCKY BASTARD STRIKES GOLD!",
        "CLAN CHAT LOSES ITS SHIT!"
    };
    private static final String[] DEATH_RAW = {
        "LOCAL DIPSHIT FORGETS TO EAT!",
        "BOSS BEATS THE SHIT OUT OF LOCAL HERO!",
        "WHAT A FUCKING SKILL ISSUE!"
    };
    private static final String[] PK_RAW = {
        "LOCAL BASTARD GETS SENT TO LUMBRIDGE!",
        "WILDERNESS VACATION GOES TO SHIT!",
        "PKER MAKES OFF WITH THE GOOD SHIT!"
    };
    private static final String[] PET_RAW = {
        "LUCKY BASTARD GETS A PET!",
        "TINY LITTLE SHIT FINDS A HOME!",
        "CLAN CHAT IS SALTY AS HELL!"
    };
    private static final String[] PB_RAW = {
        "LOCAL HERO FINALLY GETS THEIR SHIT TOGETHER!",
        "BOSS GETS ABSOLUTELY WRECKED!",
        "THAT WAS FAST AS HELL!"
    };
    private static final String[] QUEST_RAW = {
        "LOCAL HERO FINISHES THE DAMN QUEST!",
        "NPC FINALLY SHUTS THE HELL UP!",
        "QUEST HELPER DID THE HEAVY SHIT!"
    };
    private static final String[] CLUE_RAW = {
        "LOCAL DIGGER FINDS THE GOOD SHIT!",
        "LUCKY BASTARD OPENS A CASKET!",
        "CLUE FINALLY PAYS THE DAMN BILLS!"
    };
    private static final String[] CHEST_RAW = {
        "CHEST FINALLY GIVES A SHIT!",
        "LOCAL HERO LOOTS THE DAMN VAULT!",
        "THAT CHEST WAS WORTH A SHIT!"
    };
    private static final String[] DRY_RAW = {
        "ABOUT FUCKING TIME!",
        "DRY STREAK CAN FINALLY PISS OFF!",
        "JAGEX FINALLY TURNS THE DAMN DROP ON!"
    };
    private static final String[] COLLECTION_HEADLINES = {
        "COLLECTION BOOK GAINS A PAGE!",
        "LOCAL COMPLETIONIST MAKES PROGRESS!",
        "ANOTHER SLOT BITES THE DUST!",
        "ARCHIVIST APPROVES NEW ENTRY!",
        "COLLECTOR FINDS MISSING PIECE!"
    };
    private static final String[] COLLECTION_RAW = {
        "ANOTHER DAMN SLOT FILLED!",
        "LOCAL COLLECTOR GETS THE GOOD SHIT!",
        "COLLECTION LOG FINALLY COOPERATES!"
    };
    private static final String[] COMBAT_HEADLINES = {
        "LOCAL HERO PASSES COMBAT EXAM!",
        "BOSS FAILS TO STOP ACHIEVEMENT!",
        "COMBAT RECORD BOOK UPDATED!",
        "GIELINOR WITNESSES ACTUAL SKILL!",
        "LOCAL HERO EARNS BRAGGING RIGHTS!"
    };
    private static final String[] COMBAT_RAW = {
        "LOCAL HERO ACTUALLY KNOWS THEIR SHIT!",
        "BOSS GETS SCHOOLED AS HELL!",
        "COMBAT TASK FINALLY GETS ITS ASS KICKED!"
    };
    private static final String[] KC_HEADLINES = {
        "LOCAL HERO REACHES ANOTHER MILESTONE!",
        "BOSS FILES REPEAT CUSTOMER COMPLAINT!",
        "KILL COUNTER NEEDS A BREAK!",
        "GRIND MAKES FRONT PAGE!",
        "LOCAL HERO REFUSES RETIREMENT!"
    };
    private static final String[] KC_RAW = {
        "LOCAL HERO STILL KILLING THE SAME DAMN BOSS!",
        "GRASS REMAINS UNTOUCHED AS HELL!",
        "THAT IS A SHITLOAD OF KILLS!"
    };
    private static final String[] COX_RAW = {
        "OLM FINALLY PAYS THE DAMN BILL!",
        "RAID TEAM GETS THE GOOD SHIT!",
        "LUCKY BASTARD LEAVES WITH LOOT!"
    };
    private static final String[] TOB_RAW = {
        "VERZIK FINALLY PAYS THE DAMN BILL!",
        "RAID TEAM GETS THE GOOD SHIT!",
        "LUCKY BASTARD LEAVES WITH LOOT!"
    };
    private static final String[] TOA_RAW = {
        "WARDENS FINALLY PAYS THE DAMN BILL!",
        "RAID TEAM GETS THE GOOD SHIT!",
        "LUCKY BASTARD LEAVES WITH LOOT!"
    };
    private static final String[] TFA_RAW = {
        "ARCHIVE FINALLY PAYS THE DAMN BILL!",
        "RAID TEAM GETS THE GOOD SHIT!",
        "LUCKY BASTARD LEAVES WITH LOOT!"
    };
    private String pickHeadline(String[] classic) {
        String[] pool = classic;
        if (config.headlineHumor() == FaladorTimesConfig.HeadlineHumor.UNFILTERED) {
            if (classic == LOOT_HEADLINES) pool = LOOT_RAW;
            else if (classic == DEATH_HEADLINES) pool = DEATH_RAW;
            else if (classic == PK_HEADLINES) pool = PK_RAW;
            else if (classic == PET_HEADLINES) pool = PET_RAW;
            else if (classic == PB_HEADLINES) pool = PB_RAW;
            else if (classic == QUEST_HEADLINES) pool = QUEST_RAW;
            else if (classic == CLUE_HEADLINES) pool = CLUE_RAW;
            else if (classic == CHEST_HEADLINES) pool = CHEST_RAW;
            else if (classic == DRY_HEADLINES) pool = DRY_RAW;
            else if (classic == COLLECTION_HEADLINES) pool = COLLECTION_RAW;
            else if (classic == COMBAT_HEADLINES) pool = COMBAT_RAW;
            else if (classic == KC_HEADLINES) pool = KC_RAW;
            else if (classic == COX_HEADLINES) pool = COX_RAW;
            else if (classic == TOB_HEADLINES) pool = TOB_RAW;
            else if (classic == TOA_HEADLINES) pool = TOA_RAW;
            else if (classic == TFA_HEADLINES) pool = TFA_RAW;
        }
        return pool[ThreadLocalRandom.current().nextInt(pool.length)];
    }

	@Inject
	private FaladorTimesConfig config;

	@Inject
	private ConfigManager configManager;

	@Inject
	private OkHttpClient httpClient;

	@Inject
	private Gson gson;

	@Inject
	private Client client;

	@Inject
	private ClientThread clientThread;

	@Inject
	private ItemManager itemManager;

	@Inject
	private DrawManager drawManager;

	@Inject
	private ScheduledExecutorService executor;

	private static final String[] LOOT_HEADLINES = {
        "LOCAL ADVENTURER STRIKES GOLD!",
        "RNG GODS FINALLY SHOW MERCY!",
        "GIELINOR ECONOMY IN SHAMBLES!",
        "LOCAL GAMBLER FINALLY BREAKS EVEN!",
        "BANK VALUE REACHES DANGEROUS LEVELS!",
        "ADVENTURER ACCUSED OF HAVING RIGGED RNG!",
        "MOM GET THE CAMERA!",
        "LOCAL SPOON DISCOVERED IN GIELINOR!",
        "CLAN MEMBERS REPORTEDLY IN SHAMBLES!",
        "RARE DROP CAUSES MASSIVE OUTBREAK OF JEALOUSY!",
        "IRONMAN FINALLY ALLOWED TO LEAVE!",
        "BREAKING NEWS: THE GRIND ACTUALLY PAID OFF!",
        "DROP TABLE FINALLY PAYS RENT!",
        "LOCAL BANKER WITNESSES A MIRACLE!",
        "RNG AUDIT ORDERED!",
        "LOOT GOBLIN STRIKES AGAIN!",
        "LOCAL HERO FINDS THE GOOD STUFF!"
    };


	private boolean deathReported;
	private final Map<String, Integer> recentOpponents = new LinkedHashMap<>();
	private final Map<String, Integer> recentIncoming = new LinkedHashMap<>();
	private long carriedValue = -1;
	private Map<Integer, Long> carriedItems;
	private PendingDeath pendingDeath;
	private static final class PendingDeath
	{
		String title, description, player;
		int world, tick, stableTicks;
		WorldPoint deathLocation;
		Map<Integer, Long> before, lastAfter;
		final java.util.concurrent.CompletableFuture<byte[]> screenshot = new java.util.concurrent.CompletableFuture<>();
	}
	private int snapshotTick = -1;
	private String snapshotPlayer;
	private int trackedWorld = -1;
	private static final int OPPONENT_WINDOW = 5;
	private static final String[] PK_HEADLINES = {
        "LOCAL ADVENTURER MAKES INVOLUNTARY DONATION!",
        "WILDERNESS TAX COLLECTOR STRIKES AGAIN!",
        "LOCAL PLAYER BECOMES SOMEONE ELSE'S LOOT TAB!",
        "AGGRESSIVE WEALTH REDISTRIBUTION UNDER INVESTIGATION!",
        "BANK VALUE RELOCATION SUSPECTED!",
        "LOCAL HERO FAILS WILDERNESS SAFETY INSPECTION!",
        "EMERGENCY TELEPORT PLAN UNDER REVIEW!",
        "GIELINOR POLICE OPEN A CASE!",
        "LOCAL ADVENTURER REGRETS LEAVING THE BANK!",
        "WILDERNESS TOURISM SUFFERS ANOTHER SETBACK!",
        "LOCAL HERO EXPERIENCES HOSTILE CUSTOMER SERVICE!",
        "ESCAPE PLAN RECEIVES ONE STAR!",
        "LOCAL ADVENTURER REQUESTS A REFUND!",
        "WILDERNESS VACATION ENDS EARLY!",
        "RISK MANAGEMENT DEPARTMENT IN SHAMBLES!",
        "LOCAL HERO TAKES THE SCENIC ROUTE TO RESPAWN!",
        "BREAKING NEWS: DIPLOMACY FAILS!",
        "LOCAL ADVENTURER LOSES HOME FIELD ADVANTAGE!",
        "WILDERNESS INSURANCE CLAIM PENDING!",
        "LOCAL HERO FAILS THE VIBE CHECK!",
        "GIELINOR REPORTS ANOTHER QUESTIONABLE DECISION!",
        "LOCAL ADVENTURER DISCOVERS CONSEQUENCES!",
        "EMERGENCY BANK VISIT EXPECTED!",
        "LOCAL HERO HAS A VERY BAD DAY!",
        "WILDERNESS HOSPITALITY QUESTIONED!",
        "LOCAL ADVENTURER RECONSIDERS CAREER CHOICES!",
        "RESPAWN OFFICE EXPECTS ANOTHER VISITOR!",
        "LOCAL HERO FAILS NEGOTIATIONS!",
        "WILDERNESS FIELD TRIP GOES WRONG!",
        "LOCAL ADVENTURER FILES A COMPLAINT!",
        "ESCAPE ROUTE FOUND TO BE OPTIONAL!",
        "LOCAL HERO LEARNS AN EXPENSIVE LESSON!",
        "GIELINOR DETECTIVES REQUEST WITNESSES!",
        "LOCAL ADVENTURER CANCELS OUTDOOR PLANS!",
        "WILDERNESS INCIDENT MAKES FRONT PAGE!",
        "WILDERNESS TAX BILL PAID!",
        "LOCAL HERO BECOMES A LOOT PINATA!",
        "UNPLANNED BANK TRANSFER CONFIRMED!",
        "ESCAPE PLAN FAILS INSPECTION!",
        "PKER THANKS GENEROUS DONOR!"
    };
	private static final String[] DEATH_HEADLINES = {
        "LOCAL ADVENTURER LOSES FIGHT AGAINST BASIC GAME MECHANICS!",
        "DEATH CONFIRMS ANOTHER REPEAT CUSTOMER!",
        "PRAYER POINTS ARE NOT JUST DECORATIVE!",
        "LOCAL ADVENTURER SENT TO LUMBRIDGE FOR FURTHER EDUCATION!",
        "GIELINOR MAN ATTEMPTS TO OUT-DPS HIS OWN STUPIDITY!",
        "GRAVESTONE INDUSTRY REPORTS RECORD PROFITS!",
        "CORONER RULES CAUSE OF DEATH AS SKILL ISSUE!",
        "LOCAL HERO BECOMES LOCAL STATISTIC!",
        "BREAKING NEWS: FLOOR WINS AGAIN!",
        "BANK PREPARES FOR EMERGENCY FOOD WITHDRAWAL!",
        "DEATH REQUESTS A LOYALTY PROGRAM!",
        "LOCAL ADVENTURER DISCOVERS ZERO HITPOINTS!",
        "GIELINOR MOURNS THE LOSS OF COMPETENCE!",
        "RESPAWN POINT REPORTS INCREASED TRAFFIC!",
        "LOCAL LEGEND TEMPORARILY OUT OF SERVICE!",
        "HEALTH BAR FILES FOR BANKRUPTCY!",
        "ADVENTURER FAILS UNSCHEDULED SURVIVAL EXAM!",
        "GRAVESTONE GETS ANOTHER FIVE STAR REVIEW!",
        "LOCAL HERO TAKES AN INVOLUNTARY BREAK!",
        "DEATH CLAIMS ANOTHER SATISFIED CUSTOMER!",
        "COMBAT GUIDE FOUND UNREAD!",
        "LOCAL ADVENTURER UNLOCKS THE FLOOR!",
        "HITPOINTS DECLARE INDEPENDENCE!",
        "GIELINOR REPORTS CRITICAL SHORTAGE OF SKILL!",
        "LOCAL HERO EXPERIENCES TECHNICAL DIFFICULTIES!",
        "ADVENTURER PROMOTED TO SPECTATOR!",
        "LOCAL LEGEND BECOMES BREAKING NEWS!",
        "SURVIVAL STRATEGY UNDER INVESTIGATION!",
        "DEATH OFFICE EXTENDS BUSINESS HOURS!",
        "LOCAL ADVENTURER FORGETS TO REMAIN ALIVE!",
        "HEALTH BAR REDUCED TO A SUGGESTION!",
        "GIELINOR HERO REQUESTS A DO-OVER!",
        "LOCAL ADVENTURER LOSES ARGUMENT WITH REALITY!",
        "GRAVESTONE SALESMAN CELEBRATES!",
        "ANOTHER PERFECTLY AVOIDABLE HEADLINE!",
        "FLOOR REMAINS UNDEFEATED!",
        "FOOD FOUND UNUSED!",
        "GRAVESTONE RECEIVES ANOTHER CUSTOMER!",
        "LOCAL HERO FAILS BASIC SURVIVAL!",
        "RESPAWN OFFICE OPENS EARLY!"
    };


	private static final Set<String> PET_NAMES = new HashSet<>(java.util.Arrays.asList(
		"abyssal orphan",
		"abyssal protector",
		"baby mole",
		"callisto cub",
		"chompy chick",
		"herbi",
		"heron",
		"hellpuppy",
		"ikkle hydra",
		"jal-nib-rek",
		"kalphite princess",
		"lil' creator",
		"lil' zik",
		"little nightmare",
		"muphin",
		"nexling",
		"noon",
		"olmlet",
		"pet chaos elemental",
		"pet dagannoth prime",
		"pet dagannoth rex",
		"pet dagannoth supreme",
		"pet dark core",
		"pet general graardor",
		"pet k'ril tsutsaroth",
		"pet kraken",
		"pet kree'arra",
		"pet penance queen",
		"pet smoke devil",
		"pet snakeling",
		"pet zilyana",
		"prince black dragon",
		"quetzin",
		"rift guardian",
		"rock golem",
		"rocky",
		"scorpia's offspring",
		"skotos",
		"smol heredit",
		"smolcano",
		"sraracha",
		"tangleroot",
		"tiny tempor",
		"tumeken's guardian",
		"tzrek-jad",
		"tzrek-zuk",
		"venenatis spiderling",
		"vet'ion jr.",
		"vorki",
		"youngllef",
		"beaver",
		"bloodhound",
		"butch",
		"scurry",
		"baron",
		"wisp",
		"lil'viathan",
		"moxi",
		"huberte",
		"bran",
		"yami",
		"phoenix",
		"baby chinchompa",
		"giant squirrel"));
	private static final String[] PET_HEADLINES = {
        "LOCAL ADVENTURER FINALLY FINDS A COMPANION!",
        "RNG GODS APPROVE ADOPTION APPLICATION!",
        "GIELINOR PET SHELTER REPORTS SUCCESS!",
        "LOCAL SPOON ACQUIRES A SIDEKICK!",
        "BOSS FINALLY AGREES TO COME HOME!",
        "ADVENTURER GAINS ONE WHOLE FRIEND!",
        "BREAKING NEWS: TINY MENACE UNLOCKED!",
        "LOCAL HERO BECOMES A PET PARENT!",
        "BANK SPACE SACRIFICED FOR CUTENESS!",
        "CLAN CHAT ERUPTS IN JEALOUSY!",
        "LOCAL GRINDER FINALLY SEES RESULTS!",
        "GIELINOR WELCOMES A NEW LITTLE LEGEND!",
        "PET ROCK FACES STIFF COMPETITION!",
        "ADVENTURER PROMOTED TO BABYSITTER!",
        "RNG INVESTIGATION LAUNCHED!",
        "LOCAL HERO ADOPTS QUESTIONABLE CREATURE!",
        "TINY FOLLOWER MAKES BIG HEADLINES!",
        "GIELINOR REPORTS EXTREME LEVELS OF SPOON!",
        "BOSS CHILD SUPPORT CLAIM FILED!",
        "LOCAL ADVENTURER NO LONGER TRAVELS ALONE!",
        "NEW SIDEKICK REFUSES TO PAY RENT!",
        "PET INSURANCE PREMIUMS SKYROCKET!",
        "LOCAL HERO UNLOCKS EMOTIONAL SUPPORT MOB!",
        "ADVENTURER CELEBRATES WITH UNNECESSARY FLEXING!",
        "GIELINOR ZOO LOSES ANOTHER RESIDENT!",
        "TINY BEAST STEALS THE SPOTLIGHT!",
        "LOCAL GRINDER RECEIVES COMPENSATION!",
        "RNG GODS CAUGHT PLAYING FAVORITES!",
        "ADVENTURER ACQUIRES A PROFESSIONAL FOLLOWER!",
        "LOCAL HERO FINALLY GETS A PLUS ONE!",
        "PET COLLECTION GROWS AGAIN!",
        "SMALL CREATURE CAUSES MASSIVE CELEBRATION!",
        "GIELINOR WITNESSES A MIRACLE!",
        "LOCAL ADVENTURER NOW HAS RESPONSIBILITIES!",
        "BREAKING NEWS: THE PET GRIND PAID OFF!",
        "TINY LEGEND JOINS THE TEAM!",
        "LOCAL HERO ADOPTS A MENACE!",
        "PET SHELTER CELEBRATES!",
        "NEW FOLLOWER DEMANDS SNACKS!",
        "BOSS LOSES CUSTODY!"
    };

	private final Map<String, Integer> recentPetReports = new LinkedHashMap<>();
	private final Map<String, Integer> petItemIds = new LinkedHashMap<>();
	private final Map<String, Integer> recentBossCounts = new LinkedHashMap<>();
	private final Map<String, Integer> recentBossTicks = new LinkedHashMap<>();
	private static final Map<String, String> PET_BOSSES = Map.ofEntries(
			Map.entry("vorki", "Vorkath"), Map.entry("baby mole", "Giant Mole"),
			Map.entry("hellpuppy", "Cerberus"), Map.entry("ikkle hydra", "Alchemical Hydra"),
			Map.entry("pet kraken", "Kraken"), Map.entry("pet snakeling", "Zulrah"),
			Map.entry("prince black dragon", "King Black Dragon"), Map.entry("skotos", "Skotizo"),
			Map.entry("pet smoke devil", "Thermonuclear Smoke Devil"), Map.entry("nexling", "Nex"),
			Map.entry("baron", "Duke Sucellus"), Map.entry("wisp", "The Whisperer"),
			Map.entry("butch", "Vardorvis"), Map.entry("lil'viathan", "The Leviathan"));
	private static final Map<String, Skill> PET_SKILLS = Map.of(
			"beaver", Skill.WOODCUTTING, "heron", Skill.FISHING, "rock golem", Skill.MINING,
			"rocky", Skill.THIEVING, "tangleroot", Skill.FARMING, "rift guardian", Skill.RUNECRAFT,
			"baby chinchompa", Skill.HUNTER, "giant squirrel", Skill.AGILITY, "phoenix", Skill.FIREMAKING);
	private static final int[] PET_ICON_CANDIDATES = {21992, 12643, 12644, 12645, 12646, 12647,
			12648, 12649, 12650, 12651, 12652, 12653, 12654, 12655, 12656, 12657, 12658,
			12659, 12660, 12661, 12662, 12663, 12664, 12665, 12666, 13225, 13320, 13321,
			13322, 13323, 13324, 20659, 20661, 20663, 20665, 20667, 20851, 21291, 21509,
			21748, 22473, 22746, 23044, 23760, 24491, 25348, 26348};

	private String petIcon(String pet)
	{
		if (!config.showItemImage()) return null;
		String key = pet.toLowerCase(Locale.ROOT);
		Integer id = key.equals("vorki") ? Integer.valueOf(21992) : petItemIds.get(key);
		if (id == null)
		{
			for (int candidate : PET_ICON_CANDIDATES)
			{
				try
				{
					String name = itemManager.getItemComposition(candidate).getName();
					if (pet.equalsIgnoreCase(name)) { id = candidate; break; }
				}
				catch (RuntimeException e) { log.debug("Pet icon lookup failed for {}", candidate, e); }
			}
		}
		return id == null ? null : "https://static.runelite.net/cache/item/icon/" + id + ".png";
	}

	private void handlePetCollection(String pet, boolean test)
	{
		if (!PET_NAMES.contains(pet.toLowerCase(Locale.ROOT))) return;
		if (test || config.petNotifications()) reportPet(pet, test);
	}

	private void reportPet(String pet, boolean test)
	{
		String player = getPlayerName();
		String normalized = pet.toLowerCase(Locale.ROOT);
		String key = player + ":pet:" + normalized;
		int tick = client.getTickCount();
		Integer previous = recentPetReports.get(key);
		if (!test && previous != null && tick >= previous && tick - previous <= 10) return;
		if (!test) recentPetReports.put(key, tick);
		String title = pickHeadline(PET_HEADLINES);
		String description = (test ? "**SIMULATED TEST — not a real drop**\n\n" : "")
				+ "**" + player + "** has received a new pet!\n\n**Pet:** " + pet;
		String boss = PET_BOSSES.get(normalized);
		if (boss != null)
		{
			description += "\n**Boss:** " + boss;
			String bossKey = player + ":" + boss.toLowerCase(Locale.ROOT);
			Integer kc = recentBossCounts.get(bossKey), kcTick = recentBossTicks.get(bossKey);
			if (!test && kc != null && kcTick != null && tick >= kcTick && tick - kcTick <= 2)
				description += "\n**Recent reported KC:** " + String.format("%,d", kc);
		}
		Skill skill = PET_SKILLS.get(normalized);
		if (skill != null)
		{
			description += "\n**Skill:** " + skill.name().charAt(0) + skill.name().substring(1).toLowerCase(Locale.ROOT);
			if (!test && client.getGameState() == GameState.LOGGED_IN)
				description += "\n**Skill level:** " + client.getRealSkillLevel(skill);
		}
		description += "\n\nAuthorities confirm the adventurer now has at least one friend.";
		sendLootWithScreenshot(title, description, 0xE91E63, petIcon(pet));
	}

	private final Set<String> reportedEvents = new HashSet<>();

	private static final Pattern COLLECTION_LOG =
			Pattern.compile(
					"New item added to your collection log:\\s*(.+)",
					Pattern.CASE_INSENSITIVE
			);

	private static final Pattern COMBAT_TASK =
			Pattern.compile(
					"Congratulations, you've completed an? (.+?) combat task:\\s*(.+)",
					Pattern.CASE_INSENSITIVE
			);

	private static final Pattern BOSS_KC =
			Pattern.compile(
					"Your (.+?) kill count is:\\s*([\\d,]+)\\.*",
					Pattern.CASE_INSENSITIVE
			);

	private static final Pattern QUEST_COMPLETION =
			Pattern.compile(
					"Congratulations[!.]?\\s*You(?:'ve| have) completed\\s+(?:the\\s+quest\\s+)?(.+?)[!.]?$",
					Pattern.CASE_INSENSITIVE
			);

	private static final String[] QUEST_HEADLINES = {
        "LOCAL ADVENTURER FINALLY READS THE QUEST GUIDE!",
        "GIELINOR'S PROBLEMS SOLVED BY SPACEBAR!",
        "LOCAL HERO COMPLETES ANOTHER UNPAID INTERNSHIP!",
        "ADVENTURER SUCCESSFULLY FOLLOWS INSTRUCTIONS!",
        "QUEST COMPLETE: NPC FINALLY STOPS TALKING!",
        "LOCAL ADVENTURER UNLOCKS MORE CHORES!",
        "QUEST HELPER DESERVES A PAY RAISE!",
        "BREAKING NEWS: THE SPACEBAR SURVIVED!",
        "QUEST GUIDE SURVIVES ANOTHER DAY!",
        "NPC FINALLY STOPS TALKING!",
        "LOCAL HERO COMPLETES THE PAPERWORK!",
        "GIELINOR CELEBRATES ANOTHER HERO!",
        "SPACEBAR EARNS A MEDAL!"
    };

	private volatile boolean active;
	private volatile long generation;
	private boolean current(long token) { return active && generation == token; }

	@Override
	protected void startUp()
	{
        generation++;
        active = true;
        resetLootReports();
        reportedEvents.clear();
        recentPbReports.clear();
        wikiPages.clear();
        pendingDeath = null;
		deathReported = false;
		clearForensics();
		log.info("The Falador Times is now in circulation!");
	}

	@Override
	protected void shutDown()
	{
		active = false;
        generation++;
        pendingDeath = null;
        clearForensics();
        resetLootReports();
        reportedEvents.clear();
        recentPbReports.clear();
        wikiPages.clear();
        log.info("The Falador Times has stopped printing.");
	}

	@Subscribe
	public void onConfigChanged(ConfigChanged event)
	{
		if (!active || !"faladortimes".equals(event.getGroup()))
		{
			return;
		}

        final long token = generation;
        if ("sendTestReport".equals(event.getKey()) && "true".equals(event.getNewValue())) {
            FaladorTimesConfig.TestReportType type = config.testReportType();
            configManager.setConfiguration("faladortimes", "sendTestReport", false);
            clientThread.invokeLater(() -> {
                if (!current(token)) return;
                try { sendSimulatedReport(type); }
                catch (RuntimeException e) { log.error("Simulated report failed", e); }
            });
            return;
        }

		if ("testPetNotification".equals(event.getKey()) && "true".equals(event.getNewValue()))
		{
			configManager.setConfiguration("faladortimes", "testPetNotification", false);
			clientThread.invokeLater(() -> {
                if (!current(token)) return;
				try
				{
					log.info("Pet test: starting simulated Vorki report");
					handlePetCollection("Vorki", true);
					log.info("Pet test: report requested");
				}
				catch (RuntimeException e) { log.error("Pet test: report failed", e); }
			});
			return;
		}

		if ("testNotification".equals(event.getKey())
				&& "true".equals(event.getNewValue()))
		{
			sendDiscordNotification(
					"BREAKING NEWS!",
					"The Falador Times is officially in circulation!\n\n"
							+ "Reporting achievements, rare drops, and "
							+ "questionable decisions since 2007.",
					0xD4AF37
			);

			configManager.setConfiguration(
					"faladortimes",
					"testNotification",
					false
			);
		}
	}



    // Simulations deliberately bypass all event handlers and persistent counters.
    private void sendSimulatedReport(FaladorTimesConfig.TestReportType type) {
        String[] headlines;
        int color, icon;
        String details;
        switch (type) {
            case RARE_DROP: headlines = LOOT_HEADLINES; color = 0x2ECC71; icon = 4151; details = "**Item:** Abyssal whip\n**Quantity:** 1\n**Source:** Abyssal demon\n**Estimated Value:** 1,500,000 GP (sample)\n**Drop Rate:** 1/512 (sample)"; break;
            case PVM_DEATH: headlines = DEATH_HEADLINES; color = 0xE74C3C; icon = 0; details = "**World:** 304\n**Cause:** Unconfirmed"; break;
            case PK_DEATH: headlines = PK_HEADLINES; color = 0xE74C3C; icon = 0; details = "**World:** 304\n**Killer:** Sample opponent\n**Estimated GP lost:** 250,000 GP"; break;
            case PET: headlines = PET_HEADLINES; color = 0xE91E63; icon = 21992; details = "**Pet:** Vorki\n**Boss:** Vorkath"; break;
            case PERSONAL_BEST: headlines = PB_HEADLINES; color = 0xD4AF36; icon = 0; details = "**Source:** Vorkath\n**New Record:** 1:28"; break;
            case COMBAT_ACHIEVEMENT: headlines = COMBAT_HEADLINES; color = 0xF1C40F; icon = 0; details = "**Difficulty:** Elite\n**Task:** Example combat task"; break;
            case COLLECTION_LOG: headlines = COLLECTION_HEADLINES; color = 0x9B59B6; icon = 4151; details = "**Item:** Abyssal whip"; break;
            case BOSS_MILESTONE: headlines = KC_HEADLINES; color = 0x3498DB; icon = 0; details = "**Boss:** Vorkath\n**Kill Count:** 500"; break;
            case CLUE_CASKET: headlines = CLUE_HEADLINES; color = 0x2980B9; icon = 0; details = "**Source:** Hard clue\n**Estimated total:** 2,000,000 GP (sample)"; break;
            case CHAMBERS_OF_XERIC: headlines = COX_HEADLINES; color = 0x8E44AD; icon = 20997; details = "**Source:** Chambers of Xeric\n**Rewards:** Twisted bow"; break;
            case THEATRE_OF_BLOOD: headlines = TOB_HEADLINES; color = 0x8E44AD; icon = 22325; details = "**Source:** Theatre of Blood\n**Rewards:** Scythe of vitur"; break;
            case TOMBS_OF_AMASCUT: headlines = TOA_HEADLINES; color = 0x8E44AD; icon = 27277; details = "**Source:** Tombs of Amascut\n**Rewards:** Tumeken's shadow"; break;
            case FRACTURED_ARCHIVE: headlines = TFA_HEADLINES; color = 0x8E44AD; icon = 0; details = "**Source:** The Fractured Archive\n**Rewards:** Example reward"; break;
            case REWARD_CHEST: headlines = CHEST_HEADLINES; color = 0xB7950B; icon = 0; details = "**Source:** Barrows\n**Estimated total:** 1,000,000 GP (sample)"; break;
            case QUEST: headlines = QUEST_HEADLINES; color = 0x1ABC9C; icon = 0; details = "**Quest:** Dragon Slayer I"; break;
            case DRY_STREAK: headlines = DRY_HEADLINES; color = 0xE67E22; icon = 4151; details = "**Source:** Abyssal demon\n**Item:** Abyssal whip\n**Tracked kills without drop:** 1,487\n**Tracked dry streak:** 2.90x rate"; break;
            default: return;
        }
        String description = "**SIMULATED TEST — not a real event**\n\n**Player:** " + getPlayerName() + "\n" + details;
        String image = config.showItemImage() && icon > 0 ? "https://static.runelite.net/cache/item/icon/" + icon + ".png" : null;
        sendLootWithScreenshot(pickHeadline(headlines), description, color, image);
    }

	private void sendDiscordNotification(
			String title,
			String description,
			int color)
	{
		sendLootWithScreenshot(
				title,
				description,
				color,
				null
		);
	}


	private void sendDiscordNotification(
			String title,
			String description,
			int color,
			String imageUrl)
	{
		sendDiscordNotification(
				title, description, color, imageUrl, null
		);
	}

	// Presentation only: distinct existing report colors identify newspaper departments.
	private static String newspaperDepartment(int color)
	{
		switch (color)
		{
			case 0x2ECC71: return "Loot & Economy";
			case 0xD4AF36: return "Hall of Fame";
			case 0xF1C40F: return "Combat Division";
			case 0x9B59B6: return "Collection Archives";
			case 0x3498DB: return "Bossing Chronicles";
			case 0x8E44AD: return "Raid Reports";
			case 0xE91E63: return "Adoption Agency";
			case 0xE74C3C: return "Obituaries";
			case 0xE67E22: return "RNG Rehabilitation";
			case 0x1ABC9C: return "Adventure Chronicles";
			case 0x2980B9: return "Treasure Trails";
			case 0xB7950B: return "Treasury Reports";
			default: return "Printing Department";
		}
	}

	private void sendDiscordNotification(
			String title,
			String description,
			int color,
			String imageUrl,
			byte[] screenshot)
	{


		if (!active) return;
        String configuredWebhook = config.webhookUrl();
		String webhook = configuredWebhook == null ? "" : configuredWebhook.trim();

		if (webhook.isEmpty())
		{
			log.warn("No Discord webhook configured.");
			return;
		}

		HttpUrl url = HttpUrl.parse(webhook);

		if (url == null
				|| !"https".equals(url.scheme())
				|| !"discord.com".equals(url.host())
				|| !url.encodedPath().startsWith("/api/webhooks/"))
		{
			log.warn("Invalid Discord webhook URL.");
			return;
		}

		JsonObject embed = new JsonObject();
		embed.addProperty("title", title);
		embed.addProperty("description", description);
		embed.addProperty("color", color);
        String department = newspaperDepartment(color);
        JsonObject author = new JsonObject();
        author.addProperty("name", "THE FALADOR TIMES  •  " + department.toUpperCase(Locale.ROOT));
        embed.add("author", author);
        embed.addProperty("timestamp", java.time.Instant.now().toString());

		if (screenshot != null)
		{
			JsonObject screenshotImage = new JsonObject();

			screenshotImage.addProperty(
					"url",
					"attachment://loot-screenshot.png"
			);

			embed.add("image", screenshotImage);
		}

		if (imageUrl != null && !imageUrl.isEmpty())
		{
			JsonObject thumbnail = new JsonObject();
			thumbnail.addProperty("url", imageUrl);
			embed.add("thumbnail", thumbnail);
		}

		JsonObject footer = new JsonObject();
		footer.addProperty(
				"text",
				"Your achievements. Your failures. Everyone's business. | Est. 2007"
		);

		embed.add("footer", footer);

		JsonArray embeds = new JsonArray();
		embeds.add(embed);

		JsonObject payload = new JsonObject();
		payload.addProperty("username", "The Falador Times");
		payload.add("embeds", embeds);

		JsonObject mentions = new JsonObject();
		mentions.add("parse", new JsonArray());
		payload.add("allowed_mentions", mentions);


		RequestBody body;

		if (screenshot != null)
		{
			JsonObject attachment = new JsonObject();
			attachment.addProperty("id", 0);
			attachment.addProperty(
					"filename", "loot-screenshot.png"
			);

			JsonArray attachments = new JsonArray();
			attachments.add(attachment);
			payload.add("attachments", attachments);

			body = new MultipartBody.Builder()
					.setType(MultipartBody.FORM)
					.addFormDataPart(
							"payload_json",
							gson.toJson(payload)
					)
					.addFormDataPart(
							"files[0]",
							"loot-screenshot.png",
							RequestBody.create(
									MediaType.parse("image/png"),
									screenshot
							)
					)
					.build();
		}
		else
		{
			body = RequestBody.create(
					MediaType.parse("application/json"),
					gson.toJson(payload)
			);
		}


		Request request = new Request.Builder()
				.url(url)
				.post(body)
				.build();

		if (!active) return;
        httpClient.newCall(request).enqueue(new Callback()
		{
			@Override
			public void onFailure(Call call, IOException e)
			{
				log.warn("Discord notification failed.");
			}

			@Override
			public void onResponse(Call call, Response response)
			{
				try (Response result = response)
				{
					if (result.isSuccessful())
					{
						if (config.diagnosticLogging()) log.info("Discord notification delivered!");
					}
					else
					{
						log.warn(
								"Discord returned HTTP {}",
								result.code()
						);
					}
				}
			}
		});
	}

	@Provides
	FaladorTimesConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(FaladorTimesConfig.class);
	}

    private static final Pattern PB_MESSAGE = Pattern.compile(
        "(?i)^(?:Your )?(.+?) (?:kill|fight|completion|challenge|raid|total) (?:time|duration):\\s*(\\d+(?::\\d{2}){1,2}(?:\\.\\d{1,3})?)\\s*[.!]?\\s*\\(?new personal best!?\\)?[.!]?$" );
    private static final String[] PB_HEADLINES = {
        "LOCAL ADVENTURER ACCUSED OF SPEED HACKS!",
        "BOSS REQUESTS A REMATCH!",
        "GIELINOR STOPWATCH INDUSTRY IN SHAMBLES!",
        "LOCAL HERO BREAKS THE SPEED LIMIT!",
        "BREAKING NEWS: EVERY SECOND COUNTS!",
        "BOSS DENIED TIME TO FILE A COMPLAINT!",
        "LOCAL ADVENTURER MAKES RECORD TIME!",
        "PREVIOUS RECORD OFFICIALLY RETIRED!",
        "STOPWATCH FILES A COMPLAINT!",
        "BOSS REQUESTS EXTRA SECURITY!",
        "RECORD BOOK NEEDS AN UPDATE!",
        "LOCAL ADVENTURER FINDS ANOTHER GEAR!"
    };
    private final Map<String, Integer> recentPbReports = new LinkedHashMap<>();

    private void handlePersonalBest(String message, String player)
    {
        if (!config.personalBestNotifications()) return;
        if (!message.toLowerCase(Locale.ROOT).contains("personal best")) return;
        Matcher match = PB_MESSAGE.matcher(message);
        if (!match.matches()) {
            if (config.diagnosticLogging()) log.info("Personal best candidate (unmatched): {}", message);
            return;
        }
        String source = match.group(1).trim(), time = match.group(2);
        String key = player + "|" + source + "|" + time;
        int tick = client.getTickCount();
        recentPbReports.entrySet().removeIf(e -> tick < e.getValue() || tick - e.getValue() > 10);
        if (recentPbReports.put(key, tick) != null) return;
        String title = pickHeadline(PB_HEADLINES);
        String description = "**" + player + "** has achieved a new personal best!\n\n"
            + "**Source:** " + source + "\n**New Record:** " + time
            + "\n\nAuthorities confirm the previous record has officially been retired.";
        if (config.diagnosticLogging()) log.info("Personal best: {} / {}", source, time);
        sendDiscordNotification(title, description, 0xD4AF36);
    }

	@Subscribe
	public void onChatMessage(ChatMessage event)
	{
		if (event.getType() != ChatMessageType.GAMEMESSAGE
				&& event.getType() != ChatMessageType.SPAM)
		{
			return;
		}

		String message = Text.removeTags(event.getMessage()).trim();
		String player = getPlayerName();
		handlePersonalBest(message, player);

		Matcher quest = QUEST_COMPLETION.matcher(message);

		if (config.questCompletions()
				&& quest.matches()
				&& !message.toLowerCase(Locale.ROOT)
				.contains("combat task"))
		{
			String questName = quest.group(1).trim();

			String headline = pickHeadline(QUEST_HEADLINES);

			reportOnce(
					player + ":quest:" + questName,
					headline,
					"**" + player + "** has completed a quest!\n\n"
							+ "**Quest:** " + questName + "\n\n"
							+ "Another chapter in Gielinor's history "
							+ "has officially been written.",
					0x1ABC9C
			);

			return;
		}

		Matcher collection = COLLECTION_LOG.matcher(message);

		if (collection.find())
		{
			String item = collection.group(1).trim();
			if (config.petNotifications() && PET_NAMES.contains(item.toLowerCase(Locale.ROOT)))
			{
				handlePetCollection(item, false);
				return;
			}
			if (!config.collectionLogs()) return;


			reportOnce(
					player + ":collection:" + item,
					pickHeadline(COLLECTION_HEADLINES),
					"**" + player + "** has secured a new collection log slot!\n\n"
							+ "**Item:** " + item + "\n\n"
							+ "One step closer to completing the impossible.",
					0x9B59B6
			);

			return;
		}

		Matcher combat = COMBAT_TASK.matcher(message);

		if (config.combatAchievements() && combat.find())
		{
			String difficulty = combat.group(1).trim();
			String task = combat.group(2).trim();

			reportOnce(
					player + ":combat:" + difficulty + ":" + task,
					pickHeadline(COMBAT_HEADLINES),
					"**" + player + "** has completed a combat achievement!\n\n"
							+ "**Difficulty:** " + difficulty + "\n"
							+ "**Task:** " + task + "\n\n"
							+ "Sources confirm this was not a fluke.",
					0xF1C40F
			);

			return;
		}

		Matcher boss = BOSS_KC.matcher(message);

		if (boss.find())
		{
			String bossName = boss.group(1).trim();
			int kc;

			try
			{
				kc = Integer.parseInt(
						boss.group(2).replace(",", "")
				);
			}
			catch (NumberFormatException e)
			{
				return;
			}

			String bossKey = player + ":" + bossName.toLowerCase(Locale.ROOT);
			recentBossCounts.put(bossKey, kc);
			recentBossTicks.put(bossKey, client.getTickCount());
			if (config.bossMilestones() && isMilestone(kc))
			{
				reportOnce(
						player + ":boss:" + bossName + ":" + kc,
						pickHeadline(KC_HEADLINES),
						"**" + player + "** has reached a boss KC milestone!\n\n"
								+ "**Boss:** " + bossName + "\n"
								+ "**Kill Count:** " + String.format("%,d", kc)
								+ "\n\n"
								+ "Authorities are concerned about the amount of time spent here.",
						0x3498DB
				);
			}
		}
	}

	private String getPlayerName()
	{
		if (client.getLocalPlayer() != null
				&& client.getLocalPlayer().getName() != null)
		{
			return client.getLocalPlayer().getName();
		}

		return "Unknown Adventurer";
	}

	private boolean isMilestone(int kc)
	{
		if (kc <= 0)
		{
			return false;
		}

		for (String milestone : config.kcMilestones().split(","))
		{
			try
			{
				if (kc == Integer.parseInt(milestone.trim()))
				{
					return true;
				}
			}
			catch (NumberFormatException ignored)
			{
				// Ignore invalid milestone entries.
			}
		}

		int recurring = config.recurringMilestone();

		return recurring > 0 && kc % recurring == 0;
	}

	private void reportOnce(
			String eventKey,
			String title,
			String description,
			int color)
	{
		if (reportedEvents.add(eventKey))
		{
			sendDiscordNotification(title, description, color);
		}
	}

	private static final String[] CLUE_HEADLINES = {
        "LOCAL TREASURE HUNTER STRIKES GOLD!",
        "CLUE SCROLL FINALLY PAYS RENT!",
        "GIELINOR TREASURE HUNT ENDS IN PROFIT!",
        "CASKET CONTENTS CAUSE CLAN-WIDE JEALOUSY!",
        "LOCAL ADVENTURER SOLVES RIDDLE OF WEALTH!",
        "BREAKING NEWS: THE DIG WAS WORTH IT!",
        "TREASURE TRAIL ENDS IN FINANCIAL SUCCESS!",
        "RNG GODS APPROVE TREASURE HUNTER!",
        "TREASURE MAP PAYS DIVIDENDS!",
        "LOCAL DIGGER FINDS GOLD!",
        "CASKET MAKES FRONT PAGE!",
        "RIDDLE SOLVED WITH PROFIT!",
        "TREASURE HUNTER CELEBRATES!"
    };

    // Only correlate events within one tick; never deduplicate separate NPC kills
    // merely because their loot is identical.
    private final Set<Object> seenLootEvents = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
    private final Map<String, Integer> npcLootReports = new LinkedHashMap<>();
    private final Map<String, Integer> rewardLootReports = new LinkedHashMap<>();
    private int lootReportTick = -1, lootReportWorld = -1;

    private void resetLootReports()
    {
        seenLootEvents.clear();
        npcLootReports.clear();
        rewardLootReports.clear();
        lootReportTick = -1;
        lootReportWorld = -1;
    }

    private boolean acceptLootEvent(Object event)
    {
        int tick = client.getTickCount(), world = client.getWorld();
        if (tick != lootReportTick || world != lootReportWorld)
        {
            resetLootReports();
            lootReportTick = tick;
            lootReportWorld = world;
        }
        if (seenLootEvents.add(event)) return true;
        if (config.diagnosticLogging()) log.info("Loot duplicate: repeated event object suppressed");
        return false;
    }

    private boolean acceptLootReport(String source, Map<Integer, Long> loot, boolean npc)
    {
        String key = source.trim().toLowerCase(Locale.ROOT) + ":" + new java.util.TreeMap<>(loot);
        Map<String, Integer> own = npc ? npcLootReports : rewardLootReports;
        Map<String, Integer> other = npc ? rewardLootReports : npcLootReports;
        int matches = other.getOrDefault(key, 0);
        if (matches > 0)
        {
            if (matches == 1) other.remove(key); else other.put(key, matches - 1);
            if (config.diagnosticLogging()) log.info("Loot duplicate: matching cross-event report suppressed, source={}", source);
            return false;
        }
        own.merge(key, 1, Integer::sum);
        return true;
    }

	@Subscribe
	public void onLootReceived(LootReceived event)
	{
        if (!acceptLootEvent(event)) return;
		handleRaidLoot(event);
		handleOtherRewards(event);
		if (!config.clueNotifications() || event.getType() == null
				|| !"EVENT".equals(event.getType().name()) || event.getName() == null) return;
		String source = event.getName();
		String normalized = source.toLowerCase(Locale.ROOT);
		if (!normalized.contains("clue") && !normalized.contains("casket")) return;
		if (event.getItems() == null || event.getItems().isEmpty()) return;
		Map<Integer, Long> loot = new LinkedHashMap<>();
		for (ItemStack item : event.getItems())
		{
			if (item.getId() > 0 && item.getQuantity() > 0)
				loot.merge(item.getId(), (long) item.getQuantity(), Long::sum);
		}
		if (loot.isEmpty()) return;
		long total = 0, best = -1;
		int icon = -1;
		boolean watched = false;
		StringBuilder rewards = new StringBuilder();
		for (Map.Entry<Integer, Long> entry : loot.entrySet())
		{
			int id = entry.getKey();
			String name = itemManager.getItemComposition(id).getName();
			if (name == null) name = "Item " + id;
			long value = (long) (id == 995 ? 1 : Math.max(0, itemManager.getItemPrice(id))) * entry.getValue();
			total += value;
			boolean match = isWatchedItem(name);
			watched |= match;
			if (value > best) { best = value; icon = id; }
			rewards.append("• ").append(name).append(" x").append(entry.getValue())
				.append(value > 0 ? String.format(" — %,d GP", value) : " — unpriced")
				.append(match ? " [WATCHLIST]" : "").append("\n");
		}
		if (config.diagnosticLogging()) log.info("Clue loot: source={}, total={}, watched={}", source, total, watched);
		if (!watched && !(config.useValueFilter() && total >= Math.max(1, config.minimumLootValue()))) return;
        if (!acceptLootReport(source, loot, false)) return;
		String title = pickHeadline(CLUE_HEADLINES);
		String description = "**" + getPlayerName() + "** has received noteworthy clue rewards!\n\n"
			+ "**Source:** " + source + "\n**Estimated total:** " + String.format("%,d GP", total)
			+ " (priced items only)\n\n**Rewards:**\n" + rewards;
		if (description.length() > 3900) description = description.substring(0, 3900) + "…";
		String image = config.showItemImage() && icon > 0
			? "https://static.runelite.net/cache/item/icon/" + icon + ".png" : null;
		sendLootWithScreenshot(title, description, 0x2980B9, image);
	}

	private static final String[] COX_HEADLINES = {
        "OLM FINALLY PAYS HIS TAXES!",
        "LOCAL RAIDER ESCAPES WITH THE GOODS!",
        "CHAMBERS OF XERIC REPORTS FINANCIAL LOSSES!",
        "RAID TEAM WITNESSES RNG MIRACLE!",
        "LOCAL ADVENTURER LOOTS THE RETIREMENT FUND!",
        "OLM DEMANDS A REFUND!",
        "GIELINOR RAID ECONOMY IN SHAMBLES!",
        "BREAKING NEWS: THE RAID WAS WORTH IT!",
        "OLM REPORTS MISSING TREASURE!",
        "OLM FAILS FINANCIAL AUDIT!",
        "RAID TEAM CELEBRATES PAYDAY!",
        "OLM LOSES ANOTHER FORTUNE!",
        "LOCAL RAIDER MAKES FRONT PAGE!"
    };

    private static final String[] TOB_HEADLINES = {
        "VERZIK FINALLY PAYS UP!",
        "THEATRE OF BLOOD REPORTS RECORD LOSSES!",
        "LOCAL RAIDER STEALS THE SHOW!",
        "BLOOD MONEY MAKES FRONT PAGE!",
        "THEATRE AUDIENCE WITNESSES RNG MIRACLE!",
        "VERZIK REQUESTS A REFUND!",
        "LOCAL ADVENTURER SURVIVES THE FINAL ACT!",
        "THEATRE TICKET FINALLY PAYS FOR ITSELF!",
        "VERZIK REPORTS MISSING TREASURE!",
        "VERZIK FAILS FINANCIAL AUDIT!",
        "RAID TEAM CELEBRATES PAYDAY!",
        "VERZIK LOSES ANOTHER FORTUNE!",
        "LOCAL RAIDER MAKES FRONT PAGE!"
    };
    private static final String[] TOA_HEADLINES = {
        "WARDENS FINALLY OPEN THEIR WALLETS!",
        "LOCAL RAIDER STRIKES DESERT GOLD!",
        "TOMBS OF AMASCUT DECLARES BANKRUPTCY!",
        "DESERT TREASURE MAKES FRONT PAGE!",
        "AMASCUT DEMANDS A REFUND!",
        "LOCAL ADVENTURER LEAVES WITH THE GOODS!",
        "WARDENS FAIL FINANCIAL INSPECTION!",
        "RNG GODS BLESS THE DESERT!",
        "WARDENS REPORTS MISSING TREASURE!",
        "WARDENS FAILS FINANCIAL AUDIT!",
        "RAID TEAM CELEBRATES PAYDAY!",
        "WARDENS LOSES ANOTHER FORTUNE!",
        "LOCAL RAIDER MAKES FRONT PAGE!"
    };
    private static final String[] TFA_HEADLINES = {
        "ARCHIVE REPORTS MISSING TREASURE!",
        "LOCAL RAIDER MAKES HISTORY!",
        "FRACTURED ARCHIVE SUFFERS FINANCIAL LOSSES!",
        "ANCIENT TREASURE MAKES FRONT PAGE!",
        "LOCAL ADVENTURER UNCOVERS A FORTUNE!",
        "ARCHIVISTS DEMAND AN AUDIT!",
        "RNG GODS APPROVE THE EXPEDITION!",
        "BREAKING NEWS: THE ARCHIVE PAYS OUT!",
        "ARCHIVE FAILS FINANCIAL AUDIT!",
        "RAID TEAM CELEBRATES PAYDAY!",
        "ARCHIVE LOSES ANOTHER FORTUNE!",
        "LOCAL RAIDER MAKES FRONT PAGE!"
    };

    private void handleRaidLoot(LootReceived event)
    {
        if (event.getType() == null || !"EVENT".equals(event.getType().name()) || event.getName() == null) return;
        String source = event.getName();
        String normalized = source.trim().toLowerCase(Locale.ROOT);
        log.debug("Reward event: source={}", source);
        String raid;
        String[] headlines;
        boolean enabled;
        if (normalized.startsWith("chambers of xeric")) {
            raid = "Chambers of Xeric"; headlines = COX_HEADLINES; enabled = config.coxNotifications();
        } else if (normalized.startsWith("theatre of blood")) {
            raid = "Theatre of Blood"; headlines = TOB_HEADLINES; enabled = config.tobNotifications();
        } else if (normalized.startsWith("tombs of amascut")) {
            raid = "Tombs of Amascut"; headlines = TOA_HEADLINES; enabled = config.toaNotifications();
        } else if (normalized.startsWith("the fractured archive") || normalized.startsWith("fractured archive")) {
            raid = "The Fractured Archive"; headlines = TFA_HEADLINES; enabled = config.tfaNotifications();
        } else return;
        if (!enabled) return;
		if (event.getItems() == null || event.getItems().isEmpty()) return;
		Map<Integer, Long> loot = new LinkedHashMap<>();
		for (ItemStack item : event.getItems())
		{
			if (item.getId() > 0 && item.getQuantity() > 0)
				loot.merge(item.getId(), (long) item.getQuantity(), Long::sum);
		}
		if (loot.isEmpty()) return;
		long total = 0, best = -1;
		int icon = -1;
		boolean watched = false;
		StringBuilder rewards = new StringBuilder();
		for (Map.Entry<Integer, Long> entry : loot.entrySet())
		{
			int id = entry.getKey();
			String name = itemManager.getItemComposition(id).getName();
			if (name == null) name = "Item " + id;
			long value = (long) (id == 995 ? 1 : Math.max(0, itemManager.getItemPrice(id))) * entry.getValue();
			total += value;
			boolean match = isWatchedItem(name);
			watched |= match;
			if (value > best) { best = value; icon = id; }
			rewards.append("• ").append(name).append(" x").append(entry.getValue())
				.append(value > 0 ? String.format(" — %,d GP", value) : " — unpriced")
				.append(match ? " [WATCHLIST]" : "").append("\n");
		}
		if (config.diagnosticLogging()) log.info("Raid loot: source={}, total={}, watched={}", source, total, watched);
		if (!watched && !(config.useValueFilter() && total >= Math.max(1, config.minimumLootValue()))) return;
        if (!acceptLootReport(source, loot, false)) return;
		String title = pickHeadline(headlines);
		String description = "**" + getPlayerName() + "** has received noteworthy " + raid + " rewards!\n\n"
			+ "**Source:** " + source + "\n**Estimated total:** " + String.format("%,d GP", total)
			+ " (priced items only)\n\n**Rewards:**\n" + rewards;
		if (description.length() > 3900) description = description.substring(0, 3900) + "…";
		String image = config.showItemImage() && icon > 0
			? "https://static.runelite.net/cache/item/icon/" + icon + ".png" : null;
		sendLootWithScreenshot(title, description, 0x8E44AD, image);
	}


    private static final String[] CHEST_HEADLINES = {
        "LOCAL ADVENTURER FINALLY CRACKS THE VAULT!",
        "REWARD CHEST FAILS FINANCIAL INSPECTION!",
        "GIELINOR TREASURY REPORTS MISSING FUNDS!",
        "LOCAL LOOT GOBLIN STRIKES AGAIN!",
        "RNG GODS APPROVE WITHDRAWAL!",
        "TREASURE MAKES FRONT PAGE!",
        "LOCAL ADVENTURER FINDS SOMETHING WORTH KEEPING!",
        "BREAKING NEWS: THE GRIND PAYS OFF!",
        "VAULT FAILS AN AUDIT!",
        "CHEST FINALLY PAYS UP!",
        "LOCAL HERO FINDS TREASURE!",
        "REWARD OFFICE REPORTS LOSSES!",
        "BANKER EXPECTS A DEPOSIT!"
    };

    private void handleOtherRewards(LootReceived event)
    {
        if (event.getType() == null || !"EVENT".equals(event.getType().name()) || event.getName() == null) return;
        String source = event.getName();
        String normalized = source.trim().toLowerCase(Locale.ROOT).replace('’', '\'');
        if (config.diagnosticLogging()) log.info("Reward source: {}", source);
        String rewardSource;
        if (normalized.matches("barrows(?: chest)?")) rewardSource = "Barrows";
        else if (normalized.matches("(?:perilous moons|moons of peril|lunar chest)(?: chest)?")) rewardSource = "Perilous Moons";
        else if (normalized.matches("(?:the )?(?:corrupted )?gauntlet(?: chest)?")) rewardSource = "Gauntlet";
        else if (normalized.matches("royal titans(?: chest)?")) rewardSource = "Royal Titans";
        else if (normalized.matches("(?:brimstone|larran'?s(?: big| small)?|crystal|grubby|shades of mort'ton|shade|elven crystal|enhanced crystal) chest(?:s)?")) rewardSource = source;
        else if (normalized.matches("(?:wintertodt|tempoross|guardians of the rift)(?: rewards?| reward pool| supply crate)?")) rewardSource = source;
        else return;
        if (!config.otherRewardNotifications()) return;
        String[] headlines = CHEST_HEADLINES;
		if (event.getItems() == null || event.getItems().isEmpty()) return;
		Map<Integer, Long> loot = new LinkedHashMap<>();
		for (ItemStack item : event.getItems())
		{
			if (item.getId() > 0 && item.getQuantity() > 0)
				loot.merge(item.getId(), (long) item.getQuantity(), Long::sum);
		}
		if (loot.isEmpty()) return;
		long total = 0, best = -1;
		int icon = -1;
		boolean watched = false;
		StringBuilder rewards = new StringBuilder();
		for (Map.Entry<Integer, Long> entry : loot.entrySet())
		{
			int id = entry.getKey();
			String name = itemManager.getItemComposition(id).getName();
			if (name == null) name = "Item " + id;
			long value = (long) (id == 995 ? 1 : Math.max(0, itemManager.getItemPrice(id))) * entry.getValue();
			total += value;
			boolean match = isWatchedItem(name);
			watched |= match;
			if (value > best) { best = value; icon = id; }
			rewards.append("• ").append(name).append(" x").append(entry.getValue())
				.append(value > 0 ? String.format(" — %,d GP", value) : " — unpriced")
				.append(match ? " [WATCHLIST]" : "").append("\n");
		}
		if (config.diagnosticLogging()) log.info("Chest loot: source={}, total={}, watched={}", source, total, watched);
		if (!watched && !(config.useValueFilter() && total >= Math.max(1, config.minimumLootValue()))) return;
        if (!acceptLootReport(source, loot, false)) return;
		String title = pickHeadline(headlines);
		String description = "**" + getPlayerName() + "** has received noteworthy " + rewardSource + " rewards!\n\n"
			+ "**Source:** " + source + "\n**Estimated total:** " + String.format("%,d GP", total)
			+ " (priced items only)\n\n**Rewards:**\n" + rewards;
		if (description.length() > 3900) description = description.substring(0, 3900) + "…";
		String image = config.showItemImage() && icon > 0
			? "https://static.runelite.net/cache/item/icon/" + icon + ".png" : null;
		sendLootWithScreenshot(title, description, 0xB7950B, image);
	}

	@Subscribe
	public void onNpcLootReceived(NpcLootReceived event)
	{
        if (event.getNpc() == null || event.getItems() == null || !acceptLootEvent(event)) return;
        try { trackDryStreak(event); } catch (RuntimeException e) { log.warn("Dry streak tracking failed", e); }
		if (!config.rareDrops())
		{
			return;
		}

		String source = event.getNpc().getName();

		if (source == null)
		{
			source = "Unknown NPC";
		}

		Map<Integer, Long> loot = new LinkedHashMap<>();

		for (ItemStack item : event.getItems())
		{
			loot.merge(
					item.getId(),
					(long) item.getQuantity(),
					Long::sum
			);
		}

		boolean reportAccepted = false;
        for (Map.Entry<Integer, Long> entry : loot.entrySet())
		{
			int itemId = entry.getKey();
			long quantity = entry.getValue();

			String itemName = itemManager
					.getItemComposition(itemId)
					.getName();

			if (itemName == null || quantity <= 0)
			{
				continue;
			}

			if (config.petNotifications() && PET_NAMES.contains(itemName.toLowerCase(Locale.ROOT)))
			{
				petItemIds.put(itemName.toLowerCase(Locale.ROOT), itemId);
				continue;
			}

			long unitPrice = itemManager.getItemPrice(itemId);
			long totalValue = unitPrice * quantity;

			boolean watched = isWatchedItem(itemName);

			boolean valuable = config.useValueFilter()
					&& totalValue >= Math.max(
					1, config.minimumLootValue()
			);

			if (!watched && !valuable)
			{
				continue;
			}

			if (!reportAccepted)
            {
                if (!acceptLootReport(source, loot, true)) return;
                reportAccepted = true;
            }

			String headline = pickHeadline(LOOT_HEADLINES);

			String valueText = unitPrice > 0
					? String.format("%,d GP", totalValue)
					: "Unavailable / Untradeable";

			String description =
					"**" + getPlayerName() + "**"
							+ " has received a noteworthy drop!\n\n"
							+ "**Item:** " + itemName + "\n"
							+ "**Quantity:** " + quantity + "\n"
							+ "**Source:** " + source + "\n"
							+ "**Estimated Value:** " + valueText
							+ (config.showDropRates() ? "\n**Drop Rate:** RATE_PENDING" : "")
							+ "\n\n"
							+ "The Falador Times wishes to congratulate "
							+ "this ridiculously lucky individual.";

			String imageUrl = config.showItemImage()
					? "https://static.runelite.net/cache/item/icon/"
					+ itemId + ".png"
					: null;


            if (config.showDropRates())
                sendNpcWithRate(headline, description, imageUrl, source, itemName);
            else
                sendLootWithScreenshot(headline, description, 0x2ECC71, imageUrl);

		}
	}

	// Exact NPC/item pairs only. Do not infer rates from item prices or loot quantities.
	private String npcDropRate(String source, String item)
	{
		String key = source.trim().toLowerCase(Locale.ROOT) + "|" + item.trim().toLowerCase(Locale.ROOT);
		int denominator;
		switch (key)
		{
			case "abyssal demon|abyssal whip": denominator = 512; break;
			case "cave horror|black mask": denominator = 512; break;
			case "gargoyle|granite maul": denominator = 256; break;
			case "hill giant|big bones":
			case "moss giant|big bones":
			case "cow|cowhide":
			case "cow|bones":
			case "cow|raw beef":
			case "chicken|bones":
			case "chicken|raw chicken": denominator = 1; break;
			default: return "Unavailable (rate not in local table)";
		}
		return String.format(Locale.ROOT, "1/%,d (%.4f%%)", denominator, 100.0 / denominator);
	}

    private final Map<String, java.util.concurrent.CompletableFuture<String>> wikiPages = new java.util.concurrent.ConcurrentHashMap<>();

    private java.util.concurrent.CompletableFuture<String> wikiPage(String source)
    {
        if (wikiPages.size() >= 256 && !wikiPages.containsKey(source)) {
            wikiPages.entrySet().removeIf(entry -> entry.getValue().isDone());
        }
        java.util.concurrent.CompletableFuture<String> future = wikiPages.computeIfAbsent(source, name -> {
            java.util.concurrent.CompletableFuture<String> result = new java.util.concurrent.CompletableFuture<>();
            String query = "bucket('dropsline').select('page_name','item_name','drop_json').where('page_name'," + gson.toJson(name) + ").limit(500).run()";
            HttpUrl url = HttpUrl.parse("https://oldschool.runescape.wiki/api.php").newBuilder()
                .addQueryParameter("action", "bucket").addQueryParameter("query", query)
                .addQueryParameter("format", "json").build();
            Request request = new Request.Builder().url(url)
                .header("User-Agent", "TheFaladorTimes/0.10.7 (RuneLite community plugin; OSRS drop lookup)").build();
            Call call = httpClient.newCall(request);
            call.enqueue(new Callback() {
                public void onFailure(Call c, IOException e) { log.warn("Wiki lookup failed for {}", name, e); result.complete(""); }
                public void onResponse(Call c, Response response) {
                    try (Response r = response) {
                        if (!r.isSuccessful() || r.body() == null) { log.warn("Wiki lookup HTTP {} for {}", r.code(), name); result.complete(""); return; }
                        JsonObject root = gson.fromJson(r.body().string(), JsonObject.class);
                        if (!root.has("bucket")) { log.warn("Wiki Bucket unexpected response keys: {}", root.keySet()); result.complete(""); }
                        else { if (config.diagnosticLogging()) log.info("Wiki Bucket response for {}", name); result.complete(gson.toJson(root)); }
                    } catch (Exception e) { log.warn("Wiki response parsing failed for {}", name, e); result.complete(""); }
                }
            });
            return result.completeOnTimeout("", 5, java.util.concurrent.TimeUnit.SECONDS)
                .whenComplete((page, error) -> { if (error != null || page == null || page.isEmpty()) call.cancel(); });
        });
        future.whenComplete((page, error) -> { if (error != null || page == null || page.isEmpty()) wikiPages.remove(source, future); });
        return future;
    }

    private String parseWikiRate(String page, String item)
    {
        if (page == null || page.isEmpty()) return null;
        JsonObject root = gson.fromJson(page, JsonObject.class);
        com.google.gson.JsonElement bucket = root.get("bucket");
        if (bucket == null) return null;
        if (bucket.isJsonObject()) bucket = bucket.getAsJsonObject().get("results");
        if (bucket == null || !bucket.isJsonArray()) return null;
        String found = null;
        for (com.google.gson.JsonElement element : bucket.getAsJsonArray()) {
            JsonObject row = element.getAsJsonObject();
            if (!item.equalsIgnoreCase(field(row, "item_name"))) continue;
            com.google.gson.JsonElement data = row.get("drop_json");
            if (data == null || data.isJsonNull()) return null;
            JsonObject drop = data.isJsonObject() ? data.getAsJsonObject() : gson.fromJson(data.getAsString(), JsonObject.class);
            if (!field(drop, "Rarity Notes").isEmpty() || !field(drop, "Name Notes").isEmpty()
                || !field(drop, "Alt Rarity").isEmpty()) return null;
            String rarity = field(drop, "Rarity").replace(",", "").trim();
            String rate;
            if (rarity.equalsIgnoreCase("Always")) rate = "1/1 (100%)";
            else if (rarity.matches("[0-9]+(?:\\.[0-9]+)?/[0-9]+(?:\\.[0-9]+)?")) {
                String[] parts = rarity.split("/");
                double n = Double.parseDouble(parts[0]), d = Double.parseDouble(parts[1]);
                if (n <= 0 || d < n || !Double.isFinite(d)) return null;
                rate = rarity + String.format(Locale.ROOT, " (%.4f%%)", 100*n/d);
            } else return null;
            String rolls = field(drop, "Rolls");
            if (!rolls.isEmpty() && !rolls.equals("1")) rate += " per roll (" + rolls + " rolls)";
            if (field(drop, "Approx").equalsIgnoreCase("true")) rate = "Approx. " + rate;
            if (found != null && !found.equals(rate)) return null;
            found = rate;
        }
        if (config.diagnosticLogging()) log.info("Wiki Bucket: item={}, rows={}, result={}", item, bucket.getAsJsonArray().size(), found);
        return found;
    }

    private static String field(JsonObject object, String key)
    {
        com.google.gson.JsonElement value = object.get(key);
        return value == null || value.isJsonNull() ? "" : value.getAsString().trim();
    }

    private void sendNpcWithRate(String title, String description, String imageUrl, String source, String item)
    {
        final long token = generation;
        PendingDeath capture = new PendingDeath();
        captureDeath(capture);
        String fallback = npcDropRate(source, item);
        wikiPage(source).handleAsync((page, error) -> {
            String rate = null;
            try { if (error == null) rate = parseWikiRate(page, item); } catch (Exception e) { log.warn("Wiki rate parsing failed for {} / {}", source, item, e); }
            if (rate == null) rate = !fallback.startsWith("Unavailable") ? fallback + " (local fallback)" : "Unavailable (no unambiguous Bucket rate)";
            else rate += " (OSRS Wiki; listed rate)";
            if (config.diagnosticLogging()) log.info("Wiki drop rate: {} / {} = {}", source, item, rate);
            return description.replace("RATE_PENDING", rate);
        }, executor).thenCombineAsync(capture.screenshot.completeOnTimeout(null, 2, java.util.concurrent.TimeUnit.SECONDS),
            (text, bytes) -> { if (current(token)) sendDiscordNotification(title, text, 0x2ECC71, imageUrl, bytes); return null; }, executor);
    }


    private static final String[] DRY_HEADLINES = {
        "LOCAL ADVENTURER FINALLY RELEASED FROM RNG PRISON!",
        "RNG GODS END LENGTHY HOSTAGE SITUATION!",
        "LOCAL GRINDER FINALLY ALLOWED TO TOUCH GRASS!",
        "DRY STREAK DECLARED OFFICIALLY DEAD!",
        "GIELINOR DROUGHT FINALLY ENDS!",
        "LOCAL HERO CANCELS RNG COMPLAINT!",
        "DROUGHT FINALLY ENDS!",
        "RNG PRISON RELEASES INMATE!",
        "DROP TABLE REMEMBERS LOCAL HERO!",
        "GRIND FINALLY PAYS OFF!",
        "RNG COMPLAINT CLOSED!"
    };

    // Count observed NPC loot events, not lifetime KC. Keep variants separate.
    private void trackDryStreak(NpcLootReceived event)
    {
        if (!config.dryStreakNotifications() || event.getNpc() == null
                || event.getItems() == null || event.getItems().isEmpty()) return;
        String source = event.getNpc().getName();
        String player = getPlayerName();
        if (source == null || "Unknown Adventurer".equals(player)) return;
        Set<String> targets = new HashSet<>();
        for (String pair : config.dryStreakTargets().split("[,\\n]")) {
            String[] parts = pair.split("\\|", 2);
            if (parts.length == 2 && source.equalsIgnoreCase(parts[0].trim())
                    && !parts[1].trim().isEmpty()) targets.add(parts[1].trim().toLowerCase(Locale.ROOT));
        }
        if (targets.isEmpty()) return;
        Set<String> received = new HashSet<>();
        for (ItemStack stack : event.getItems()) {
            if (stack.getQuantity() <= 0) continue;
            String name = itemManager.getItemComposition(stack.getId()).getName();
            if (name != null) received.add(name.toLowerCase(Locale.ROOT));
        }
        for (String target : targets) {
            String identity = player.toLowerCase(Locale.ROOT) + "|" + event.getNpc().getId() + "|" + target;
            String key = "dry_" + java.util.UUID.nameUUIDFromBytes(identity.getBytes(java.nio.charset.StandardCharsets.UTF_8)).toString();
            long misses = 0;
            try {
                String stored = configManager.getConfiguration("faladortimes", key);
                if (stored != null) misses = Math.max(0, Long.parseLong(stored));
            } catch (NumberFormatException ignored) { }
            if (!received.contains(target)) {
                configManager.setConfiguration("faladortimes", key, Math.min(1000000000L, misses + 1));
                continue;
            }
            configManager.setConfiguration("faladortimes", key, 0L);
            if (misses == 0) continue;
            final long dry = misses;
            final int threshold = Math.max(1, config.dryStreakMultiplier());
            final long token = generation;
        PendingDeath capture = new PendingDeath();
            captureDeath(capture);
            wikiPage(source).handleAsync((page, error) -> {
                try {
                    String rate = error == null ? parseWikiRate(page, target) : null;
                    if (rate == null || !rate.matches("[0-9]+(?:\\.[0-9]+)?/[0-9]+(?:\\.[0-9]+)? \\([0-9.]+%\\)")) return null;
                    String[] fraction = rate.substring(0, rate.indexOf(' ')).split("/");
                    double expected = Double.parseDouble(fraction[1]) / Double.parseDouble(fraction[0]);
                    if (!Double.isFinite(expected) || expected <= 1 || dry < threshold * expected) return null;
                    return "**" + player + "** has finally broken a dry streak!\n\n**Source:** " + source
                        + "\n**Item:** " + target + "\n**Tracked kills without drop:** " + dry
                        + "\n**Drop received on tracked kill:** " + (dry + 1)
                        + "\n**Wiki listed rate:** " + rate
                        + "\n**Tracked dry streak:** " + String.format(Locale.ROOT, "%.2fx rate", dry / expected)
                        + "\n\nCounts observed loot events only; earlier or untracked kills are excluded.";
                } catch (RuntimeException e) { log.warn("Dry streak rate lookup failed", e); return null; }
            }, executor).thenCombineAsync(capture.screenshot.completeOnTimeout(null, 2, java.util.concurrent.TimeUnit.SECONDS),
                (text, bytes) -> {
                    if (current(token) && text != null) sendDiscordNotification(pickHeadline(DRY_HEADLINES), text, 0xE67E22, null, bytes);
                    return null;
                }, executor);
        }
    }

	private boolean isWatchedItem(String itemName)
	{
		String normalizedName =
				itemName.trim().toLowerCase(Locale.ROOT);

		for (String watched : config.itemWatchlist().split(","))
		{
			String normalizedWatch =
					watched.trim().toLowerCase(Locale.ROOT);

			if (!normalizedWatch.isEmpty()
					&& normalizedName.equals(normalizedWatch))
			{
				return true;
			}
		}

		return false;
	}

	private void sendLootWithScreenshot(
			String title,
			String description,
			int color,
			String imageUrl)
	{
        // A missing frame must not prevent delivery of the text report.
        final long token = generation;
        PendingDeath capture = new PendingDeath();
        captureDeath(capture);
        capture.screenshot.completeOnTimeout(null, 2, java.util.concurrent.TimeUnit.SECONDS)
            .thenAcceptAsync(bytes -> { if (current(token)) sendDiscordNotification(title, description, color, imageUrl, bytes); }, executor);
    }

	private void clearForensics()
	{
		recentPetReports.clear();
		recentBossCounts.clear();
		recentBossTicks.clear();
		recentOpponents.clear();
		recentIncoming.clear();
		carriedItems = null;
		carriedValue = -1;
		snapshotTick = -1;
		snapshotPlayer = null;
		trackedWorld = -1;
	}

	private boolean isPvpContext()
	{
		return client.getVarbitValue(5963) != 0
				|| client.getWorldType().stream().anyMatch(type ->
					type.name().contains("PVP") || type.name().contains("DEADMAN"));
	}

	private void observeOpponents(Player player)
	{
		int tick = client.getTickCount();
		recentOpponents.entrySet().removeIf(entry ->
				tick < entry.getValue() || tick - entry.getValue() > OPPONENT_WINDOW);
		recentIncoming.entrySet().removeIf(entry ->
				tick < entry.getValue() || tick - entry.getValue() > OPPONENT_WINDOW);
		if (!isPvpContext())
		{
			recentOpponents.clear();
			recentIncoming.clear();
			return;
		}
		for (Player other : client.getPlayers())
		{
			if (other != null && other != player && other.getName() != null
					&& (other.getInteracting() == player || player.getInteracting() == other))
			{
				recentOpponents.put(other.getName(), tick);
				if (other.getInteracting() == player)
				{
					recentIncoming.put(other.getName(), tick);
				}
			}
		}
	}

	private String suspectedKiller()
	{
		// Interactions identify candidates, not the source of the fatal hit.
		if (recentOpponents.size() == 1)
		{
			String name = recentOpponents.keySet().iterator().next();
			return name + (recentIncoming.containsKey(name)
					? " (likely; observed targeting you)"
					: " (possible; sole observed opponent)");
		}
		return "Unconfirmed (multiple observed opponents)";
	}

	private Map<Integer, Long> readCarriedItems()
	{
		Map<Integer, Long> items = new LinkedHashMap<>();
		for (InventoryID id : new InventoryID[]{InventoryID.INVENTORY, InventoryID.EQUIPMENT})
		{
			ItemContainer container = client.getItemContainer(id);
			if (container == null)
			{
				return null;
			}
			for (Item item : container.getItems())
			{
				if (item != null && item.getId() > 0 && item.getQuantity() > 0)
				{
					items.merge(item.getId(), (long) item.getQuantity(), Long::sum);
				}
			}
		}
		return items;
	}

	private long valueOf(Map<Integer, Long> items)
	{
		long total = 0;
		for (Map.Entry<Integer, Long> entry : items.entrySet())
		{
			int id = entry.getKey();
			total += (long) (id == 995 ? 1 : Math.max(0, itemManager.getItemPrice(id))) * entry.getValue();
		}
		return total;
	}

	private void captureDeath(PendingDeath death)
	{
		if (!config.includeLootScreenshot() || client.getGameState() != GameState.LOGGED_IN)
		{
			death.screenshot.complete(null);
			return;
		}
		try
		{
			drawManager.requestNextFrameListener(image -> {
				try
				{
					BufferedImage copy = new BufferedImage(image.getWidth(null), image.getHeight(null), BufferedImage.TYPE_INT_RGB);
					Graphics2D g = copy.createGraphics();
					try { g.drawImage(image, 0, 0, null); } finally { g.dispose(); }
					executor.execute(() -> {
						try (ByteArrayOutputStream out = new ByteArrayOutputStream())
						{
							death.screenshot.complete(ImageIO.write(copy, "png", out) ? out.toByteArray() : null);
						}
						catch (Exception e) { death.screenshot.complete(null); }
					});
				}
				catch (Exception e) { death.screenshot.complete(null); }
			});
		}
		catch (Exception e) { death.screenshot.complete(null); }
	}

	private void finishDeath(String estimate)
	{
		final long token = generation;
        PendingDeath death = pendingDeath;
		if (death == null) return;
		pendingDeath = null;
		String description = death.description + "\n**GP lost:** " + estimate
				+ "\n\nThe Falador Times is investigating the incident.";
		death.screenshot.completeOnTimeout(null, 2, java.util.concurrent.TimeUnit.SECONDS)
				.thenAcceptAsync(bytes -> { if (current(token) && config.pvpDeaths()) sendDiscordNotification(death.title, description, 0xE74C3C, null, bytes); }, executor);
	}

	private void checkPendingDeath(Player player)
	{
		PendingDeath death = pendingDeath;
		if (death == null) return;
		int age = client.getTickCount() - death.tick;
		if (age < 0 || age > 50 || death.world != client.getWorld() || !death.player.equals(player.getName()))
		{
			if (config.diagnosticLogging()) log.info("PvP respawn: comparison ended, age={}, stable={}, sameWorld={}, samePlayer={}", age, death.stableTicks, death.world == client.getWorld(), death.player.equals(player.getName()));
			finishDeath("Unknown (respawn comparison unavailable)");
			return;
		}
		int hp = client.getBoostedSkillLevel(Skill.HITPOINTS);
		WorldPoint location = player.getWorldLocation();
		boolean relocated = death.deathLocation != null && location != null
				&& (location.getPlane() != death.deathLocation.getPlane()
				|| Math.abs(location.getX() - death.deathLocation.getX()) > 16
				|| Math.abs(location.getY() - death.deathLocation.getY()) > 16);
		boolean inventoryPresent = client.getItemContainer(InventoryID.INVENTORY) != null;
		boolean equipmentPresent = client.getItemContainer(InventoryID.EQUIPMENT) != null;
		if (age % 5 == 0)
		{
			if (config.diagnosticLogging()) log.info("PvP respawn: age={}, hp={}, dead={}, relocated={}, inventory={}, equipment={}, stable={}",
					age, hp, player.isDead(), relocated, inventoryPresent, equipmentPresent, death.stableTicks);
		}
		// Require relocation and restored HP; a stale actor death flag alone
		// must not block comparison after a normal Wilderness respawn.
		if (age < 5 || hp <= 0 || !relocated)
		{
			death.stableTicks = 0;
			death.lastAfter = null;
			return;
		}
		Map<Integer, Long> after = readCarriedItems();
		if (after == null)
		{
			death.stableTicks = 0;
			death.lastAfter = null;
			return;
		}
		death.stableTicks = after.equals(death.lastAfter) ? death.stableTicks + 1 : 1;
		death.lastAfter = after;
		if (death.stableTicks < 2) return;
		if (death.before == null) { finishDeath("Unknown (no valid pre-death snapshot)"); return; }
		Map<Integer, Long> missing = new LinkedHashMap<>();
		death.before.forEach((id, qty) -> {
			long difference = qty - after.getOrDefault(id, 0L);
			if (difference > 0) missing.put(id, difference);
		});
		if (config.diagnosticLogging()) log.info("PvP respawn: comparison complete at age={}, missing item types={}", age, missing.size());
		finishDeath(String.format("%,d GP estimated missing after death (priced items only; not confirmed permanent loss)", valueOf(missing)));
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		if (event.getGameState() == GameState.LOGIN_SCREEN
				|| event.getGameState() == GameState.HOPPING)
		{
			resetLootReports();
			finishDeath("Unknown (session ended before comparison)");
			deathReported = false;
			clearForensics();
		}
	}

	@Subscribe
	public void onGameTick(GameTick event)
	{
		Player player = client.getLocalPlayer();
		if (player == null || client.getGameState() != GameState.LOGGED_IN)
		{
			return;
		}
		if (!config.pvpDeaths()) {
            pendingDeath = null;
            recentOpponents.clear(); recentIncoming.clear();
            carriedItems = null; carriedValue = -1; snapshotTick = -1; snapshotPlayer = null;
            if (!player.isDead() && client.getBoostedSkillLevel(Skill.HITPOINTS) > 0) deathReported = false;
            return;
        }
        checkPendingDeath(player);
		if (trackedWorld != client.getWorld())
		{
			clearForensics();
			trackedWorld = client.getWorld();
		}
		if (!player.isDead() && client.getBoostedSkillLevel(Skill.HITPOINTS) > 0)
		{
			if (deathReported)
			{
				recentOpponents.clear();
				recentIncoming.clear();
				carriedValue = -1;
				snapshotTick = -1;
			}
			deathReported = false;
			observeOpponents(player);
			String name = player.getName();
			if (name != null && !name.equals(snapshotPlayer))
			{
				carriedValue = -1;
				snapshotTick = -1;
				snapshotPlayer = name;
			}
			Map<Integer, Long> items = readCarriedItems();
			if (items != null && name != null)
			{
				carriedItems = items;
				carriedValue = valueOf(items);
				snapshotTick = client.getTickCount();
			}
		}
	}

	@Subscribe
	public void onActorDeath(ActorDeath event)
	{
		Player player = client.getLocalPlayer();
		if (player == null || event.getActor() != player || deathReported)
		{
			return;
		}
		deathReported = true;

		// Interaction is evidence of possible PvP, never proof of a killer.
        if (!config.pvpDeaths() && isPvpContext() && (player.getInteracting() instanceof Player || client.getPlayers().stream().anyMatch(other -> other != null && other != player && other.getInteracting() == player))) return;
        if (config.pvpDeaths()) observeOpponents(player);
		if (config.pvpDeaths() && isPvpContext() && !recentOpponents.isEmpty())
		{
			if (config.pvpDeaths())
			{
				String names = String.join(", ", recentOpponents.keySet());
				if (names.length() > 1000)
				{
					names = names.substring(0, 1000) + "...";
				}
				int age = client.getTickCount() - snapshotTick;
				String value = carriedValue >= 0 && snapshotTick >= 0
						&& age >= 0 && age <= 10 && trackedWorld == client.getWorld()
						&& snapshotPlayer != null && snapshotPlayer.equals(player.getName())
						? String.format("%,d GP (priced items only; snapshot %d ticks old)", carriedValue, age)
						: "Unavailable";
				if (config.diagnosticLogging()) log.info("PvP snapshot: value={}, age={}, sameWorld={}, samePlayer={}",
						carriedValue, age, trackedWorld == client.getWorld(),
						snapshotPlayer != null && snapshotPlayer.equals(player.getName()));
				String headline = pickHeadline(PK_HEADLINES);
				finishDeath("Unknown (another death occurred)");
				PendingDeath death = new PendingDeath();
				death.title = headline;
				death.player = getPlayerName();
				death.world = client.getWorld();
				death.tick = client.getTickCount();
				death.deathLocation = player.getWorldLocation();
				death.before = "Unavailable".equals(value) || carriedItems == null ? null : new LinkedHashMap<>(carriedItems);
				death.description = "**" + death.player + "** has died in a possible PvP encounter!\n\n"
						+ "**World:** " + death.world + "\n"
						+ "**Classification:** Suspected PvP (unconfirmed)\n"
						+ (config.includeOpponentNames()
								? "**Recent observed opponents:** " + names + "\n**Killer:** " + suspectedKiller() + "\n"
								: "**Opponent names:** Hidden by privacy setting\n")
						+ "**Pre-death carried value:** " + value;
				pendingDeath = death;
				captureDeath(death);
			}
			recentOpponents.clear();
			recentIncoming.clear();
			return;
		}
		recentOpponents.clear();
		recentIncoming.clear();
		if (!config.pvmDeaths())
		{
			return;
		}

		String headline = pickHeadline(DEATH_HEADLINES);
		sendDiscordNotification(headline,
				"**" + getPlayerName() + "** has died!\n\n"
				+ "**World:** " + client.getWorld() + "\n"
				+ "**Cause:** Unconfirmed\n\n"
				+ "The Falador Times extends its condolences to the adventurer's pride.",
				0xE74C3C);
	}
}
