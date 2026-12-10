package vn.tvviet.app;

import java.util.ArrayList;
import java.util.List;

/** Đọc danh sách kênh định dạng M3U / M3U8 (IPTV). */
public class M3uParser {

    public static List<Channel> parse(String text) {
        List<Channel> out = new ArrayList<>();
        if (text == null) return out;
        Channel cur = null;
        String ua = null, ref = null;
        for (String raw : text.split("\\r?\\n")) {
            String l = raw.trim();
            if (l.isEmpty()) continue;
            if (l.startsWith("#EXTINF")) {
                cur = new Channel();
                cur.logo = attr(l, "tvg-logo");
                cur.group = attr(l, "group-title");
                int q = l.lastIndexOf('"');
                int c = l.indexOf(',', Math.max(q, 0));
                if (c < 0) c = l.lastIndexOf(',');
                String name = c >= 0 ? l.substring(c + 1).trim() : "";
                if (name.isEmpty()) name = attr(l, "tvg-name");
                cur.name = name.isEmpty() ? "Kênh" : name;
            } else if (l.toLowerCase().startsWith("#extvlcopt:http-user-agent=")) {
                ua = l.substring(l.indexOf('=') + 1).trim();
            } else if (l.toLowerCase().startsWith("#extvlcopt:http-referrer=")) {
                ref = l.substring(l.indexOf('=') + 1).trim();
            } else if (l.startsWith("#")) {
                // bỏ qua các thẻ khác
            } else {
                if (cur == null) {
                    cur = new Channel();
                    cur.name = l;
                }
                cur.url = l;
                cur.userAgent = ua;
                cur.referer = ref;
                if (cur.group == null || cur.group.isEmpty()) cur.group = "Khác";
                out.add(cur);
                cur = null;
                ua = null;
                ref = null;
            }
        }
        return out;
    }

    private static String attr(String line, String key) {
        String k = key + "=\"";
        int i = line.indexOf(k);
        if (i < 0) return "";
        i += k.length();
        int j = line.indexOf('"', i);
        return j > i ? line.substring(i, j).trim() : "";
    }
}
