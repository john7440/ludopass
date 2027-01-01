import { ParamMap, Params } from '@angular/router';
import { Platform, PLATFORMS, Status, STATUSES } from './library-entry';

export const SORTS = {
  TITLE: 'Titre',
  RATING: 'Note',
  ADDED: "Date d'ajout",
};

export type LibrarySort = keyof typeof SORTS;

/** What the player looks for. It lives in the address of the page, so it can be reloaded or shared */
export interface LibraryQuery {
  title: string;
  status: Status | '';
  platform: Platform | '';
  sort: LibrarySort;
  page: number;
}

/** Ignores the unknown values, because anyone can type anything in the address bar */
export function readQuery(params: ParamMap): LibraryQuery {
  const page = Number(params.get('page'));
  return {
    title: (params.get('titre') ?? '').slice(0, 200),
    status: knownKey(STATUSES, params.get('statut')) ?? '',
    platform: knownKey(PLATFORMS, params.get('plateforme')) ?? '',
    sort: knownKey(SORTS, params.get('tri')) ?? 'TITLE',
    page: Number.isInteger(page) && page > 1 ? page - 1 : 0,
  };
}

/** Leaves out the default values, to keep the address short */
export function writeQuery(query: LibraryQuery): Params {
  return {
    titre: query.title || null,
    statut: query.status || null,
    plateforme: query.platform || null,
    tri: query.sort === 'TITLE' ? null : query.sort,
    page: query.page > 0 ? query.page + 1 : null,
  };
}

function knownKey<T extends object>(labels: T, key: string | null): keyof T | null {
  return key !== null && Object.hasOwn(labels, key) ? (key as keyof T) : null;
}
