package dnsfilter;

import java.util.*;

/** Removes the retired default list from a saved, aligned filter configuration. */
public final class FilterListMigration {
    private static final String[] KEYS={"filterAutoUpdateURL","filterAutoUpdateURL_IDs","filterAutoUpdateURL_categories","filterAutoUpdateURL_switchs"};
    private FilterListMigration(){}
    public static boolean removeRetired(Properties config){String[][] values=new String[KEYS.length][];int size=-1;for(int i=0;i<KEYS.length;i++){String raw=config.getProperty(KEYS[i]);if(raw==null)return false;values[i]=raw.split(";",-1);if(size<0)size=values[i].length;else if(size!=values[i].length)return false;for(String value:values[i])if(value.trim().isEmpty())return false;}int remove=-1;for(int i=0;i<size;i++)if("1Hosts-light".equals(values[1][i].trim())){if(remove>=0)return false;remove=i;}if(remove<0)return false;for(int k=0;k<KEYS.length;k++){StringBuilder b=new StringBuilder();for(int i=0;i<size;i++)if(i!=remove){if(b.length()>0)b.append(';');b.append(values[k][i]);}config.setProperty(KEYS[k],b.toString());}return true;}
}
