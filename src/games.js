import catalog from './games.json';

export const games = catalog;
export const categories = ['All sagas', ...new Set(games.map((game) => game.genre))];
