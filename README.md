# Valhalla Requiem

Valhalla Requiem is a curated game hall with hand-written descriptions and anonymous reviews. Its catalog is hard-coded in `src/games.js`; the site does not require Steam sign-in, Steam Web API keys, or external game-data APIs.

## Run the website

Prerequisites: Node.js 20+ and npm.

```powershell
npm install
npm run dev
```

Open the local URL printed by Vite (normally `http://localhost:5173`). Game details are bundled with the frontend, so the catalog works without starting the Java backend.

## Catalog and images

The 20 curated games, descriptions, categories, and image URLs are maintained in `src/games.js`. Artwork is loaded from Steam's public static image CDN; it does not use a Steam API key. Image availability therefore requires an internet connection.

## Anonymous reviews

Reviews do not request a name or account. The browser stores a random anonymous reviewer ID and review locally. If the optional Spring Boot backend is running, reviews are also stored in PostgreSQL and can contribute to the hall score. If it is unavailable, the review remains in that browser's local storage.

To run the optional backend, start PostgreSQL with `docker compose up -d postgres`, then run `mvn spring-boot:run` from `backend`. The Vite development server proxies the app's own `/api` requests to `http://localhost:8080`. No external API keys are needed.

Do not open `index.html` with VS Code Live Server. Vite is required to build and serve the React application.
