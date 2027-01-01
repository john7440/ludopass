export interface Game {
  id: number;
  title: string;
  releaseDate: string | null;
  imageUrl: string | null;
}

/** A game found in IGDB, not yet in the catalogue */
export interface IgdbGame {
  igdbId: number;
  title: string;
  releaseDate: string | null;
  imageUrl: string | null;
}

export type GameRequest = Omit<Game, 'id'>;

/** One page of a list, as Spring Data sends it */
export interface Page<T> {
  content: T[];
  page: { size: number; number: number; totalElements: number; totalPages: number };
}

export type GamePage = Page<Game>;
