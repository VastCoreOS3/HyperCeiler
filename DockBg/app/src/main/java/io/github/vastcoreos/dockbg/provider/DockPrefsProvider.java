package io.github.vastcoreos.dockbg.provider;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.SharedPreferences;
import android.content.UriMatcher;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;

import io.github.vastcoreos.dockbg.util.Prefs;

/**
 * 只做两件事：给 system_server / SystemUI 读「实时」的 Dock 几何参数与桌面布局快照。
 * 读不到时调用方会回落到 remote prefs，所以这里失败不影响功能，只影响改配置后是否立刻生效。
 */
public class DockPrefsProvider extends ContentProvider {

    public static final String AUTHORITY = "io.github.vastcoreos.dockbg.provider.sharedprefs";
    public static final Uri PREF_URI = Uri.parse("content://" + AUTHORITY + "/pref");
    public static final Uri GEOMETRY_URI = Uri.parse("content://" + AUTHORITY + "/dock_geometry");

    private static final UriMatcher MATCHER = new UriMatcher(UriMatcher.NO_MATCH);
    private static final int CODE_GEOMETRY = 1;
    private static final int CODE_LAYOUT = 2;

    private static final String[] GEOMETRY_COLUMNS = {
        "custom_enable", "add_blur", "bg_color", "bg_height",
        "margin_horizontal", "margin_bottom", "bg_radius", "home_mode"
    };

    static {
        MATCHER.addURI(AUTHORITY, "dock_geometry", CODE_GEOMETRY);
        MATCHER.addURI(AUTHORITY, "home_layout", CODE_LAYOUT);
    }

        private SharedPreferences prefs;

    @Override
    public boolean onCreate() {
        try {
            if (getContext() != null) Prefs.attach(getContext());
            prefs = Prefs.getSharedPreferences();
            return true;
        } catch (Throwable throwable) {
            return false;
        }
    }

        @Override
    public Cursor query(Uri uri, String[] projection, String selection,
        String[] selectionArgs, String sortOrder) {
        final int code = MATCHER.match(uri);
        if (code == CODE_LAYOUT) return HomeLayoutPrefsSnapshot.cursor(prefs);
        if (code != CODE_GEOMETRY || prefs == null) return null;
        final MatrixCursor cursor = new MatrixCursor(GEOMETRY_COLUMNS, 1);
        cursor.addRow(new Object[] {
            Prefs.getBoolean(Prefs.KEY_BG_ENABLE, false) ? 1 : 0,
            Prefs.getStringAsInt(Prefs.KEY_BG_STYLE, 1),
            Prefs.getInt(Prefs.KEY_BG_COLOR, 0),
            Prefs.getInt(Prefs.KEY_HEIGHT, 150),
            Prefs.getInt(Prefs.KEY_MARGIN_H, 25),
            Prefs.getInt(Prefs.KEY_MARGIN_B, 15),
            Prefs.getInt(Prefs.KEY_RADIUS, 30),
            homeMode()
        });
        return cursor;
    }

    private static int homeMode() {
        try {
            return Integer.parseInt(Prefs.getString(Prefs.KEY_HOME_MODE, "0"));
        } catch (RuntimeException ignored) {
            return 0;
        }
    }

        @Override
    public String getType(Uri uri) {
        return null;
    }

        @Override
    public Uri insert(Uri uri, ContentValues values) {
        throw new UnsupportedOperationException("只读");
    }

    @Override
    public int delete(Uri uri, String selection, String[] selectionArgs) {
        throw new UnsupportedOperationException("只读");
    }

    @Override
    public int update(Uri uri, ContentValues values, String selection,
        String[] selectionArgs) {
        throw new UnsupportedOperationException("只读");
    }
}
