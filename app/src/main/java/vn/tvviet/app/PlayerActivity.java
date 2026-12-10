package vn.tvviet.app;

import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.OptIn;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.media3.common.MediaItem;
import androidx.media3.common.MimeTypes;
import androidx.media3.common.PlaybackException;
import androidx.media3.common.Player;
import androidx.media3.common.util.UnstableApi;
import androidx.media3.datasource.DefaultHttpDataSource;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory;
import androidx.media3.exoplayer.source.MediaSource;
import androidx.media3.ui.PlayerView;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@OptIn(markerClass = UnstableApi.class)
public class PlayerActivity extends AppCompatActivity {

    /** Danh sách kênh đang xem (để chuyển kênh trước/sau). */
    public static List<Channel> playlist = new ArrayList<>();

    private static final String DEFAULT_UA =
            "Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0 Mobile Safari/537.36";

    private ExoPlayer player;
    private PlayerView playerView;
    private TextView title;
    private View overlay;
    private int index;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_player);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        hideSystemBars();

        if (playlist == null || playlist.isEmpty()) { finish(); return; }
        index = getIntent().getIntExtra("index", 0);
        if (index < 0 || index >= playlist.size()) index = 0;

        playerView = findViewById(R.id.playerView);
        title = findViewById(R.id.title);
        overlay = findViewById(R.id.overlay);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnPrev).setOnClickListener(v -> step(-1));
        findViewById(R.id.btnNext).setOnClickListener(v -> step(1));
        boolean many = playlist.size() > 1;
        findViewById(R.id.btnPrev).setVisibility(many ? View.VISIBLE : View.GONE);
        findViewById(R.id.btnNext).setVisibility(many ? View.VISIBLE : View.GONE);

        player = new ExoPlayer.Builder(this).build();
        playerView.setPlayer(player);
        playerView.setControllerVisibilityListener(
                (PlayerView.ControllerVisibilityListener) visibility -> overlay.setVisibility(visibility));
        player.addListener(new Player.Listener() {
            @Override
            public void onPlayerError(@NonNull PlaybackException error) {
                Toast.makeText(PlayerActivity.this,
                        "Không phát được kênh này (link hỏng hoặc bị chặn)", Toast.LENGTH_LONG).show();
                overlay.setVisibility(View.VISIBLE);
                playerView.showController();
            }
        });
        play();
    }

    private void step(int d) {
        int n = playlist.size();
        index = ((index + d) % n + n) % n;
        play();
    }

    private void play() {
        Channel c = playlist.get(index);
        title.setText((index + 1) + ". " + c.name);

        DefaultHttpDataSource.Factory http = new DefaultHttpDataSource.Factory()
                .setAllowCrossProtocolRedirects(true)
                .setConnectTimeoutMs(15000)
                .setReadTimeoutMs(20000)
                .setUserAgent(c.userAgent != null && !c.userAgent.isEmpty() ? c.userAgent : DEFAULT_UA);
        if (c.referer != null && !c.referer.isEmpty()) {
            Map<String, String> h = new HashMap<>();
            h.put("Referer", c.referer);
            http.setDefaultRequestProperties(h);
        }

        MediaItem.Builder mi = new MediaItem.Builder().setUri(c.url);
        String low = c.url.toLowerCase();
        if (low.contains(".m3u8") || low.contains("m3u8")) mi.setMimeType(MimeTypes.APPLICATION_M3U8);
        else if (low.contains(".mpd")) mi.setMimeType(MimeTypes.APPLICATION_MPD);

        MediaSource src = new DefaultMediaSourceFactory(http).createMediaSource(mi.build());
        player.setMediaSource(src);
        player.prepare();
        player.setPlayWhenReady(true);
    }

    private void hideSystemBars() {
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        WindowInsetsControllerCompat c = new WindowInsetsControllerCompat(getWindow(), getWindow().getDecorView());
        c.hide(WindowInsetsCompat.Type.systemBars());
        c.setSystemBarsBehavior(WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
    }

    /** Hỗ trợ điều khiển từ xa trên Android TV box. */
    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_CHANNEL_UP || keyCode == KeyEvent.KEYCODE_PAGE_UP) { step(1); return true; }
        if (keyCode == KeyEvent.KEYCODE_CHANNEL_DOWN || keyCode == KeyEvent.KEYCODE_PAGE_DOWN) { step(-1); return true; }
        return super.onKeyDown(keyCode, event);
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (player != null) player.setPlayWhenReady(true);
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (player != null) player.setPlayWhenReady(false);
    }

    @Override
    protected void onDestroy() {
        if (player != null) { player.release(); player = null; }
        super.onDestroy();
    }
}
