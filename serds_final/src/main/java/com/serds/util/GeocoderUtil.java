package com.serds.util;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

public class GeocoderUtil {

    private static final Map<String, double[]> SUB_CITIES = new LinkedHashMap<>();
    static {
        SUB_CITIES.put("Addis Ketema",     new double[]{9.0364, 38.7468});
        SUB_CITIES.put("Akaki Kality",     new double[]{8.8924, 38.7993});
        SUB_CITIES.put("Arada",            new double[]{9.0349, 38.7559});
        SUB_CITIES.put("Bole",             new double[]{8.9806, 38.7892});
        SUB_CITIES.put("Gulele",           new double[]{9.0701, 38.7243});
        SUB_CITIES.put("Kirkos",           new double[]{9.0086, 38.7614});
        SUB_CITIES.put("Kolfe Keranyo",    new double[]{9.0076, 38.6969});
        SUB_CITIES.put("Lideta",           new double[]{9.0015, 38.7399});
        SUB_CITIES.put("Nifas Silk-Lafto", new double[]{8.9649, 38.7291});
        SUB_CITIES.put("Yeka",             new double[]{9.0457, 38.8190});
        SUB_CITIES.put("Lemi-Kura",        new double[]{9.0600, 38.8500});
    }

    public static double[] geocode(String address) {
        if (address == null || address.trim().isEmpty()) return null;
        try {
            String encoded = URLEncoder.encode(
                    address.trim() + ", Addis Ababa, Ethiopia",
                    StandardCharsets.UTF_8.name());
            HttpURLConnection conn = (HttpURLConnection) new URL(
                    "https://nominatim.openstreetmap.org/search?q="
                    + encoded + "&format=json&limit=1&countrycodes=et")
                    .openConnection();
            conn.setRequestProperty("User-Agent", "SERDS/1.0 (aau.edu.et)");
            conn.setConnectTimeout(4000);
            conn.setReadTimeout(4000);
            if (conn.getResponseCode() != 200) return null;
            StringBuilder sb = new StringBuilder();
            try (BufferedReader br = new BufferedReader(
                    new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = br.readLine()) != null) sb.append(line);
            }
            String json = sb.toString().trim();
            if (json.equals("[]") || json.isEmpty()) return null;
            double lat = extract(json, "\"lat\"");
            double lon = extract(json, "\"lon\"");
            if (Double.isNaN(lat) || Double.isNaN(lon)) return null;
            return new double[]{lat, lon};
        } catch (Exception e) {
            return null;
        }
    }

    public static double[] subCityCentre(String subCity) {
        if (subCity == null) return null;
        for (Map.Entry<String, double[]> e : SUB_CITIES.entrySet())
            if (e.getKey().equalsIgnoreCase(subCity.trim()))
                return e.getValue().clone();
        return null;
    }

    public static String[] subCityNames() {
        return SUB_CITIES.keySet().toArray(new String[0]);
    }

    private static double extract(String json, String key) {
        int i = json.indexOf(key);
        if (i < 0) return Double.NaN;
        int c = json.indexOf(':', i + key.length());
        if (c < 0) return Double.NaN;
        int s = c + 1;
        while (s < json.length() && (json.charAt(s) == ' ' || json.charAt(s) == '"')) s++;
        int e = s;
        while (e < json.length()) {
            char ch = json.charAt(e);
            if (ch == '"' || ch == ',' || ch == '}' || ch == ']') break;
            e++;
        }
        try { return Double.parseDouble(json.substring(s, e).trim()); }
        catch (NumberFormatException ex) { return Double.NaN; }
    }
}
