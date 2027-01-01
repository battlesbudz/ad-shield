package dnsfilter;

import org.junit.Test;
import java.util.*;
import static org.junit.Assert.*;

public class XRayStoreTest {
    @Test public void categoriesPreferKnownBadThenMapThenBlocked(){assertEquals("known-bad",XRayStore.category(true,"ads",true));assertEquals("trackers",XRayStore.category(false,"trackers",true));assertEquals("ads",XRayStore.category(false,null,true));assertEquals("unknown",XRayStore.category(false,null,false));}
    @Test public void companyUsesLongestSuffixAndLabelBoundary(){Map<String,String> m=new HashMap<String,String>();m.put("example.com","Example");m.put("ads.example.com","Specific");assertEquals("Specific",XRayStore.company("x.ads.example.com",m));assertEquals("Example",XRayStore.company("example.com",m));assertNull(XRayStore.company("notexample.com",m));}
    @Test public void companyUsesLabelStripAndRejectsSharedHosts(){Map<String,String> m=new HashMap<String,String>();m.put("google.com","Google");m.put("doubleclick.net","Google|ads");m.put("cloudfront.net","Wrong");m.put("s3.amazonaws.com","Wrong");m.put("github.io","Wrong");assertNull(XRayStore.company("notgoogle.com",m));assertNull(XRayStore.company("google.com.evil.com",m));assertEquals("Google|ads",XRayStore.company("ADS.DOUBLECLICK.NET.",m));assertNull(XRayStore.company("x.cloudfront.net",m));assertNull(XRayStore.company("bucket.s3.amazonaws.com",m));assertNull(XRayStore.company("user.github.io",m));}
    @Test public void installedAppsFollowRecordedAppsInExistingOrder(){XRayStore s=new XRayStore();s.record("second","x.test","unknown",null,null,false,1);s.record("first","y.test","unknown",null,null,false,1);List<XRayStore.App> apps=s.snapshot(1);List<String> merged=XRayStore.appPackages(apps,Arrays.asList("zero","second","other"));assertEquals(apps.get(0).packageName,merged.get(0));assertEquals(apps.get(1).packageName,merged.get(1));assertEquals("zero",merged.get(2));assertEquals("other",merged.get(3));}
    @Test public void retentionIsLazyAndPrunesOldRows(){XRayStore s=new XRayStore();s.record("app","old.test","unknown",null,null,false,1);s.record("app","new.test","ads",null,null,true,100);assertEquals(2,s.snapshot(100).get(0).total());assertEquals(1,s.snapshot(XRayStore.RETENTION+50).get(0).total());}
    @Test public void retentionSubtractsEachRecordedCategory(){XRayStore s=new XRayStore();s.record("app","changing.test","unknown",null,null,false,1);s.record("app","changing.test","ads",null,null,true,100);s.record("app","recent.test","trackers",null,null,false,300);XRayStore.App a=s.snapshot(XRayStore.RETENTION+200).get(0);assertEquals(0,a.unknown);assertEquals(0,a.ads);assertEquals(1,a.trackers);}
    @Test public void digestAndExportArePlainAndTransparent(){XRayStore s=new XRayStore();s.record("pkg.game","bad.test","known-bad",null,"stalkerware-indicators",true,1234);s.record("pkg.game","open.test","unknown",null,null,false,1235);XRayStore.App a=s.snapshot(1235).get(0);assertEquals("Today: 1 apps, 1 blocked, 1 unknown, 1 known-bad",XRayStore.digest(Collections.singletonList(a)));String text=XRayStore.export(a);assertTrue(text.contains("bad.test"));assertTrue(text.contains("blocked | list: stalkerware-indicators"));assertTrue(text.contains("reason to look, not an accusation"));}
    @Test public void lastSeenDoesNotMoveBackwardWithClock(){XRayStore s=new XRayStore();s.record("app","x.test","ads",null,null,true,100);s.record("app","x.test","ads",null,null,true,50);assertEquals(100,s.snapshot(100).get(0).domains.get(0).lastSeen);}
    @Test public void serializesMuteCountersAndDomains(){XRayStore s=new XRayStore();s.record("app","x.test","ads","Google",null,true,5);s.mute("app",true);XRayStore c=XRayStore.deserialize(s.serialize());XRayStore.App a=c.snapshot(5).get(0);assertTrue(a.muted);assertEquals("Google",a.domains.get(0).company);assertEquals(1,a.ads);}
    @Test public void todayCountersUseLocalDayNotUtcDay(){
        TimeZone original=TimeZone.getDefault();
        TimeZone eastern=TimeZone.getTimeZone("America/New_York");
        try{
            TimeZone.setDefault(eastern);
            long evening=localTime(eastern,2026,Calendar.DECEMBER,31,18,57);
            long afterUtcMidnight=localTime(eastern,2026,Calendar.DECEMBER,31,19,5);
            long afterLocalMidnight=localTime(eastern,2027,Calendar.JANUARY,1,0,5);
            assertEquals(XRayStore.localDay(evening,eastern),XRayStore.localDay(afterUtcMidnight,eastern));
            assertEquals(XRayStore.localDay(evening,eastern)+1,XRayStore.localDay(afterLocalMidnight,eastern));
            XRayStore s=new XRayStore();
            s.record("app","ads.test","ads",null,null,true,evening);
            s.record("app","open.test","unknown",null,null,false,evening);
            XRayStore.App sameEvening=s.snapshot(afterUtcMidnight).get(0);
            assertEquals(1,sameEvening.todayAds);
            assertEquals(1,sameEvening.todayUnknown);
            assertEquals(1,sameEvening.todayBlocked);
            assertEquals("Today: 1 apps, 1 blocked, 1 unknown, 0 known-bad",XRayStore.digest(Collections.singletonList(sameEvening)));
            XRayStore.App nextDay=s.snapshot(afterLocalMidnight).get(0);
            assertEquals(0,nextDay.todayAds);
            assertEquals(0,nextDay.todayUnknown);
            assertEquals(0,nextDay.todayBlocked);
            assertEquals(1,nextDay.ads);
            assertEquals(1,nextDay.unknown);
            assertEquals(2,nextDay.total());
        }finally{
            TimeZone.setDefault(original);
        }
    }
    private static long localTime(TimeZone zone,int year,int month,int day,int hour,int minute){
        Calendar c=Calendar.getInstance(zone);
        c.clear();
        c.set(year,month,day,hour,minute,0);
        return c.getTimeInMillis();
    }
}
