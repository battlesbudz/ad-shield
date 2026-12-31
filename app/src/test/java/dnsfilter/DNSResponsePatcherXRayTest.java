package dnsfilter;

import org.junit.Test;
import java.util.*;
import static org.junit.Assert.*;

public class DNSResponsePatcherXRayTest {
    private static final class Stub implements DNSResponsePatcher.OwnerResolver {int records,resolves;public String resolve(){resolves++;return "game.pkg";}public String cached(){return null;}public void record(String pkg,String host,boolean blocked){assertEquals("game.pkg",pkg);assertEquals("blocked.example",host);assertTrue(blocked);records++;}}
    private byte[] query(){return new byte[]{0,1,1,0,0,1,0,0,0,0,0,0,7,'b','l','o','c','k','e','d',7,'e','x','a','m','p','l','e',0,0,1,0,1};}
    private void setup(Stub stub){DNSResponsePatcher.setDoctorStore(new DoctorStore());DNSResponsePatcher.init(Collections.singleton("blocked.example"),null);DNSResponsePatcher.setOwnerResolver(stub);}
    @Test public void localFilterRecordsBlockedWithoutResponsePatching(){Stub s=new Stub();setup(s);assertTrue(DNSResponsePatcher.filter("blocked.example",false));assertEquals(1,s.records);assertEquals(1,s.resolves);DNSResponsePatcher.clearOwner();DNSResponsePatcher.setDoctorStore(null);}
    @Test public void patchResponseDoesNotDoubleRecordSameFilteredHost(){Stub s=new Stub();setup(s);assertTrue(DNSResponsePatcher.filter("blocked.example",false));try{DNSResponsePatcher.patchResponse("client",query(),0);}catch(Exception e){throw new AssertionError(e);}assertEquals(1,s.records);DNSResponsePatcher.clearOwner();DNSResponsePatcher.setDoctorStore(null);}
}
