package vn.tvviet.app;

import java.util.ArrayList;
import java.util.List;

/** Danh sách đài có sẵn – mở trên nền tảng phát sóng chính thức. */
public class BuiltIn {
    static final String VTVGO = "https://vtvgo.vn";
    static final String HPLUS = "https://hplus.com.vn";
    static final String HTV = "http://www.htv.com.vn";
    static final String THVLI = "https://www.thvli.vn";
    static final String TV360 = "https://tv360.vn";
    static final String MYTV = "https://mytv.com.vn";
    static final String FPT = "https://fptplay.vn";
    static final String VIEON = "https://vieon.vn";

    public static List<Channel> list() {
        List<Channel> l = new ArrayList<>();
        String g = "VTV";
        for (String n : new String[]{"VTV1", "VTV2", "VTV3", "VTV4", "VTV5", "VTV5 Tây Nam Bộ",
                "VTV5 Tây Nguyên", "VTV7", "VTV8", "VTV9", "VTV Cần Thơ"}) {
            l.add(Channel.web(n, g + " · VTVgo", VTVGO));
        }
        g = "HTV";
        for (String n : new String[]{"HTV7", "HTV9", "HTV2", "HTV3", "HTV Thể thao"}) {
            l.add(Channel.web(n, g + " · HPlus", HPLUS));
        }
        l.add(Channel.web("HTV Online (trang HTV)", "HTV · htv.com.vn", HTV));
        g = "Vĩnh Long";
        for (String n : new String[]{"THVL1", "THVL2", "THVL3", "THVL4"}) {
            l.add(Channel.web(n, g + " · THVLi", THVLI));
        }
        g = "Kênh thiết yếu";
        for (String n : new String[]{"VTC1", "Nhân Dân (NDTV)", "Quốc Hội", "ANTV", "Quốc phòng (QPVN)",
                "VNews", "VTC14", "Hà Nội (HanoiTV)"}) {
            l.add(Channel.web(n, g + " · TV360", TV360));
        }
        g = "Đài tỉnh";
        l.add(Channel.web("Tất cả đài tỉnh – TV360", g + " · TV360", TV360));
        l.add(Channel.web("Tất cả đài tỉnh – MyTV", g + " · MyTV", MYTV));
        l.add(Channel.web("Tất cả đài tỉnh – FPT Play", g + " · FPT Play", FPT));
        g = "Nền tảng";
        l.add(Channel.web("VTVgo", g, VTVGO));
        l.add(Channel.web("TV360 (Viettel)", g, TV360));
        l.add(Channel.web("MyTV (VNPT)", g, MYTV));
        l.add(Channel.web("FPT Play", g, FPT));
        l.add(Channel.web("VieON", g, VIEON));
        // Nhóm hiển thị = phần trước dấu "·"
        for (Channel c : l) {
            int i = c.group.indexOf(" · ");
            c.logo = "";
            c.userAgent = i > 0 ? c.group.substring(i + 3) : c.name; // dùng làm dòng phụ
            if (i > 0) c.group = c.group.substring(0, i);
        }
        return l;
    }
}
