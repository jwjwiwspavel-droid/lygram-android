package org.telegram.messenger;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Badges granted to users of the Lugram client.
 *
 * Badges are keyed by Telegram user id (not username, which can change), stored in the
 * Supabase table user_badges. The app only reads them with the public anon key; rows can
 * only be added by the project owner. Badges are shown only inside the Lugram client.
 *
 * The "premium" badge type is never shown: it must not imitate Telegram Premium.
 */
public final class LugramBadges {

    private static final String SUPABASE_URL = "https://ysfdlacnbgfomzyjicth.supabase.co";
    private static final String PUBLISHABLE_KEY = "sb_publishable_DkLaki3kJxBSigXLc1NOTQ_Z_H4Yhln";
    private static final String IMAGES_BUCKET = "images";
    private static final long CACHE_TTL_MS = 10 * 60 * 1000L;
    private static final int TIMEOUT_MS = 10_000;

    public static final class Badge {
        public final String type;
        public final String imageUrl;

        Badge(String type, String imageUrl) {
            this.type = type;
            this.imageUrl = imageUrl;
        }
    }

    public interface Callback {
        /** Called on the UI thread. The list is never null. */
        void onBadges(long userId, List<Badge> badges);
    }

    public interface DrawableCallback {
        /** Called on the UI thread with a drawable sized for the name line, or null. */
        void onDrawable(Drawable drawable);
    }

    private static final class Entry {
        final List<Badge> badges;
        final long loadedAt;

        Entry(List<Badge> badges) {
            this.badges = badges;
            this.loadedAt = System.currentTimeMillis();
        }
    }

    private static final Map<Long, Entry> cache = new ConcurrentHashMap<>();

    private LugramBadges() {
    }

    /** Badges already loaded for this user, or an empty list. Never blocks. */
    public static List<Badge> getCached(long userId) {
        Entry entry = cache.get(userId);
        return entry == null ? Collections.emptyList() : entry.badges;
    }

    /**
     * Loads the badges of a user in the background, unless a fresh copy is cached.
     * The callback runs on the UI thread, also when the cache is still fresh.
     */
    public static void load(final long userId, final Callback callback) {
        Entry entry = cache.get(userId);
        if (entry != null && System.currentTimeMillis() - entry.loadedAt < CACHE_TTL_MS) {
            AndroidUtilities.runOnUIThread(() -> callback.onBadges(userId, entry.badges));
            return;
        }
        Utilities.globalQueue.postRunnable(() -> {
            List<Badge> badges;
            try {
                badges = fetch(userId);
                cache.put(userId, new Entry(badges));
            } catch (Exception e) {
                FileLog.e("LugramBadges: failed to load badges for " + userId, e);
                badges = getCached(userId);
            }
            final List<Badge> result = badges;
            AndroidUtilities.runOnUIThread(() -> callback.onBadges(userId, result));
        });
    }

    /** Downloads the badge image in the background and returns a small drawable on the UI thread. */
    public static void loadDrawable(final Badge badge, final DrawableCallback callback) {
        Utilities.globalQueue.postRunnable(() -> {
            Drawable result = null;
            try (InputStream in = new URL(badge.imageUrl).openStream()) {
                Bitmap bitmap = BitmapFactory.decodeStream(in);
                if (bitmap != null) {
                    int size = AndroidUtilities.dp(18);
                    result = new BitmapDrawable(ApplicationLoader.applicationContext.getResources(),
                            Bitmap.createScaledBitmap(bitmap, size, size, true));
                }
            } catch (Exception e) {
                FileLog.e("LugramBadges: failed to load badge image " + badge.imageUrl, e);
            }
            final Drawable drawable = result;
            AndroidUtilities.runOnUIThread(() -> callback.onDrawable(drawable));
        });
    }

    private static List<Badge> fetch(long userId) throws Exception {
        String query = "select=badge_type,images(storage_path)"
                + "&telegram_user_id=eq." + URLEncoder.encode(String.valueOf(userId), "UTF-8");
        String body = get(SUPABASE_URL + "/rest/v1/user_badges?" + query);

        JSONArray rows = new JSONArray(body);
        List<Badge> result = new ArrayList<>();
        for (int i = 0; i < rows.length(); i++) {
            JSONObject row = rows.getJSONObject(i);
            String type = row.optString("badge_type", "");
            JSONObject image = row.optJSONObject("images");
            if (type.isEmpty() || image == null || type.equalsIgnoreCase("premium")) {
                continue;
            }
            String path = image.optString("storage_path", "");
            if (path.isEmpty()) {
                continue;
            }
            result.add(new Badge(type, SUPABASE_URL + "/storage/v1/object/public/" + IMAGES_BUCKET + "/" + path));
        }
        return Collections.unmodifiableList(result);
    }

    private static String get(String address) throws Exception {
        HttpURLConnection connection = (HttpURLConnection) new URL(address).openConnection();
        try {
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(TIMEOUT_MS);
            connection.setReadTimeout(TIMEOUT_MS);
            connection.setRequestProperty("apikey", PUBLISHABLE_KEY);
            connection.setRequestProperty("Authorization", "Bearer " + PUBLISHABLE_KEY);
            connection.setRequestProperty("Accept", "application/json");
            int code = connection.getResponseCode();
            if (code != HttpURLConnection.HTTP_OK) {
                throw new IllegalStateException("HTTP " + code);
            }
            StringBuilder sb = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                }
            }
            return sb.toString();
        } finally {
            connection.disconnect();
        }
    }
}
