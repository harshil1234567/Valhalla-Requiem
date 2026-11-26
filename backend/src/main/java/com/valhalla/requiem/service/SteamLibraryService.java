package com.valhalla.requiem.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

@Service
public class SteamLibraryService {
    private static final Map<Integer, SteamStoreDetails> SAMPLE_STORE_DETAILS = Map.of(
            1245620, sampleDetails(
                    "ELDEN RING",
                    "Explore a vast fantasy realm, master varied combat, and uncover the mystery of the fractured Elden Ring.",
                    "An exiled Tarnished journeys across the Lands Between, where ancient powers and dangerous rivals shape a broken realm.",
                    List.of("FromSoftware, Inc."),
                    List.of("FromSoftware, Inc.", "Bandai Namco Entertainment"),
                    List.of("Action", "RPG"),
                    "Feb 24, 2022",
                    "94",
                    "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/1245620/header.jpg",
                    List.of(
                            "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/1245620/ss_943bf6fe62352757d9070c1d33e50b92fe8539f1.1920x1080.jpg",
                            "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/1245620/ss_dcdac9e4b26ac0ee5248bfd2967d764fd00cdb42.1920x1080.jpg",
                            "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/1245620/ss_3c41384a24d86dddd58a8f61db77f9dc0bfda8b5.1920x1080.jpg",
                            "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/1245620/ss_e0316c76f8197405c1312d072b84331dd735d60b.1920x1080.jpg",
                            "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/1245620/ss_ef61b771ee6b269b1f0cb484233e07a0bfb5f81b.1920x1080.jpg",
                            "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/1245620/ss_b1b91299d7e4b94201ac840aa64de54d9f5cb7f3.1920x1080.jpg",
                            "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/1245620/ss_510a02cf3045e841e180f2b77fb87545e0c8b59d.1920x1080.jpg",
                            "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/1245620/ss_c494372930ca791bdc6221eca134f2270fb2cb9f.1920x1080.jpg"),
                    "https://www.eldenring.com/"),
            1086940, sampleDetails(
                    "BALDUR'S GATE 3",
                    "Gather a party, shape your own story, and make consequential choices in a fantasy role-playing adventure.",
                    "A strange power is growing inside you. Travel through the Forgotten Realms, build alliances, and decide what your companions become.",
                    List.of("Larian Studios"),
                    List.of("Larian Studios"),
                    List.of("Adventure", "RPG", "Strategy"),
                    "Aug 3, 2023",
                    "96",
                    "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/1086940/48a2fcbda8565bb45025e98fd8ebde8a7203f6a0/header.jpg",
                    List.of(
                            "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/1086940/ss_c73bc54415178c07fef85f54ee26621728c77504.1920x1080.jpg",
                            "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/1086940/ss_73d93bea842b93914d966622104dcb8c0f42972b.1920x1080.jpg",
                            "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/1086940/ss_cf936d31061b58e98e0c646aee00e6030c410cda.1920x1080.jpg",
                            "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/1086940/ss_b6a6ee6e046426d08ceea7a4506a1b5f44181543.1920x1080.jpg",
                            "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/1086940/ss_6b8faba0f6831a406ce015648958da9612d14dbb.1920x1080.jpg",
                            "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/1086940/ss_8fc5eba770b4a1639b31666908bdd2bbc1aa2ae4.1920x1080.jpg",
                            "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/1086940/ss_31c13d137706fb4d9a4210513274a3ed9c3c7c96.1920x1080.jpg",
                            "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/1086940/ss_0efa1a469a37beeb4fd0cb8e16dc99bd36357dc4.1920x1080.jpg"),
                    "https://baldursgate3.game/"),
            1145360, sampleDetails(
                    "HADES",
                    "Fight your way out of the Underworld in a fast-paced action adventure shaped by each escape attempt.",
                    "As the prince of the dead, defy the gods of the Underworld, meet its restless inhabitants, and grow stronger with every run.",
                    List.of("Supergiant Games"),
                    List.of("Supergiant Games"),
                    List.of("Action", "Indie", "RPG"),
                    "Sep 17, 2020",
                    "93",
                    "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/1145360/header.jpg",
                    List.of(
                            "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/1145360/ss_c0fed447426b69981cf1721756acf75369801b31.1920x1080.jpg",
                            "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/1145360/ss_8a9f0953e8a014bd3df2789c2835cb787cd3764d.1920x1080.jpg",
                            "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/1145360/ss_68300459a8c3daacb2ec687adcdbf4442fcc4f47.1920x1080.jpg",
                            "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/1145360/ss_bcb499a0dd001f4101823f99ec5094d2872ba6ee.1920x1080.jpg",
                            "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/1145360/ss_8e07e477fa7ff2f88c8984bc89b9652a655da0e9.1920x1080.jpg",
                            "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/1145360/ss_34e6660705cfe47d2b2f95189c37f7cb77f75ca6.1920x1080.jpg",
                            "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/1145360/ss_217b70678a2eea71a974fba1a4cd8baa660581bb.1920x1080.jpg",
                            "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/1145360/ss_5e52844b891b54608eb51a850d6b53313eeed0f7.1920x1080.jpg"),
                    "https://www.supergiantgames.com/games/hades/"),
            1091500, sampleDetails(
                    "CYBERPUNK 2077",
                    "Build a future in Night City through a story-driven open-world role-playing adventure.",
                    "Take the role of V, a mercenary in a city of competing powers, and carve out a path through its neon-lit streets.",
                    List.of("CD PROJEKT RED"),
                    List.of("CD PROJEKT RED"),
                    List.of("RPG"),
                    "Dec 9, 2020",
                    "86",
                    "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/1091500/48a93d6445a67520ea49833c93dae8f2e68fc540/header_alt_assets_9.jpg",
                    List.of(
                            "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/1091500/ss_2f649b68d579bf87011487d29bc4ccbfdd97d34f.1920x1080.jpg",
                            "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/1091500/900f9bda156599fcd235f08ffb64667f9baa1afe/ss_900f9bda156599fcd235f08ffb64667f9baa1afe.1920x1080.jpg",
                            "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/1091500/f678ed77c2fe7060ac9c64e32e1472e3ec3ab7dc/ss_f678ed77c2fe7060ac9c64e32e1472e3ec3ab7dc.1920x1080.jpg",
                            "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/1091500/0ed9487e305983d60646ba163a3d8970efb6b347/ss_0ed9487e305983d60646ba163a3d8970efb6b347.1920x1080.jpg",
                            "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/1091500/ss_0e64170751e1ae20ff8fdb7001a8892fd48260e7.1920x1080.jpg",
                            "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/1091500/f39ac45fd0d29c687b0c822b704f93a0764ce3e0/ss_f39ac45fd0d29c687b0c822b704f93a0764ce3e0.1920x1080.jpg",
                            "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/1091500/ss_af2804aa4bf35d4251043744412ce3b359a125ef.1920x1080.jpg",
                            "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/1091500/ss_7924f64b6e5d586a80418c9896a1c92881a7905b.1920x1080.jpg"),
                    "https://www.cyberpunk.net/"),
            1593500, sampleDetails(
                    "GOD OF WAR",
                    "A father and son cross a dangerous mythic wilderness in a story-driven action adventure.",
                    "In a land shaped by Norse myth, Kratos and Atreus face hostile creatures while learning how to trust one another.",
                    List.of("Santa Monica Studio", "Jetpack Interactive"),
                    List.of("PlayStation Publishing LLC"),
                    List.of("Action", "Adventure", "RPG"),
                    "Jan 14, 2022",
                    "93",
                    "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/1593500/header.jpg",
                    List.of(
                            "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/1593500/ss_6eccc970b5de2943546d93d319be1b5c0618f21b.1920x1080.jpg",
                            "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/1593500/ss_f1bff24d3967a21d303d95e11ed892e3d9113057.1920x1080.jpg",
                            "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/1593500/ss_3670ba72c7e3e9c3c3225547ef2c1053504e62b8.1920x1080.jpg",
                            "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/1593500/ss_93a3ca63aa2cd8c675bbb6430324ee3f2d44b845.1920x1080.jpg",
                            "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/1593500/ss_1bd99270dcbd4ff9fe9c94b0d9c8ffc50ebb42c7.1920x1080.jpg",
                            "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/1593500/ss_0858b868ea51d53f73bd805ba7382f027dd33dca.1920x1080.jpg",
                            "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/1593500/ss_1351cb512d008f7e47fc50b74197f4f8eb6f3419.1920x1080.jpg",
                            "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/1593500/ss_8db3de5b5d611e50945268848de2889e1ed4ba84.1920x1080.jpg"),
                    "https://www.playstation.com/games/god-of-war/"),
            367520, sampleDetails(
                    "HOLLOW KNIGHT",
                    "Descend into a hand-drawn underground kingdom filled with hidden paths, strange characters, and demanding combat.",
                    "Explore Hallownest at your own pace, uncover its buried history, and develop new skills to reach forgotten places.",
                    List.of("Team Cherry"),
                    List.of("Team Cherry"),
                    List.of("Action", "Adventure", "Indie"),
                    "Feb 24, 2017",
                    "87",
                    "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/367520/3c3489495136b26b34f8a9543c7f5645b99d388c/header.jpg",
                    List.of(
                            "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/367520/ss_5384f9f8b96a0b9934b2bc35a4058376211636d2.1920x1080.jpg",
                            "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/367520/ss_d5b6edd94e77ba6db31c44d8a3c09d807ab27751.1920x1080.jpg",
                            "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/367520/ss_a81e4231cc8d55f58b51a4a938898af46503cae5.1920x1080.jpg",
                            "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/367520/ss_62e10cf506d461e11e050457b08aa0e2a1c078d0.1920x1080.jpg",
                            "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/367520/ss_bd76bd88bc5334ee56ae3d5f0d8dec4455e8e3b8.1920x1080.jpg",
                            "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/367520/ss_33a645903d6dd9beec39f272a3daf57174a6cc26.1920x1080.jpg",
                            "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/367520/ss_47f3523dbea462aff2ca4bc9f605faaf80a792b2.1920x1080.jpg",
                            "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/367520/ss_92c7e8f34c00bdb455070ecdd5b746f0d2f6d808.1920x1080.jpg"),
                    "https://www.hollowknight.com/"));

