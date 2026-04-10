package com.example.nitriteanalyzer;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class HistoryManager {

    private static final String PREF = "history";
    private static final String KEY = "records_json";

    private final SharedPreferences sp;

    public HistoryManager(Context ctx) {
        sp = ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE);
    }

    // 兼容你现有的调用：time / mode / rgb字符串 / value
    public void addRecord(String time, String mode, String rgb, float value) {
        long now = System.currentTimeMillis();
        int[] rgbArr = parseRgb(rgb);

        HistoryRecord r = new HistoryRecord(
                UUID.randomUUID().toString(),
                now,
                time,
                mode,
                rgbArr[0], rgbArr[1], rgbArr[2],
                value
        );

        ArrayList<HistoryRecord> list = getAllRecords();
        list.add(r);
        saveAll(list);
    }

    public ArrayList<HistoryRecord> getAllRecords() {
        String json = sp.getString(KEY, "[]");
        ArrayList<HistoryRecord> list = new ArrayList<>();

        try {
            JSONArray arr = new JSONArray(json);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                HistoryRecord r = new HistoryRecord();
                r.id = o.optString("id");
                r.timeMs = o.optLong("timeMs");
                r.timeStr = o.optString("timeStr");
                r.mode = o.optString("mode");
                r.r = o.optInt("r");
                r.g = o.optInt("g");
                r.b = o.optInt("b");
                r.value = (float) o.optDouble("value");
                list.add(r);
            }
        } catch (Exception ignored) {}

        // 时间倒序
        Collections.sort(list, (a, b) -> Long.compare(b.timeMs, a.timeMs));
        return list;
    }

    public void deleteById(String id) {
        ArrayList<HistoryRecord> list = getAllRecords();
        for (int i = 0; i < list.size(); i++) {
            if (id != null && id.equals(list.get(i).id)) {
                list.remove(i);
                break;
            }
        }
        saveAll(list);
    }

    public void clearAll() {
        sp.edit().putString(KEY, "[]").apply();
    }

    private void saveAll(ArrayList<HistoryRecord> list) {
        JSONArray arr = new JSONArray();
        try {
            for (HistoryRecord r : list) {
                JSONObject o = new JSONObject();
                o.put("id", r.id);
                o.put("timeMs", r.timeMs);
                o.put("timeStr", r.timeStr);
                o.put("mode", r.mode);
                o.put("r", r.r);
                o.put("g", r.g);
                o.put("b", r.b);
                o.put("value", r.value);
                arr.put(o);
            }
        } catch (Exception ignored) {}

        sp.edit().putString(KEY, arr.toString()).apply();
    }

    // 解析 "R=74,G=159,B=171" 或其它格式，解析失败默认 0,0,0
    private int[] parseRgb(String rgb) {
        int[] out = new int[]{0, 0, 0};
        if (rgb == null) return out;

        Pattern p = Pattern.compile("R\\s*=\\s*(\\d+).*?G\\s*=\\s*(\\d+).*?B\\s*=\\s*(\\d+)");
        Matcher m = p.matcher(rgb);
        if (m.find()) {
            out[0] = safeInt(m.group(1));
            out[1] = safeInt(m.group(2));
            out[2] = safeInt(m.group(3));
        }
        return out;
    }

    private int safeInt(String s) {
        try { return Integer.parseInt(s); } catch (Exception e) { return 0; }
    }
}
