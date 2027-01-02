import { httpResource, HttpResourceRef } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Status } from '../library/library-entry';

export interface DashboardData {
  byStatus: Record<Status, number>;
  hoursPlayed: number;
  averageRating: number | null;
  /** The last twelve months, written like 2027-01 */
  finishedByMonth: { month: string; count: number }[];
}

@Injectable({ providedIn: 'root' })
export class DashboardApi {
  get(): HttpResourceRef<DashboardData | undefined> {
    return httpResource<DashboardData>(() => '/api/dashboard');
  }
}
