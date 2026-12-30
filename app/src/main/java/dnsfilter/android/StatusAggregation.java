package dnsfilter.android;

import dnsfilter.XRayStore;
import java.util.List;

/** Read-only totals exposed by the status provider. */
final class StatusAggregation {
    static final class Result {
        long blockedToday, ads, trackers, unknown, knownBad, latestTime;
        String latestApp, latestDomain, latestList;
    }

    static Result from(List<XRayStore.App> apps) {
        Result result = new Result();
        if (apps == null) return result;
        for (XRayStore.App app : apps) {
            result.blockedToday += app.todayBlocked;
            result.ads += app.ads;
            result.trackers += app.trackers;
            result.unknown += app.unknown;
            result.knownBad += app.knownBad;
            for (XRayStore.Domain domain : app.domains) {
                if ("known-bad".equals(domain.category)
                        && (result.latestDomain == null || domain.lastSeen > result.latestTime)) {
                    result.latestTime = domain.lastSeen;
                    result.latestApp = app.packageName;
                    result.latestDomain = domain.host;
                    result.latestList = domain.list;
                }
            }
        }
        return result;
    }
}
