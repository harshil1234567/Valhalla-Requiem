package com.valhalla.requiem.service;

import com.valhalla.requiem.domain.Game;
import com.valhalla.requiem.repository.GameRepository;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class CatalogSeeder implements CommandLineRunner {
    private final GameRepository games;

    public CatalogSeeder(GameRepository games) { this.games = games; }

    @Override
    public void run(String... args) {
        List<Game> catalog = List.of(
            game("elden-ring", "ELDEN RING", "FromSoftware", "Action RPG", 94, 12840, 2022, "1245620", "A vast, brutal world that rewards every step into the unknown.", "Explore the Lands Between, uncover the history of the shattered Elden Ring, and decide what kind of ruler will rise from the ruins.", true, List.of("Steam", "PlayStation", "Xbox")),
            game("baldurs-gate-3", "BALDUR'S GATE 3", "Larian Studios", "RPG", 96, 9342, 2023, "1086940", "Every choice leaves a mark. Every companion has a story.", "Gather an unpredictable party, cross the Forgotten Realms, and shape a sprawling adventure through alliances, risky conversations, and turn-based battles.", false, List.of("Steam", "GOG", "PlayStation")),
            game("hades", "HADES", "Supergiant Games", "Roguelike", 93, 7480, 2020, "1145360", "One more escape attempt. One more conversation in the house.", "Fight your way out of the Underworld as Zagreus. Each escape attempt brings new combinations of divine powers, fast combat, and conversations with gods and shades.", false, List.of("Steam", "Epic")),
            game("cyberpunk-2077", "CYBERPUNK 2077", "CD PROJEKT RED", "Open World", 86, 6217, 2020, "1091500", "Night City is a promise you already know it cannot keep.", "Take the role of V, a mercenary navigating Night City's neon streets. Customize your skills, build complicated alliances, and pursue a personal story in a city that always wants something in return.", false, List.of("Steam", "GOG", "PlayStation")),
            game("god-of-war", "GOD OF WAR", "Santa Monica Studio", "Action Adventure", 92, 4891, 2018, "1593500", "A father and son learn what the gods left unsaid.", "Kratos and Atreus travel through a land shaped by Norse myth, facing dangerous creatures, old grief, and the difficult work of learning to trust each other.", false, List.of("Steam", "PlayStation")),
            game("hollow-knight", "HOLLOW KNIGHT", "Team Cherry", "Metroidvania", 91, 3981, 2017, "367520", "A kingdom beneath the earth, quiet enough to hear it breathe.", "Descend into Hallownest, a once-proud underground kingdom. Find winding paths, master precise combat, and uncover the stories hidden in its caverns.", false, List.of("Steam", "GOG", "Nintendo")),
            game("witcher-3", "THE WITCHER 3: WILD HUNT", "CD PROJEKT RED", "Action RPG", 94, 15620, 2015, "292030", "A monster hunter searches a war-torn world for the family he lost.", "Travel as Geralt of Rivia across a continent at war. Track creatures, prepare the right tools, and make choices whose consequences reach far beyond the next contract.", false, List.of("Steam", "GOG", "PlayStation", "Xbox")),
            game("stardew-valley", "STARDEW VALLEY", "ConcernedApe", "Life Sim", 95, 18200, 2016, "413150", "Trade the old routine for a small farm and a life of your own.", "Turn an inherited farm into a home, one season at a time. Grow crops, fish the river, explore the mines, and get to know the people of Pelican Town.", false, List.of("Steam", "Nintendo", "PlayStation", "Xbox")),
            game("red-dead-redemption-2", "RED DEAD REDEMPTION 2", "Rockstar Games", "Open World", 94, 11800, 2019, "1174180", "The old West is changing, and an outlaw gang is running out of road.", "Follow Arthur Morgan and the Van der Linde gang across a frontier in decline as loyalty is tested and the group's past catches up with the future they hoped to build.", false, List.of("Steam", "PlayStation", "Xbox")),
            game("portal-2", "PORTAL 2", "Valve", "Puzzle", 95, 10400, 2011, "620", "Think with portals. Trust the machinery only when you must.", "Solve increasingly inventive spatial puzzles with a portal gun. A sharp cast of characters and cooperative challenges turn test chambers into a memorable escape.", false, List.of("Steam")),
            game("terraria", "TERRARIA", "Re-Logic", "Sandbox", 93, 16200, 2011, "105600", "Dig, build, craft, and see what waits beyond the next cave.", "Gather materials, build a refuge, craft better equipment, and discover biomes, bosses, and secrets beneath the surface of a wide-open world.", false, List.of("Steam", "Nintendo", "PlayStation", "Xbox")),
            game("gta-v", "GRAND THEFT AUTO V", "Rockstar North", "Open World", 89, 14600, 2015, "271590", "Three lives collide beneath the sun and smog of Los Santos.", "Move between Michael, Franklin, and Trevor as their ambitions pull them into risky jobs across Los Santos and Blaine County.", false, List.of("Steam", "PlayStation", "Xbox")),
            game("sekiro", "SEKIRO: SHADOWS DIE TWICE", "FromSoftware", "Action Adventure", 91, 5720, 2019, "814380", "A shinobi's precision is tested in a land at the edge of war.", "Pursue a dangerous rescue through a fantastical version of Sengoku Japan. Learn to read each opponent, break their posture, and overcome impossible odds.", false, List.of("Steam", "PlayStation", "Xbox")),
            game("dota-2", "DOTA 2", "Valve", "Strategy", 88, 9120, 2013, "570", "A deep strategy arena where every match writes a different story.", "Choose from a broad roster of distinct heroes and work with your team to outthink your opponents. Roles, timing, item choices, and coordination shape every match.", false, List.of("Steam")),
            game("team-fortress-2", "TEAM FORTRESS 2", "Valve", "Action", 90, 8730, 2007, "440", "Nine mercenaries. A dozen ways to help your team win.", "Pick a class and join a colorful team objective. Distinct mercenaries and a deep collection of maps make each round its own small battlefield.", false, List.of("Steam")),
            game("doom-eternal", "DOOM ETERNAL", "id Software", "Action", 89, 4730, 2020, "782330", "The Slayer returns to a world overrun by demons.", "Fight through a ruined Earth and beyond in a fast campaign built around movement and resourceful combat. Keep moving as the demonic invasion escalates.", false, List.of("Steam", "PlayStation", "Xbox")),
            game("skyrim", "THE ELDER SCROLLS V: SKYRIM", "Bethesda Game Studios", "RPG", 92, 13200, 2011, "489830", "A mountain road leads to another quest, and another life.", "Cross Skyrim as dragons return to its skies. Build a character from many skills and playstyles, then wander through guilds, ruins, and side stories.", false, List.of("Steam", "PlayStation", "Xbox")),
            game("celeste", "CELESTE", "Maddy Makes Games", "Platformer", 94, 3610, 2018, "504230", "Climb the mountain one precise, stubborn jump at a time.", "Help Madeline climb Celeste Mountain through tight platforming challenges. Each screen asks for focus and persistence as her personal journey unfolds.", false, List.of("Steam", "Nintendo", "PlayStation", "Xbox")),
            game("undertale", "UNDERTALE", "tobyfox", "RPG", 93, 5280, 2015, "391540", "Beneath the surface, even a small choice can matter.", "Meet monsters with their own routines, jokes, and hopes. Navigate encounters through conversation and bullet-dodging, choosing how to treat the people you meet.", false, List.of("Steam", "Nintendo", "PlayStation", "Xbox")),
            game("helldivers-2", "HELLDIVERS 2", "Arrowhead Game Studios", "Action", 85, 4160, 2024, "553850", "Drop into hostile territory and bring your squad back together.", "Join a squad on dangerous cooperative missions across hostile planets. Coordinate support, watch your teammates' fire, and extract together.", false, List.of("Steam", "PlayStation"))
        );
        games.saveAll(catalog.stream().filter(game -> !games.existsById(game.getId())).toList());
    }

    private Game game(String id, String name, String studio, String genre, int score, long reviews, int year,
            String appId, String excerpt, String description, boolean featured, List<String> platforms) {
        String base = "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/" + appId + "/";
        return new Game(id, name, studio, genre, score, reviews, year, appId,
                base + "library_hero.jpg", base + "library_600x900.jpg",
                excerpt, description, featured, platforms);
    }
}
