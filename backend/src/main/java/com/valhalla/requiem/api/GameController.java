    package com.valhalla.requiem.api;

    import com.valhalla.requiem.domain.Game;
    import com.valhalla.requiem.domain.Review;
    import com.valhalla.requiem.repository.GameRepository;
    import com.valhalla.requiem.repository.ReviewRepository;
    import java.util.List;
    import java.util.Map;
    import org.springframework.dao.DataIntegrityViolationException;
    import org.springframework.http.HttpStatus;
    import org.springframework.web.bind.annotation.GetMapping;
    import org.springframework.web.bind.annotation.PathVariable;
    import org.springframework.web.bind.annotation.PostMapping;
    import org.springframework.web.bind.annotation.RequestBody;
    import org.springframework.web.bind.annotation.RequestMapping;
    import org.springframework.web.bind.annotation.RestController;
    import org.springframework.web.server.ResponseStatusException;

    @RestController
    @RequestMapping("/api")
    public class GameController {
        private final GameRepository games;
        private final ReviewRepository reviews;

        public GameController(GameRepository games, ReviewRepository reviews) {
            this.games = games;
            this.reviews = reviews;
        }

        @GetMapping("/games")
        public List<Game> getGames() {
            return games.findAll();
        }

        @GetMapping("/games/{gameId}/details")
        public GameDetails getGameDetails(@PathVariable String gameId) {
            Game game = games.findById(gameId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Game not found"));
            return new GameDetails(game.getName(), game.getExcerpt(), game.getDescription(), game.getGenre(),
                    game.getYear(), game.getArt(), game.getCover(), game.getSteamAppId());
        }

        @GetMapping("/games/{gameId}/reviews")
        public List<PublicReview> getReviews(@PathVariable String gameId) {
            return reviews.findTop100ByGameIdOrderByCreatedAtDesc(gameId).stream()
                    .map(review -> new PublicReview(review.getRating(), review.getBody(), review.getCreatedAt()))
                    .toList();
        }

        @PostMapping("/games/{gameId}/reviews")
        public Map<String, String> createReview(@PathVariable String gameId, @RequestBody ReviewRequest request) {
            String reviewerId = request.reviewerId();
            if (reviewerId == null || !reviewerId.matches("[a-f0-9]{20}")) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "An anonymous reviewer ID is required");
            }
            if (gameId == null || !gameId.matches("[a-z0-9]+(?:-[a-z0-9]+)*")) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Game not found");
            }
            Game game = games.findById(gameId).orElse(null);
            if (reviews.existsByReviewerIdAndGameId(reviewerId, gameId)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "This browser has already reviewed this game");
            }
            try {
                reviews.saveAndFlush(new Review(reviewerId, gameId, request.rating(), request.body() == null ? "" : request.body().trim()));
            } catch (DataIntegrityViolationException exception) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "This browser has already reviewed this game", exception);
            }
            if (game != null) {
                game.addRating(request.rating());
                games.save(game);
            }
            return Map.of("status", "inscribed");
        }

        public record ReviewRequest(int rating, String body, String reviewerId) {
            public ReviewRequest {
                if (rating < 1 || rating > 10) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Rating must be between 1 and 10");
                if (body != null && body.length() > 1500) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Review is too long");
            }
        }

        public record GameDetails(String name, String shortDescription, String description, String genre,
                int releaseDate, String headerImage, String coverImage, String appId) { }

        public record PublicReview(int rating, String body, java.time.Instant createdAt) { }
    }
