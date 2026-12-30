package dnsfilter.android;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import dnsfilter.XRayStore;

/** Read-only status interface for same-signature companion apps. */
public final class StatusProvider extends ContentProvider {
    private static final String[] COLUMNS = {"blocking", "blocked_today", "ads", "trackers", "unknown", "known_bad",
            "latest_known_bad_app", "latest_known_bad_domain", "latest_known_bad_time", "latest_known_bad_list"};

    @Override public boolean onCreate() { return true; }

    @Override public Cursor query(Uri uri, String[] projection, String selection, String[] selectionArgs, String sortOrder) {
        int blocking = 0;
        try { blocking = DNSFilterService.SERVICE != null ? 1 : 0; } catch (Throwable ignored) { }
        StatusAggregation.Result result = new StatusAggregation.Result();
        try {
            long now = System.currentTimeMillis();
            result = StatusAggregation.from(XRay.get(getContext()).snapshot(now));
        } catch (Throwable ignored) { }
        try {
            MatrixCursor cursor = new MatrixCursor(COLUMNS, 1);
            cursor.addRow(new Object[]{blocking, result.blockedToday, result.ads, result.trackers, result.unknown,
                    result.knownBad, result.latestApp, result.latestDomain, result.latestTime, result.latestList});
            return cursor;
        } catch (Throwable ignored) {
            MatrixCursor cursor = new MatrixCursor(COLUMNS, 1);
            cursor.addRow(new Object[]{blocking, 0L, 0L, 0L, 0L, 0L, null, null, 0L, null});
            return cursor;
        }
    }

    @Override public String getType(Uri uri) { return "vnd.android.cursor.item/vnd.app.adshield.status"; }
    @Override public Uri insert(Uri uri, ContentValues values) { throw new UnsupportedOperationException(); }
    @Override public int update(Uri uri, ContentValues values, String selection, String[] selectionArgs) { throw new UnsupportedOperationException(); }
    @Override public int delete(Uri uri, String selection, String[] selectionArgs) { throw new UnsupportedOperationException(); }
}
