package dnsfilter;

import org.junit.Test;
import java.util.*;
import static org.junit.Assert.*;

public class DoctorStoreTest {
    @Test public void scopedFixAndSubdomains(){DoctorStore s=new DoctorStore();s.startTempFix("game",Collections.singleton("Ads.Example"),0,1000);assertTrue(s.isAllowed("game","ads.example",1));assertTrue(s.isAllowed("game","X.ADS.EXAMPLE",1));assertFalse(s.isAllowed("other","ads.example",1));assertFalse(s.isAllowed("game","other.example",1));assertFalse(s.isAllowed(null,"ads.example",1));}
    @Test public void expiryKeepUndoAndReward(){DoctorStore s=new DoctorStore();s.startTempFix("a",Collections.singleton("x.test"),10,20);assertTrue(s.isAllowed("a","x.test",20));assertFalse(s.isAllowed("a","x.test",30));s.startTempFix("a",Collections.singleton("x.test"),40,20);s.keepTempFix();assertTrue(s.isAllowed("a","x.test",10000));s.startTempFix("a",Collections.singleton("z.test"),1,20);s.undoTempFix();assertFalse(s.isAllowed("a","z.test",2));s.startRewardPass("a",100,60);assertTrue(s.isBypassed("a",120));assertFalse(s.isBypassed("b",120));assertFalse(s.isBypassed("a",160));}
    @Test public void offerCapAndExclusion(){DoctorStore s=new DoctorStore();for(int i=0;i<30;i++)s.recordBlocked("a","h"+i+".test",i);s.recordBlocked("a","h0.test",40);Set<String>x=new HashSet<String>();x.add("h1.test");DoctorStore.Recent r=s.recentBlocked("a",50,x);assertEquals(25,r.domains.size());assertEquals(29,r.totalDistinct);assertEquals(1,r.excludedCount);for(DoctorStore.Domain d:r.domains)assertNotEquals("h1.test",d.host);}
    @Test public void serializationAndExpiredSession(){DoctorStore s=new DoctorStore();s.startTempFix("c",Collections.singleton("y.test"),0,100);s.keepTempFix();s.startTempFix("a",Collections.singleton("x.test"),0,10);s.startRewardPass("b",0,100);DoctorStore copy=DoctorStore.deserialize(s.serialize());assertTrue(copy.isAllowed("c","y.test",500));assertTrue(copy.isBypassed("b",5));assertFalse(copy.isAllowed("a","x.test",20));assertFalse(copy.isBypassed("b",101));}
    @Test public void eventRingIsCappedAndWindowPruned(){DoctorStore s=new DoctorStore();for(int i=0;i<2100;i++)s.recordBlocked("a","h.test",i);assertEquals(2000,s.recentBlocked("a",2100).domains.get(0).count);assertEquals(0,s.recentBlocked("a",16L*60L*1000L+2100).domains.size());}
}
