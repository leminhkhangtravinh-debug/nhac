package vn.tvviet.app;

public class Channel {
    public String name = "";
    public String url = "";
    public String logo = "";
    public String group = "";
    public String userAgent;
    public String referer;
    /** true = mở trang xem chính thức trong app (WebView). */
    public boolean web;

    public static Channel web(String name, String group, String url) {
        Channel c = new Channel();
        c.name = name; c.group = group; c.url = url; c.web = true;
        return c;
    }
}
