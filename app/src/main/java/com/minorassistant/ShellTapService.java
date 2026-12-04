package com.minorassistant;
public class ShellTapService extends ITapService.Stub {
    public ShellTapService() { android.util.Log.i("ShellTapService", "User service created"); }
    @Override public boolean tap(int x, int y) {
        Process p = null;
        try {
            p = new ProcessBuilder("/system/bin/input", "tap", Integer.toString(x), Integer.toString(y)).redirectErrorStream(true).start();
            if (!p.waitFor(2, java.util.concurrent.TimeUnit.SECONDS)) return false;
            return p.exitValue() == 0;
        } catch (Exception e) { android.util.Log.e("ShellTapService", "tap failed", e); return false; }
        finally { if (p != null) p.destroy(); }
    }
    @Override public void destroy() { System.exit(0); }
}
