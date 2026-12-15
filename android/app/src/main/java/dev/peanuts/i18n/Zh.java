package dev.peanuts.i18n;

import android.app.Activity;
import android.app.Application;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.TextView;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Simplified-Chinese UI text layer (ui-zh).
 *
 * One new package, one data file (assets/i18n/zh.tsv). Upstream Java gains only a few one-line hooks that hand
 * text to this class; the strings themselves live in the TSV, so upstream syncs keep the code hooks trivial and a
 * new translation is a TSV row, never a source edit.
 *
 * How text is caught:
 *   - ZhTextView / ZhButton translate on every setText; the two text factories (Ui.text,
 *     PUi.text) and the two button factories (Ui.button, PUi.button) create those subclasses.
 *   - install() registers a per-activity and per-dialog pre-draw pass (Zh.watch) that translates any other
 *     TextView in the tree (views made with new TextView directly, and dialogs' framework text views).
 *
 * Untranslated text falls through unchanged. Format strings with arguments and Canvas-drawn text are not covered.
 */
public final class Zh {
    private static final Map<String, String> TABLE = new HashMap<>();
    private static final Map<View, Boolean> WATCHED = new WeakHashMap<>();
    private static boolean loaded;

    private Zh() {}

    /** Loads assets/i18n/zh.tsv once (UTF-8, one "English<TAB>Chinese" row per line, lines starting with # skipped). */
    public static synchronized void ensure(android.content.Context c) {
        if (loaded || c == null) return;
        loaded = true;
        try (InputStreamReader r = new InputStreamReader(c.getApplicationContext().getAssets().open("i18n/zh.tsv"), StandardCharsets.UTF_8)) {
            StringBuilder text = new StringBuilder();
            char[] buf = new char[4096];
            int n;
            while ((n = r.read(buf)) > 0) text.append(buf, 0, n);
            for (String line : text.toString().split("\n")) {
                if (line.isEmpty() || line.charAt(0) == '#') continue;
                if (line.endsWith("\r")) line = line.substring(0, line.length() - 1);
                int tab = line.indexOf('\t');
                if (tab <= 0 || tab == line.length() - 1) continue;
                TABLE.put(line.substring(0, tab), line.substring(tab + 1));
            }
        } catch (Exception e) {
            // No table: every string stays English.
        }
    }

    /** The Chinese text for one exact UI string, or the input unchanged. */
    public static String t(String s) {
        if (s == null) return null;
        String v = TABLE.get(s);
        return v != null ? v : s;
    }

    public static CharSequence t(CharSequence s) {
        if (s == null) return null;
        String v = TABLE.get(s.toString());
        return v != null ? v : s;
    }

    /** Translates every TextView under v whose text is a row in the table. Called on pre-draw; idempotent. */
    public static void localize(View v) {
        if (v == null) return;
        if (v instanceof TextView) {
            TextView t = (TextView) v;
            CharSequence cur = t.getText();
            if (cur != null) {
                String tr = TABLE.get(cur.toString());
                if (tr != null && !tr.contentEquals(cur)) t.setText(tr);
            }
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            int n = g.getChildCount();
            for (int i = 0; i < n; i++) localize(g.getChildAt(i));
        }
    }

    /** Translates root's text views before every frame it draws (activity decor views, dialog windows). */
    public static void watch(final View root) {
        if (root == null || WATCHED.put(root, Boolean.TRUE) != null) return;
        try {
            root.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
                @Override public boolean onPreDraw() {
                    localize(root);
                    return true;
                }
            });
        } catch (RuntimeException e) {
            // A detached view's observer is unusable: the next activity pass watches a fresh one.
            WATCHED.remove(root);
        }
    }

    /** Called once from NxApp.onCreate: loads the table and watches every activity the process creates. */
    public static void install(Application app) {
        ensure(app);
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override public void onActivityCreated(Activity a, Bundle b) {}
            @Override public void onActivityStarted(Activity a) {}
            @Override public void onActivityResumed(Activity a) {
                if (a.getWindow() != null) watch(a.getWindow().getDecorView());
            }
            @Override public void onActivityPaused(Activity a) {}
            @Override public void onActivityStopped(Activity a) {}
            @Override public void onActivitySaveInstanceState(Activity a, Bundle b) {}
            @Override public void onActivityDestroyed(Activity a) {}
        });
    }
}
