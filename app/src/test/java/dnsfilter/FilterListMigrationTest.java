package dnsfilter;

import org.junit.Test;
import java.util.Properties;
import static org.junit.Assert.*;

public class FilterListMigrationTest {
    private Properties config(){Properties p=new Properties();p.setProperty("filterAutoUpdateURL","u0; u1; u2");p.setProperty("filterAutoUpdateURL_IDs","first; 1Hosts-light; last");p.setProperty("filterAutoUpdateURL_categories","c0; c1; c2");p.setProperty("filterAutoUpdateURL_switchs","false; true; false");return p;}
    @Test public void removesOnlyRetiredEntryAndKeepsOrderSwitches(){Properties p=config();assertTrue(FilterListMigration.removeRetired(p));assertEquals("u0; u2",p.getProperty("filterAutoUpdateURL"));assertEquals("first; last",p.getProperty("filterAutoUpdateURL_IDs"));assertEquals("c0; c2",p.getProperty("filterAutoUpdateURL_categories"));assertEquals("false; false",p.getProperty("filterAutoUpdateURL_switchs"));}
    @Test public void malformedListsRemainUntouched(){Properties p=config();p.setProperty("filterAutoUpdateURL_switchs","false; true");Properties before=(Properties)p.clone();assertFalse(FilterListMigration.removeRetired(p));assertEquals(before,p);}
}
