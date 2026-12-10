package vn.tvviet.app;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class ChannelAdapter extends RecyclerView.Adapter<ChannelAdapter.VH> {

    public interface Listener {
        void onPlay(int position);
        void onToggleFav(Channel c);
    }

    private final List<Channel> items = new ArrayList<>();
    private Set<String> favs;
    private final Listener listener;

    public ChannelAdapter(Listener l) { listener = l; }

    public void submit(List<Channel> list, Set<String> favs) {
        items.clear();
        items.addAll(list);
        this.favs = favs;
        notifyDataSetChanged();
    }

    public List<Channel> getItems() { return items; }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
        return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_channel, p, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        Channel c = items.get(pos);
        h.name.setText(c.name);
        h.group.setText(c.web ? "▶ Xem trên " + c.userAgent : c.group);
        boolean fav = favs != null && favs.contains(MainActivity.favKey(c));
        h.star.setText(fav ? "★" : "☆");
        if (c.web) {
            Glide.with(h.logo).clear(h.logo);
            h.logo.setImageDrawable(null);
            h.logo.setBackgroundResource(R.drawable.bg_chip_sel);
            h.logoText.setVisibility(android.view.View.VISIBLE);
            h.logoText.setText(c.name.length() > 6 ? c.name.substring(0, 6) : c.name);
        } else {
            h.logo.setBackgroundResource(R.drawable.bg_logo);
            h.logoText.setVisibility(android.view.View.GONE);
        }
        if (c.web) {
            // logo chữ
        } else if (c.logo != null && !c.logo.isEmpty()) {
            Glide.with(h.logo).load(c.logo).placeholder(R.drawable.ic_tv).error(R.drawable.ic_tv).into(h.logo);
        } else {
            Glide.with(h.logo).clear(h.logo);
            h.logo.setImageResource(R.drawable.ic_tv);
        }
        h.itemView.setOnClickListener(v -> listener.onPlay(h.getBindingAdapterPosition()));
        h.itemView.setOnLongClickListener(v -> { listener.onToggleFav(c); return true; });
        h.star.setOnClickListener(v -> listener.onToggleFav(c));
    }

    @Override public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        final ImageView logo;
        final TextView name, group, star, logoText;
        VH(View v) {
            super(v);
            logo = v.findViewById(R.id.logo);
            name = v.findViewById(R.id.name);
            group = v.findViewById(R.id.group);
            star = v.findViewById(R.id.star);
            logoText = v.findViewById(R.id.logoText);
        }
    }
}
