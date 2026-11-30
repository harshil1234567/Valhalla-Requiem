    package com.valhalla.requiem.service;

    import com.fasterxml.jackson.core.type.TypeReference;
    import com.fasterxml.jackson.databind.ObjectMapper;
    import com.valhalla.requiem.domain.Game;
    import com.valhalla.requiem.repository.GameRepository;
    import java.io.IOException;
    import java.io.InputStream;
    import java.util.List;
    import org.springframework.boot.CommandLineRunner;
    import org.springframework.core.io.ResourceLoader;
    import org.springframework.stereotype.Component;

    @Component
    public class CatalogSeeder implements CommandLineRunner {
        private static final TypeReference<List<CatalogEntry>> CATALOG_TYPE = new TypeReference<>() { };

        private final GameRepository games;
        private final ObjectMapper objectMapper;
        private final ResourceLoader resourceLoader;

        public CatalogSeeder(GameRepository games, ObjectMapper objectMapper, ResourceLoader resourceLoader) {
            this.games = games;
            this.objectMapper = objectMapper;
            this.resourceLoader = resourceLoader;
        }

        @Override
        public void run(String... args) {
            List<Game> catalog = loadCatalog().stream()
                    .map(entry -> new Game(entry.id(), entry.name(), entry.studio(), entry.genre(),
                            entry.score(), entry.reviews(), entry.year(), entry.appId(), entry.art(),
                            entry.cover(), entry.excerpt(), entry.description(), entry.featured(), entry.platforms()))
                    .toList();
            games.saveAll(catalog.stream().filter(game -> !games.existsById(game.getId())).toList());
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
