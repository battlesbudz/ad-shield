package dnsfilter.android;

import android.content.Context;
import dnsfilter.DoctorStore;
import util.ExecutionEnvironment;
import java.io.*;

/** Shared persistence wrapper for the engine and the Doctor screen. */
public final class Doctor {
    private static Doctor INSTANCE;
    private final File file;
    private final DoctorStore store;
    private Doctor(Context context) {
        File base;
        try { base = new File(ExecutionEnvironment.getEnvironment().getWorkDir()); }
        catch (Exception e) { base = context.getFilesDir(); }
        if (base == null) base = context.getFilesDir();
        if (!base.exists()) base.mkdirs();
        file = new File(base, "doctor.rules");
        DoctorStore loaded = new DoctorStore();
        if (file.isFile()) try { ByteArrayOutputStream out = new ByteArrayOutputStream(); FileInputStream in = new FileInputStream(file); byte[] b = new byte[4096]; int n; while ((n=in.read(b))!=-1) out.write(b,0,n); in.close(); loaded=DoctorStore.deserialize(new String(out.toByteArray(), "UTF-8")); } catch (Exception ignored) { }
        store = loaded;
    }
    public static synchronized Doctor get(Context context) { if(INSTANCE==null) INSTANCE=new Doctor(context.getApplicationContext()); dnsfilter.DNSResponsePatcher.setDoctorStore(INSTANCE.store); return INSTANCE; }
    public DoctorStore store(){return store;}
    public synchronized void save(){File tmp=new File(file.getPath()+".tmp");try{FileOutputStream out=new FileOutputStream(tmp);out.write(store.serialize().getBytes("UTF-8"));out.flush();out.close();if(file.exists())file.delete();tmp.renameTo(file);}catch(Exception ignored){}}
}
