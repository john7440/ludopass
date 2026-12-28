export interface Game {
  id: number;
  title: string;
  releaseDate: string | null;
  imageUrl: string | null;
}

export type GameRequest = Omit<Game, 'id'>;

export interface GamePage {
  content: Game[];
  page: { size: number; number: number; totalElements: number; totalPages: number };
}
