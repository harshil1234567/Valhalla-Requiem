package com.valhalla.requiem.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class SteamLibraryServiceTest {
    private final SteamLibraryService service = new SteamLibraryService("", 60);

    @Test
    void keepsOnlyGamesAtOrAboveTheReviewPlaytimeThreshold() {
        List<SteamLibraryService.OwnedGame> games = List.of(
                new SteamLibraryService.OwnedGame(440, "Team Fortress 2", 59),
                new SteamLibraryService.OwnedGame(570, "Dota 2", 60),
                new SteamLibraryService.OwnedGame(730, "Counter-Strike 2", 120));

        assertEquals(List.of(games.get(1), games.get(2)), service.getVerifiedGames(games));
    }

    @Test
    void suppliesOfflineStoreDetailsAndScreenshotsForEverySampleGame() {
        List<Integer> sampleAppIds = List.of(1245620, 1086940, 1145360, 1091500, 1593500, 367520);

        for (int appId : sampleAppIds) {
            SteamLibraryService.SteamStoreDetails details = service.getStoreDetails(appId);

            assertNotNull(details);
            assertFalse(details.name().isBlank());
            assertFalse(details.description().isBlank());
            assertTrue(details.headerImage().startsWith("https://"));
            assertEquals(8, details.screenshots().size());
            assertTrue(details.screenshots().stream().allMatch(url -> url.startsWith("https://")));
        }
    }
}
