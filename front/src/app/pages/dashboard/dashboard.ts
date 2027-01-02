import { DecimalPipe, formatDate } from '@angular/common';
import { Component, computed, inject, LOCALE_ID } from '@angular/core';
import { RouterLink } from '@angular/router';
import { DashboardApi } from '../../dashboard/dashboard-api';
import { Status, STATUSES } from '../../library/library-entry';
import { Bar, BarTable } from '../../shared/bar-table/bar-table';

@Component({
  imports: [BarTable, DecimalPipe, RouterLink],
  selector: 'app-dashboard',
  templateUrl: './dashboard.html',
})
export class Dashboard {
  private readonly locale = inject(LOCALE_ID);

  protected readonly dashboard = inject(DashboardApi).get();

  private readonly data = computed(() =>
    this.dashboard.hasValue() ? this.dashboard.value() : undefined,
  );

  /** Each status opens the library with its filter */
  protected readonly statusBars = computed<Bar[]>(() =>
    Object.entries(STATUSES).map(([status, label]) => ({
      label,
      value: this.data()?.byStatus[status as Status] ?? 0,
      query: { statut: status },
    })),
  );

  protected readonly monthBars = computed<Bar[]>(() =>
    (this.data()?.finishedByMonth ?? []).map(({ month, count }) => ({
      label: formatDate(`${month}-01`, 'MMMM y', this.locale),
      value: count,
    })),
  );

  protected readonly total = computed(() => sum(this.statusBars()));
  protected readonly finishedInYear = computed(() => sum(this.monthBars()));
}

function sum(bars: Bar[]): number {
  return bars.reduce((total, bar) => total + bar.value, 0);
}
