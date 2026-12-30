package dnsfilter.android;

import dnsfilter.XRayStore;
import org.junit.Test;
import java.util.List;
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
}
