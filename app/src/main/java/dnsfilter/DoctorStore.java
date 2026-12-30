package dnsfilter;

import java.util.*;

/** Small synchronized store for per-app temporary and kept exceptions. */
public final class DoctorStore {
    public static final int MAX_EVENTS = 2000, MAX_OFFERED_DOMAINS = 25;
    private static final long WINDOW = 15L * 60L * 1000L;
    private static final class Event { String pkg, host; long time; Event(String p,String h,long t){pkg=p;host=h;time=t;} }
    public static final class Domain { public final String host; public final int count; public final long lastTime; Domain(String h,int c,long t){host=h;count=c;lastTime=t;} }
    public static final class Recent { public final List<Domain> domains; public final int totalDistinct, excludedCount; Recent(List<Domain>d,int n,int e){domains=d;totalDistinct=n;excludedCount=e;} }
    public static final class TempSession { public final String packageName; public final Set<String> domains; public final long expiryMillis; TempSession(String p,Set<String>d,long e){packageName=p;domains=Collections.unmodifiableSet(new HashSet<String>(d));expiryMillis=e;} }
    private final Deque<Event> events = new ArrayDeque<Event>();
    private TempSession temporary;
    private final Map<String,Set<String>> kept = new HashMap<String,Set<String>>();
    private String rewardPackage; private long rewardExpiry;
    private void prune(long now){ for(Iterator<Event> it=events.iterator();it.hasNext();)if(it.next().time<now-WINDOW)it.remove();while(events.size()>MAX_EVENTS)events.removeFirst();if(temporary!=null&&temporary.expiryMillis<=now)temporary=null;if(rewardPackage!=null&&rewardExpiry<=now){rewardPackage=null;rewardExpiry=0;} }
    public synchronized void recordBlocked(String pkg,String host,long now){prune(now);if(host!=null){events.addLast(new Event(pkg==null?"":pkg,host.toLowerCase(Locale.US),now));while(events.size()>MAX_EVENTS)events.removeFirst();prune(now);}}
    public synchronized Recent recentBlocked(String pkg,long now){return recentBlocked(pkg,now,null);}
    public synchronized Recent recentBlocked(String pkg,long now,Set<String> excludedHosts){prune(now); Map<String,Integer> map=new HashMap<String,Integer>();Set<String> excluded=new HashSet<String>();String key=pkg==null?"":pkg;for(Event e:events)if(e.pkg.equals(key)){if(excludedHosts!=null&&excludedHosts.contains(e.host)){excluded.add(e.host);continue;}Integer v=map.get(e.host);map.put(e.host,v==null?1:v+1);}
        List<Domain> all=new ArrayList<Domain>();for(Map.Entry<String,Integer> x:map.entrySet()){long last=0;for(Event e:events)if(e.pkg.equals(key)&&e.host.equals(x.getKey()))last=Math.max(last,e.time);all.add(new Domain(x.getKey(),x.getValue(),last));}
        Collections.sort(all,new Comparator<Domain>(){public int compare(Domain a,Domain b){if(a.count!=b.count)return a.count>b.count?-1:1;return a.lastTime==b.lastTime?0:(a.lastTime>b.lastTime?-1:1);}});int total=all.size();if(all.size()>MAX_OFFERED_DOMAINS)all=new ArrayList<Domain>(all.subList(0,MAX_OFFERED_DOMAINS));return new Recent(Collections.unmodifiableList(all),total,excluded.size());}
    public synchronized void startTempFix(String pkg,Set<String> domains,long now,long durationMillis){prune(now);temporary=new TempSession(pkg==null?"":pkg,normalize(domains),now+Math.max(0,durationMillis));}
    public synchronized void keepTempFix(){if(temporary!=null){kept.put(temporary.packageName,new HashSet<String>(temporary.domains));temporary=null;}}
    public synchronized void keepTempFix(long now){prune(now);if(temporary!=null){kept.put(temporary.packageName,new HashSet<String>(temporary.domains));temporary=null;}}
    public synchronized void undoTempFix(){temporary=null;}
    public synchronized void startRewardPass(String pkg,long now,long durationMillis){rewardPackage=pkg==null?"":pkg;rewardExpiry=now+Math.max(0,durationMillis);}
    public synchronized void endRewardPass(){rewardPackage=null;rewardExpiry=0;}
    public synchronized boolean isAllowed(String pkg,String host,long now){prune(now);if(pkg==null||pkg.length()==0||host==null)return false;String h=host.toLowerCase(Locale.US);Set<String>s=kept.get(pkg);if(matches(s,h))return true;return temporary!=null&&temporary.packageName.equals(pkg)&&matches(temporary.domains,h);}
    private boolean matches(Set<String>s,String h){if(s==null)return false;for(String d:s)if(h.equals(d)||h.endsWith("."+d))return true;return false;}
    public synchronized boolean isBypassed(String pkg,long now){prune(now);return pkg!=null&&!pkg.isEmpty()&&pkg.equals(rewardPackage);}
    public synchronized boolean hasActiveRules(long now){prune(now);return temporary!=null||!kept.isEmpty()||rewardPackage!=null;}
    public synchronized TempSession getTempSession(long now){prune(now);return temporary;}
    public synchronized Set<String> getKept(String pkg){Set<String>s=kept.get(pkg);return s==null?Collections.<String>emptySet():Collections.unmodifiableSet(new HashSet<String>(s));}
    public synchronized void removeKept(String pkg){if(pkg!=null)kept.remove(pkg);}
    public synchronized String getRewardPackage(long now){prune(now);return rewardPackage;}
    public synchronized long getRewardExpiry(long now){prune(now);return rewardExpiry;}
    private static Set<String> normalize(Set<String>d){Set<String>r=new HashSet<String>();if(d!=null)for(String h:d)if(h!=null&&!h.trim().isEmpty())r.add(h.toLowerCase(Locale.US));return r;}
    public synchronized String serialize(){StringBuilder b=new StringBuilder("D1\n");if(temporary!=null)append(b,"T",temporary.packageName,temporary.expiryMillis,temporary.domains);for(Map.Entry<String,Set<String>>e:kept.entrySet())append(b,"K",e.getKey(),0,e.getValue());if(rewardPackage!=null)b.append("R\t").append(enc(rewardPackage)).append('\t').append(rewardExpiry).append('\n');return b.toString();}
    private static void append(StringBuilder b,String type,String p,long exp,Set<String>d){b.append(type).append('\t').append(enc(p)).append('\t').append(exp);for(String h:d)b.append('\t').append(enc(h));b.append('\n');}
    private static String enc(String s){byte[] bytes=s.getBytes(java.nio.charset.Charset.forName("UTF-8"));StringBuilder b=new StringBuilder();for(byte v:bytes)b.append(String.format(Locale.US,"%02x",v&255));return b.toString();}
    private static String dec(String s){byte[] bytes=new byte[s.length()/2];for(int i=0;i<bytes.length;i++)bytes[i]=(byte)Integer.parseInt(s.substring(i*2,i*2+2),16);return new String(bytes,java.nio.charset.Charset.forName("UTF-8"));}
    public static DoctorStore deserialize(String text){DoctorStore s=new DoctorStore();if(text==null)return s;try{String[] lines=text.split("\\n");for(int i=1;i<lines.length;i++){String[] a=lines[i].split("\\t");if(a.length<3)continue;String p=dec(a[1]);long e=Long.parseLong(a[2]);if(a[0].equals("R")){s.rewardPackage=p;s.rewardExpiry=e;}else{Set<String>d=new HashSet<String>();for(int j=3;j<a.length;j++)d.add(dec(a[j]));if(a[0].equals("T"))s.temporary=new TempSession(p,d,e);else if(a[0].equals("K"))s.kept.put(p,d);}}}catch(Exception ignored){return new DoctorStore();}return s;}
}
