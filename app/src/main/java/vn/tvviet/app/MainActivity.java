package vn.tvviet.app;

import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity implements ChannelAdapter.Listener {

    private static final String ALL = "Tất cả";
    private static final String FAV = "★ Yêu thích";

    /** Nguồn xem truyền hình chính thức, miễn phí hoặc có gói. */
    private static final String[][] OFFICIAL = {
            {"VTVgo – Đài Truyền hình Việt Nam (miễn phí)", "https://vtvgo.vn"},
            {"FPT Play", "https://fptplay.vn"},
            {"TV360 (Viettel)", "https://tv360.vn"},
            {"MyTV (VNPT)", "https://mytv.com.vn"},
            {"VieON", "https://vieon.vn"},
            {"THVLi – Truyền hình Vĩnh Long", "https://www.thvli.vn"},
    };

    private Store store;
    private ChannelAdapter adapter;
    private final List<Channel> all = new ArrayList<>();
    private String currentGroup = ALL;
    private EditText search;
    private LinearLayout groupBar;
    private TextView empty;
    private final ExecutorService io = Executors.newSingleThreadExecutor();

    private final ActivityResultLauncher<String[]> pickFile =
            registerForActivityResult(new ActivityResultContracts.OpenDocument(), uri -> {
                if (uri != null) loadFromFile(uri);
            });

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_main);
        store = new Store(this);

        search = findViewById(R.id.search);
        groupBar = findViewById(R.id.groupBar);
        empty = findViewById(R.id.empty);
        RecyclerView rv = findViewById(R.id.list);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ChannelAdapter(this);
        rv.setAdapter(adapter);

        findViewById(R.id.btnAdd).setOnClickListener(v -> showAddMenu());
        findViewById(R.id.btnFree).setOnClickListener(v -> showOfficial());
        search.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int c, int d) { }
            public void onTextChanged(CharSequence s, int a, int c, int d) { refresh(); }
            public void afterTextChanged(Editable s) { }
        });

        setChannels(M3uParser.parse(store.loadPlaylist()));
    }

    // ---------- Danh sách ----------

    private void setChannels(List<Channel> list) {
        all.clear();
        all.addAll(BuiltIn.list());
        all.addAll(list);
        currentGroup = ALL;
        buildGroups();
        refresh();
    }

    private void buildGroups() {
        groupBar.removeAllViews();
        Set<String> groups = new LinkedHashSet<>();
        groups.add(ALL);
        groups.add(FAV);
        for (Channel c : all) groups.add(c.group);
        float d = getResources().getDisplayMetrics().density;
        for (String g : groups) {
            TextView t = new TextView(this);
            t.setText(g);
            t.setTextSize(14);
            t.setGravity(Gravity.CENTER);
            t.setFocusable(true);
            t.setClickable(true);
            t.setPadding((int) (16 * d), 0, (int) (16 * d), 0);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, (int) (36 * d));
            lp.setMargins((int) (4 * d), 0, (int) (4 * d), 0);
            t.setLayoutParams(lp);
            t.setTag(g);
            t.setOnClickListener(v -> { currentGroup = g; styleGroups(); refresh(); });
            groupBar.addView(t);
        }
        styleGroups();
    }

    private void styleGroups() {
        for (int i = 0; i < groupBar.getChildCount(); i++) {
            TextView t = (TextView) groupBar.getChildAt(i);
            boolean sel = currentGroup.equals(t.getTag());
            t.setBackgroundResource(sel ? R.drawable.bg_chip_sel : R.drawable.bg_chip);
            t.setTextColor(sel ? Color.WHITE : 0xFFB8C0D8);
        }
    }

    static String favKey(Channel c) { return c.web ? "web:" + c.name : c.url; }

    private static String norm(String s) {
        String n = Normalizer.normalize(s == null ? "" : s, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").replace('đ', 'd').replace('Đ', 'D');
        return n.toLowerCase(Locale.ROOT).replace(" ", "");
    }

    private void refresh() {
        Set<String> favs = store.getFavs();
        String q = norm(search.getText().toString());
        List<Channel> out = new ArrayList<>();
        for (Channel c : all) {
            if (FAV.equals(currentGroup) && !favs.contains(favKey(c))) continue;
            if (!ALL.equals(currentGroup) && !FAV.equals(currentGroup) && !currentGroup.equals(c.group)) continue;
            if (!q.isEmpty() && !norm(c.name).contains(q)) continue;
            out.add(c);
        }
        adapter.submit(out, favs);
        if (false) {
            empty.setText("Chưa có danh sách kênh.\n\nBấm “+ Danh sách” để dán link M3U\nhoặc chọn file .m3u trong máy.\n\nBấm “Miễn phí” để mở VTVgo, FPT Play, TV360…");
            empty.setVisibility(View.VISIBLE);
        } else if (out.isEmpty()) {
            empty.setText(FAV.equals(currentGroup)
                    ? "Chưa có kênh yêu thích.\nBấm ☆ bên cạnh kênh để thêm."
                    : "Không tìm thấy kênh nào.");
            empty.setVisibility(View.VISIBLE);
        } else {
            empty.setVisibility(View.GONE);
        }
    }

    @Override
    public void onPlay(int position) {
        List<Channel> items = adapter.getItems();
        if (position < 0 || position >= items.size()) return;
        Channel ch = items.get(position);
        if (ch.web) {
            Intent w = new Intent(this, WebActivity.class);
            w.putExtra("url", ch.url);
            w.putExtra("name", ch.name);
            startActivity(w);
            return;
        }
        List<Channel> streams = new ArrayList<>();
        for (Channel c : items) if (!c.web) streams.add(c);
        position = streams.indexOf(ch);
        items = streams;
        PlayerActivity.playlist = new ArrayList<>(items);
        Intent i = new Intent(this, PlayerActivity.class);
        i.putExtra("index", position);
        startActivity(i);
    }

    @Override
    public void onToggleFav(Channel c) {
        boolean on = store.toggleFav(favKey(c));
        Toast.makeText(this, on ? "Đã thêm vào Yêu thích" : "Đã bỏ khỏi Yêu thích", Toast.LENGTH_SHORT).show();
        refresh();
    }

    // ---------- Nhập danh sách ----------

    private void showAddMenu() {
        List<String> opts = new ArrayList<>();
        opts.add("🔗  Dán link danh sách M3U");
        opts.add("📁  Chọn file .m3u trong máy");
        boolean hasUrl = !store.getUrl().isEmpty();
        if (hasUrl) opts.add("🔄  Cập nhật lại từ link đã lưu");
        if (all.size() > BuiltIn.list().size()) opts.add("🗑  Xoá danh sách M3U đã nạp");
        new AlertDialog.Builder(this)
                .setTitle("Danh sách kênh")
                .setItems(opts.toArray(new String[0]), (d, w) -> {
                    String o = opts.get(w);
                    if (o.contains("Dán link")) askUrl();
                    else if (o.contains("Chọn file")) pickFile.launch(new String[]{"*/*"});
                    else if (o.contains("Cập nhật")) loadFromUrl(store.getUrl());
                    else if (o.contains("Xoá")) confirmClear();
                })
                .show();
    }

    private void askUrl() {
        EditText et = new EditText(this);
        et.setHint("https://…/playlist.m3u");
        et.setInputType(InputType.TYPE_TEXT_VARIATION_URI);
        et.setText(store.getUrl());
        int p = (int) (20 * getResources().getDisplayMetrics().density);
        LinearLayout box = new LinearLayout(this);
        box.setPadding(p, p / 2, p, 0);
        box.addView(et, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        new AlertDialog.Builder(this)
                .setTitle("Link danh sách M3U")
                .setMessage("Dán link danh sách kênh từ nhà mạng / dịch vụ bạn đang dùng.")
                .setView(box)
                .setPositiveButton("Tải", (d, w) -> {
                    String u = et.getText().toString().trim();
                    if (!u.isEmpty()) loadFromUrl(u);
                })
                .setNegativeButton("Huỷ", null)
                .show();
    }

    private void confirmClear() {
        new AlertDialog.Builder(this)
                .setMessage("Xoá toàn bộ danh sách kênh?")
                .setPositiveButton("Xoá", (d, w) -> { store.clear(); setChannels(new ArrayList<>()); })
                .setNegativeButton("Huỷ", null)
                .show();
    }

    private void loadFromUrl(String u) {
        Toast.makeText(this, "Đang tải danh sách…", Toast.LENGTH_SHORT).show();
        io.execute(() -> {
            try {
                HttpURLConnection con = (HttpURLConnection) new URL(u).openConnection();
                con.setInstanceFollowRedirects(true);
                con.setConnectTimeout(15000);
                con.setReadTimeout(30000);
                con.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android) TVViet/1.0");
                String text = readAll(con.getInputStream());
                con.disconnect();
                List<Channel> list = M3uParser.parse(text);
                runOnUiThread(() -> {
                    if (list.isEmpty()) {
                        Toast.makeText(this, "Link không có kênh nào (không phải file M3U?)", Toast.LENGTH_LONG).show();
                        return;
                    }
                    store.savePlaylist(text);
                    store.setUrl(u);
                    setChannels(list);
                    Toast.makeText(this, "Đã nạp " + list.size() + " kênh", Toast.LENGTH_SHORT).show();
                });
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this, "Không tải được: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
        });
    }

    private void loadFromFile(Uri uri) {
        io.execute(() -> {
            try (InputStream is = getContentResolver().openInputStream(uri)) {
                String text = readAll(is);
                List<Channel> list = M3uParser.parse(text);
                runOnUiThread(() -> {
                    if (list.isEmpty()) {
                        Toast.makeText(this, "File không có kênh nào", Toast.LENGTH_LONG).show();
                        return;
                    }
                    store.savePlaylist(text);
                    store.setUrl("");
                    setChannels(list);
                    Toast.makeText(this, "Đã nạp " + list.size() + " kênh", Toast.LENGTH_SHORT).show();
                });
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this, "Không đọc được file", Toast.LENGTH_LONG).show());
            }
        });
    }

    private static String readAll(InputStream is) throws Exception {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader r = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            String line;
            while ((line = r.readLine()) != null) sb.append(line).append('\n');
        }
        return sb.toString();
    }

    // ---------- Nguồn chính thức ----------

    private void showOfficial() {
        String[] names = new String[OFFICIAL.length];
        for (int i = 0; i < OFFICIAL.length; i++) names[i] = OFFICIAL[i][0];
        new AlertDialog.Builder(this)
                .setTitle("Xem trên ứng dụng chính thức")
                .setItems(names, (d, w) -> {
                    try {
                        startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(OFFICIAL[w][1])));
                    } catch (Exception e) {
                        Toast.makeText(this, "Không mở được trình duyệt", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Đóng", null)
                .show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (adapter != null) refresh();
    }

    @Override
    protected void onDestroy() {
        io.shutdown();
        super.onDestroy();
    }
}
