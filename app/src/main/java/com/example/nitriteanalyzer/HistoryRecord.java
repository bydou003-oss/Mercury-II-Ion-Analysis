package com.example.nitriteanalyzer;

public class HistoryRecord {
    public String id;      // 唯一ID
    public long timeMs;    // 时间戳
    public String timeStr; // 用于展示的时间字符串
    public String mode;    // "比色" / "荧光"
    public int r, g, b;
    public float value;

    public HistoryRecord() {}

    public HistoryRecord(String id, long timeMs, String timeStr, String mode, int r, int g, int b, float value) {
        this.id = id;
        this.timeMs = timeMs;
        this.timeStr = timeStr;
        this.mode = mode;
        this.r = r;
        this.g = g;
        this.b = b;
        this.value = value;
    }
}
