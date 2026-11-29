# Valhalla Requiem

Valhalla Requiem is a curated game hall with hand-written descriptions and anonymous reviews. Its 100-game catalog is hard-coded in `src/games.json` and shared by the frontend and Spring Boot backend; the site does not require Steam sign-in, Steam Web API keys, or external game-data APIs.

## Run the website

Prerequisites: Node.js 20+ and npm.

```powershell
npm install
npm run dev
```

Open the local URL printed by Vite (normally `http://localhost:5173`). Game details are bundled with the frontend, so the catalog works without starting the Java backend.

## Catalog and images

The 100 curated games, descriptions, categories, and image URLs are bundled with the frontend and seeded into the backend database when missing. Artwork and screenshots load from Steam's public static image CDN; they do not use a Steam API key. Image availability therefore requires an internet connection.

## Anonymous reviews

Reviews do not request a name or account. Each browser stores a random anonymous reviewer ID and may submit one review per game; submitted reviews cannot be edited or submitted again from that browser. With the optional Spring Boot backend running, PostgreSQL enforces the one-review rule for that ID across sessions. Without the backend, local storage enforces it in that browser. Since there is no sign-in, clearing the reviewer ID or using another browser/device can create a new identity; guaranteeing one review per real person would require accounts or another identity check.

To run the optional backend, start PostgreSQL with `docker compose up -d postgres`, then run `mvn spring-boot:run` from `backend`. The Vite development server proxies the app's own `/api` requests to `http://localhost:8080`. No external API keys are needed.

Do not open `index.html` with VS Code Live Server. Vite is required to build and serve the React application.
