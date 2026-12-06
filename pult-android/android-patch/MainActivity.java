package uz.pult.app;

import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import androidx.core.content.FileProvider;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import com.getcapacitor.BridgeActivity;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.regex.Pattern;
import org.json.JSONObject;

public class MainActivity extends BridgeActivity {
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON); // ekran o'chmasin
        if (Build.VERSION.SDK_INT >= 28) {
            getWindow().getAttributes().layoutInDisplayCutoutMode =
                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
        }
        hideBars();
        getBridge().getWebView().addJavascriptInterface(new Updater(), "PultUpdater");
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) hideBars();
    }

    private void hideBars() {
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        WindowInsetsControllerCompat c = WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        c.hide(WindowInsetsCompat.Type.systemBars());
        c.setSystemBarsBehavior(WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
    }

    private void js(final String code) {
        runOnUiThread(new Runnable() {
            public void run() { getBridge().getWebView().evaluateJavascript(code, null); }
        });
    }

    // Kompyuterdagi Pult serveridan yangi APK ni yuklab, o'rnatish oynasini ochadi
    private static final Pattern LAN = Pattern.compile("^(127\\.0\\.0\\.1|localhost|192\\.168\\..*|10\\..*|172\\.(1[6-9]|2[0-9]|3[01])\\..*)$");

    // Faqat uy tarmog'idagi (yoki USB orqali 127.0.0.1) kompyuterdan yuklashga ruxsat
    private boolean allowedUrl(String url) {
        try {
            URL u = new URL(url);
            return "http".equals(u.getProtocol()) && LAN.matcher(u.getHost()).matches();
        } catch (Exception e) {
            return false;
        }
    }

    public class Updater {
        @JavascriptInterface
        public void install(final String url, final String token) {
            if (!allowedUrl(url)) {
                js("window.pultUpd(-1," + JSONObject.quote("Manzil ruxsat etilmagan") + ")");
                return;
            }
            if (Build.VERSION.SDK_INT >= 26 && !getPackageManager().canRequestPackageInstalls()) {
                runOnUiThread(new Runnable() {
                    public void run() {
                        startActivity(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                            Uri.parse("package:" + getPackageName())));
                    }
                });
                js("window.pultUpd(-2,'')");
                return;
            }
            new Thread(new Runnable() {
                public void run() {
                    try {
                        File dir = new File(getCacheDir(), "updates");
                        dir.mkdirs();
                        final File f = new File(dir, "pult.apk");
                        if (f.exists()) f.delete();
                        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
                        c.setRequestProperty("X-Token", token);
                        c.setConnectTimeout(8000);
                        c.setReadTimeout(20000);
                        if (c.getResponseCode() != 200) {
                            js("window.pultUpd(-1," + JSONObject.quote("Server javobi: " + c.getResponseCode()) + ")");
                            return;
                        }
                        long total = c.getContentLength(), got = 0;
                        int last = -1;
                        InputStream in = c.getInputStream();
                        FileOutputStream out = new FileOutputStream(f);
                        byte[] buf = new byte[65536];
                        int n;
                        while ((n = in.read(buf)) > 0) {
                            out.write(buf, 0, n);
                            got += n;
                            int pct = total > 0 ? (int) (got * 100 / total) : 0;
                            if (pct != last) { last = pct; js("window.pultUpd(" + pct + ",'')"); }
                        }
                        out.close();
                        in.close();
                        runOnUiThread(new Runnable() {
                            public void run() {
                                Uri u = FileProvider.getUriForFile(MainActivity.this, getPackageName() + ".fileprovider", f);
                                Intent i = new Intent(Intent.ACTION_VIEW);
                                i.setDataAndType(u, "application/vnd.android.package-archive");
                                i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
                                startActivity(i);
                            }
                        });
                        js("window.pultUpd(101,'')");
                    } catch (Exception e) {
                        js("window.pultUpd(-1," + JSONObject.quote(String.valueOf(e.getMessage())) + ")");
                    }
                }
            }).start();
        }
    }
}
