    package com.valhalla.requiem.service;

    import com.fasterxml.jackson.core.type.TypeReference;
    import com.fasterxml.jackson.databind.ObjectMapper;
    import com.valhalla.requiem.domain.Game;
    import com.valhalla.requiem.domain.Review;
    import com.valhalla.requiem.repository.GameRepository;
    import com.valhalla.requiem.repository.ReviewRepository;
    import java.io.IOException;
    import java.io.InputStream;
    import java.util.List;
    import java.util.Map;
    import java.util.stream.Collectors;
    import org.springframework.boot.CommandLineRunner;
    import org.springframework.core.io.ResourceLoader;
    import org.springframework.stereotype.Component;

    @Component
    public class CatalogSeeder implements CommandLineRunner {
        private static final TypeReference<List<CatalogEntry>> CATALOG_TYPE = new TypeReference<>() { };

        private final GameRepository games;
        private final ReviewRepository reviews;
        private final ObjectMapper objectMapper;
        private final ResourceLoader resourceLoader;

        public CatalogSeeder(GameRepository games, ReviewRepository reviews, ObjectMapper objectMapper, ResourceLoader resourceLoader) {
            this.games = games;
            this.reviews = reviews;
            this.objectMapper = objectMapper;
            this.resourceLoader = resourceLoader;
        }

        @Override
        public void run(String... args) {
            Map<String, Game> existingGames = games.findAll().stream()
                    .collect(Collectors.toMap(Game::getId, game -> game));
            Map<String, List<Review>> reviewsByGame = reviews.findAll().stream()
                    .collect(Collectors.groupingBy(Review::getGameId));
            List<Game> catalog = loadCatalog().stream()
                    .map(entry -> {
                        Game game = existingGames.getOrDefault(entry.id(), new Game(entry.id(), entry.name(),
                                entry.studio(), entry.genre(), entry.score(), entry.reviews(), entry.year(),
                                entry.appId(), entry.art(), entry.cover(), entry.excerpt(), entry.description(),
                                entry.featured(), entry.platforms()));
                        List<Review> gameReviews = reviewsByGame.getOrDefault(entry.id(), List.of());
                        int score = gameReviews.isEmpty() ? 0
                                : (int) Math.round(gameReviews.stream().mapToInt(Review::getRating).average().orElse(0) * 10);
                        game.setRatingSummary(gameReviews.size(), score);
                        return game;
                    })
                    .toList();
            games.saveAll(catalog);
        }

        private List<CatalogEntry> loadCatalog() {
            try (InputStream input = resourceLoader.getResource("classpath:catalog/games.json").getInputStream()) {
                return objectMapper.readValue(input, CATALOG_TYPE);
            } catch (IOException exception) {
                throw new IllegalStateException("Could not load the bundled game catalog", exception);
            }
        }

        private record CatalogEntry(String id, String name, String studio, String genre, int score,
                long reviews, int year, String appId, List<String> platforms, boolean featured,
                String art, String cover, String excerpt, String description, List<String> screenshots) { }
    }
