    package com.valhalla.requiem.service;

    import static org.junit.jupiter.api.Assertions.assertTrue;
    import static org.mockito.ArgumentMatchers.argThat;
    import static org.mockito.Mockito.verify;
    import static org.mockito.Mockito.when;

    import com.fasterxml.jackson.databind.ObjectMapper;
    import com.valhalla.requiem.domain.Game;
    import com.valhalla.requiem.repository.GameRepository;
    import java.util.HashSet;
    import org.junit.jupiter.api.Test;
    import org.junit.jupiter.api.extension.ExtendWith;
    import org.mockito.Mock;
    import org.mockito.junit.jupiter.MockitoExtension;
    import org.springframework.core.io.DefaultResourceLoader;

    @ExtendWith(MockitoExtension.class)
    class CatalogSeederTest {
        @Mock
        private GameRepository games;

        @Test
        void seedsAllHundredEntriesFromTheBundledCatalog() {
            when(games.existsById(org.mockito.ArgumentMatchers.anyString())).thenReturn(false);
            CatalogSeeder seeder = new CatalogSeeder(games, new ObjectMapper(), new DefaultResourceLoader());

            seeder.run();

            verify(games).saveAll(argThat(savedGames -> {
                HashSet<String> ids = new HashSet<>();
                savedGames.forEach(game -> ids.add(game.getId()));
                return ids.size() == 100
                        && ids.contains("elden-ring")
                        && ids.contains("counter-strike-2")
                        && ids.contains("titanfall-2");
            }));
        }

        @Test
        void doesNotSeedWhenCatalogResourceIsMissing() {
            CatalogSeeder seeder = new CatalogSeeder(games, new ObjectMapper(),
                    new DefaultResourceLoader(getClass().getClassLoader()) {
                        @Override
                        public org.springframework.core.io.Resource getResource(String location) {
                            return super.getResource("classpath:missing-games.json");
                        }
                    });

            IllegalStateException exception = org.junit.jupiter.api.Assertions.assertThrows(
                    IllegalStateException.class, () -> seeder.run());

            assertTrue(exception.getMessage().contains("bundled game catalog"));
        }
    }
