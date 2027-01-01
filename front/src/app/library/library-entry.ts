import { Game, Page } from '../games/game';

/** Same values as the enums of the API, in the order of the lists */
export const PLATFORMS = {
  PC: 'PC',
  PLAYSTATION: 'PlayStation',
  XBOX: 'Xbox',
  NINTENDO: 'Nintendo',
  MOBILE: 'Mobile',
  OTHER: 'Autre',
};

export const STATUSES = {
  WISHLIST: 'Envie',
  TO_PLAY: 'À jouer',
  PLAYING: 'En cours',
  FINISHED: 'Terminé',
  DROPPED: 'Abandonné',
};

export type Platform = keyof typeof PLATFORMS;
export type Status = keyof typeof STATUSES;

export interface LibraryEntry {
  id: number;
  game: Game;
  platform: Platform;
  status: Status;
  rating: number | null;
  hoursPlayed: number | null;
  finishedOn: string | null;
}

export type Progress = Pick<LibraryEntry, 'status' | 'rating' | 'hoursPlayed'>;

export interface LibraryEntryRequest {
  gameId: number;
  platform: Platform;
  status: Status;
}

export type LibraryPage = Page<LibraryEntry>;