    private final RestClient restClient = RestClient.create();
    private final String apiKey;
    private final int minimumPlaytimeMinutes;

    public SteamLibraryService(@Value("${steam.api-key:}") String apiKey,
            @Value("${app.minimum-playtime-minutes:60}") int minimumPlaytimeMinutes) {
        this.apiKey = apiKey;
        this.minimumPlaytimeMinutes = minimumPlaytimeMinutes;
    }

    public boolean isConfigured() {
        return !apiKey.isBlank();
    }

    public List<OwnedGame> getOwnedGames(String steamId) {
        if (apiKey.isBlank()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Steam API key is not configured");
        }
        SteamResponse response;
        try {
            response = restClient.get()
                    .uri("https://api.steampowered.com/IPlayerService/GetOwnedGames/v0001/?key={key}&steamid={steamId}&include_appinfo=true&include_played_free_games=true&format=json", apiKey, steamId)
                    .retrieve().body(SteamResponse.class);
        } catch (Exception exception) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Steam library could not be checked", exception);
        }
        if (response == null || response.response() == null || response.response().games() == null) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Steam library is private or unavailable");
        }
        return response.response().games();
    }

    public List<OwnedGame> getVerifiedGames(List<OwnedGame> ownedGames) {
        return ownedGames.stream()
                .filter(game -> game.playtimeForever() >= minimumPlaytimeMinutes)
                .toList();
    }

    public PlayerGameStats getPlayerGameStats(String steamId, int appId) {
        if (apiKey.isBlank()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Steam API key is not configured");
        }
        try {
            PlayerStatsResponse response = restClient.get()
                    .uri("https://api.steampowered.com/ISteamUserStats/GetUserStatsForGame/v0002/?appid={appId}&key={key}&steamid={steamId}",
                            appId, apiKey, steamId)
                    .retrieve().body(PlayerStatsResponse.class);
            if (response == null || response.playerstats() == null || response.playerstats().stats() == null) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Steam stats are unavailable for this game");
            }
            List<PlayerStat> stats = response.playerstats().stats();
            List<PlayerAchievement> achievements = response.playerstats().achievements() == null
                    ? List.of() : response.playerstats().achievements();
            return new PlayerGameStats(stats, achievements);
        } catch (ResponseStatusException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Steam stats are private or unavailable for this game", exception);
        }
    }

    public SteamStoreDetails getStoreDetails(int appId) {
        SteamStoreDetails sampleDetails = SAMPLE_STORE_DETAILS.get(appId);
        if (sampleDetails != null) return sampleDetails;

        try {
            JsonNode response = restClient.get()
                    .uri("https://store.steampowered.com/api/appdetails?appids={appId}&cc=us&l=en", appId)
                    .retrieve().body(JsonNode.class);
            JsonNode result = response == null ? null : response.path(Integer.toString(appId));
            if (result == null || !result.path("success").asBoolean(false)) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Steam store details are unavailable");
            }
            JsonNode data = result.path("data");
            List<String> genres = new ArrayList<>();
            data.path("genres").forEach(item -> genres.add(item.path("description").asText()));
            List<String> developers = new ArrayList<>();
            data.path("developers").forEach(item -> developers.add(item.asText()));
            List<String> publishers = new ArrayList<>();
            data.path("publishers").forEach(item -> publishers.add(item.asText()));
            List<String> screenshots = new ArrayList<>();
            data.path("screenshots").forEach(item -> screenshots.add(item.path("path_full").asText()));
            String metacriticScore = data.path("metacritic").path("score").asText("");
            return new SteamStoreDetails(
                    data.path("name").asText(""),
                    data.path("short_description").asText(""),
                    data.path("about_the_game").asText(""),
                    developers, publishers, genres,
                    data.path("release_date").path("date").asText(""),
                    metacriticScore,
                    data.path("header_image").asText(""), screenshots,
                    data.path("website").asText(""),
                    data.path("is_free").asBoolean(false));
        } catch (ResponseStatusException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Steam store details could not be loaded", exception);
        }
    }

    private static SteamStoreDetails sampleDetails(String name, String shortDescription, String description,
            List<String> developers, List<String> publishers, List<String> genres, String releaseDate,
            String metacriticScore, String headerImage, List<String> screenshots, String website) {
        return new SteamStoreDetails(name, shortDescription, description, developers, publishers, genres,
                releaseDate, metacriticScore, headerImage, screenshots, website, false);
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record OwnedGame(@JsonProperty("appid") int appId, String name,
            @JsonProperty("playtime_forever") int playtimeForever) { }
    public record SteamStoreDetails(String name, String shortDescription, String description,
            List<String> developers, List<String> publishers, List<String> genres, String releaseDate,
            String metacriticScore, String headerImage, List<String> screenshots, String website, boolean free) { }
    public record PlayerGameStats(List<PlayerStat> stats, List<PlayerAchievement> achievements) { }
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record PlayerStat(String name, long value) { }
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record PlayerAchievement(String apiname, boolean achieved, long unlocktime) { }
    @JsonIgnoreProperties(ignoreUnknown = true)
    private record SteamResponse(SteamGames response) { }
    @JsonIgnoreProperties(ignoreUnknown = true)
    private record SteamGames(List<OwnedGame> games) { }
    @JsonIgnoreProperties(ignoreUnknown = true)
    private record PlayerStatsResponse(PlayerStats playerstats) { }
    @JsonIgnoreProperties(ignoreUnknown = true)
    private record PlayerStats(List<PlayerStat> stats, List<PlayerAchievement> achievements) { }
}
