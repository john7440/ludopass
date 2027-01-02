package io.github.john7440.ludopass.dashboard;

import io.github.john7440.ludopass.library.Status;

import java.util.List;
import java.util.Map;

public record DashboardResponse(Map<Status, Long> byStatus, long hoursPlayed, Double averageRating, List<Month> finishedByMonth) {

    /**
     * The month is written like 2027-01
     */
    public record Month(String month, long count) {
    }
}
