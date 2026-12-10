package vn.tvviet.app;

import android.content.Context;
import android.content.SharedPreferences;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;

/** Lưu danh sách kênh, link danh sách và kênh yêu thích. */
public class Store {
    private final SharedPreferences sp;
    private final File file;

    public Store(Context c) {
        sp = c.getSharedPreferences("tv", Context.MODE_PRIVATE);
        file = new File(c.getFilesDir(), "playlist.m3u");
    }

    public String getUrl() { return sp.getString("url", ""); }
    public void setUrl(String u) { sp.edit().putString("url", u).apply(); }

    public Set<String> getFavs() { return new HashSet<>(sp.getStringSet("favs", new HashSet<>())); }

    public boolean toggleFav(String url) {
        Set<String> f = getFavs();
        boolean now;
        if (f.contains(url)) { f.remove(url); now = false; } else { f.add(url); now = true; }
        sp.edit().putStringSet("favs", f).apply();
        return now;
    }

    public void savePlaylist(String text) {
        try (OutputStream os = new FileOutputStream(file)) {
            os.write(text.getBytes(StandardCharsets.UTF_8));
        } catch (Exception ignored) { }
    }

    public String loadPlaylist() {
        if (!file.exists()) return "";
        try (InputStream is = new FileInputStream(file)) {
            byte[] b = new byte[(int) file.length()];
            int off = 0, n;
            while (off < b.length && (n = is.read(b, off, b.length - off)) > 0) off += n;
            return new String(b, 0, off, StandardCharsets.UTF_8);
        } catch (Exception e) {
            return "";
        }
    }

    public void clear() {
        //noinspection ResultOfMethodCallIgnored
        file.delete();
        sp.edit().remove("url").apply();
    }
}
