package io.github.john7440.ludopass.dashboard;

import io.github.john7440.ludopass.library.Status;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class DashboardService {

    private final DashboardRepository dashboardRepository;

    public DashboardService(DashboardRepository dashboardRepository) {
        this.dashboardRepository = dashboardRepository;
    }

    public DashboardResponse getDashboard(String username) {
        // The database only answers the statuses that are used: the others stay at zero
        Map<Status, Long> byStatus = new EnumMap<>(Status.class);
        for (Status status : Status.values()) {
            byStatus.put(status, 0L);
        }
        for (StatusCount line : dashboardRepository.countByStatus(username)) {
            byStatus.put(line.status(), line.count());
        }

        Totals totals = dashboardRepository.getTotals(username);
        long hoursPlayed = totals.hoursPlayed() == null ? 0 : totals.hoursPlayed();

        List<DashboardResponse.Month> finishedByMonth = dashboardRepository.countFinishedByMonth(username, LocalDate.now()).stream()
                .map(row -> new DashboardResponse.Month(row.getMonth(), row.getFinished())).toList();

        return new DashboardResponse(byStatus, hoursPlayed, totals.averageRating(), finishedByMonth);
    }
}
