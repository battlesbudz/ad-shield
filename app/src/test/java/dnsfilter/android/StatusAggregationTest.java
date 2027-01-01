package dnsfilter.android;

import dnsfilter.XRayStore;
import org.junit.Test;
import java.util.Calendar;
import java.util.List;
import java.util.TimeZone;
import static org.junit.Assert.*;

public class StatusAggregationTest {
    @Test public void totalsAndLatestKnownBadAreAggregated() {
        XRayStore store = new XRayStore();
        store.record("game.one", "older.test", "known-bad", null, "list-a", true, 100);
        store.record("game.two", "newer.test", "known-bad", null, "list-b", false, 200);
        store.record("game.two", "ad.test", "ads", null, null, true, 201);
        List<XRayStore.App> apps = store.snapshot(201);

        StatusAggregation.Result result = StatusAggregation.from(apps);

        assertEquals(2, result.blockedToday);
        assertEquals(1, result.ads);
        assertEquals(0, result.trackers);
        assertEquals(0, result.unknown);
        assertEquals(2, result.knownBad);
        assertEquals("game.two", result.latestApp);
        assertEquals("newer.test", result.latestDomain);
        assertEquals(200, result.latestTime);
        assertEquals("list-b", result.latestList);
    }

    @Test public void blockedTodayAgreesWithXRayHeaderAcrossUtcMidnight() {
        TimeZone original = TimeZone.getDefault();
        TimeZone eastern = TimeZone.getTimeZone("America/New_York");
        try {
            TimeZone.setDefault(eastern);
            long evening = localTime(eastern, 2026, Calendar.DECEMBER, 31, 18, 57);
            long afterUtcMidnight = localTime(eastern, 2026, Calendar.DECEMBER, 31, 19, 5);
            long afterLocalMidnight = localTime(eastern, 2027, Calendar.JANUARY, 1, 0, 5);
            XRayStore store = new XRayStore();
            store.record("game.one", "ads.test", "ads", null, null, true, evening);

            List<XRayStore.App> apps = store.snapshot(afterUtcMidnight);
            assertEquals(1, StatusAggregation.from(apps).blockedToday);
            assertEquals("Today: 1 apps, 1 blocked, 0 unknown, 0 known-bad", XRayStore.digest(apps));

            List<XRayStore.App> nextDay = store.snapshot(afterLocalMidnight);
            assertEquals(0, StatusAggregation.from(nextDay).blockedToday);
            assertEquals("Today: 0 apps, 0 blocked, 0 unknown, 0 known-bad", XRayStore.digest(nextDay));
        } finally {
            TimeZone.setDefault(original);
        }
    }

    private static long localTime(TimeZone zone, int year, int month, int day, int hour, int minute) {
        Calendar c = Calendar.getInstance(zone);
        c.clear();
        c.set(year, month, day, hour, minute, 0);
        return c.getTimeInMillis();
    }
}
