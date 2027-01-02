package io.github.john7440.ludopass.dashboard;

import io.github.john7440.ludopass.library.LibraryEntry;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * The database does the sums: the games are never loaded one by one
 */
public interface DashboardRepository extends Repository<LibraryEntry, Long> {

    @Query("""
            select new io.github.john7440.ludopass.dashboard.StatusCount(e.status, count(e))
            from LibraryEntry e
            where e.user.username = :username
            group by e.status""")
    List<StatusCount> countByStatus(String username);

    @Query("""
            select new io.github.john7440.ludopass.dashboard.Totals(sum(e.hoursPlayed), avg(e.rating))
            from LibraryEntry e
            where e.user.username = :username""")
    Totals getTotals(String username);

    // generate_series gives the twelve months, so a month without any finished game is there with zero
    @Query(nativeQuery = true, value = """
            select to_char(months.first_day, 'YYYY-MM') as month, count(e.id) as finished
            from generate_series(
                    date_trunc('month', cast(:today as timestamp)) - interval '11 months',
                    date_trunc('month', cast(:today as timestamp)),
                    interval '1 month') as months(first_day)
            left join library_entry e
                    on e.finished_on >= months.first_day
                    and e.finished_on < months.first_day + interval '1 month'
                    and e.user_id = (select u.id from app_user u where u.username = :username)
            group by months.first_day
            order by months.first_day""")
    List<MonthRow> countFinishedByMonth(String username, LocalDate today);

    interface MonthRow {
        String getMonth();
        Long getFinished();
    }
}
