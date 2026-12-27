package kr.mackey.jump;

import android.content.Context;
import android.content.SharedPreferences;
import android.inputmethodservice.InputMethodService;
import android.view.KeyEvent;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodInfo;
import android.view.inputmethod.InputMethodManager;

public final class MouseIme extends InputMethodService {
    static final String ID = "kr.mackey.jump/.MouseIme";
    static final String OPT_IN = "mxBridge";
    static final String PREVIOUS = "mxPreviousIme";

    static boolean available(Context ctx) {
        for (InputMethodInfo ime : ctx.getSystemService(InputMethodManager.class).getEnabledInputMethodList())
            if (ID.equals(ime.getId())) return true;
        return false;
    }

    @Override public boolean onEvaluateInputViewShown() { return false; }

    private boolean target(EditorInfo info) {
        MacService service = MacService.live;
        return service != null && info != null && service.wantsBridge(info.packageName);
    }

    @Override public void onStartInput(EditorInfo info, boolean restarting) {
        super.onStartInput(info, restarting);
        if (target(info) || info == null || info.packageName == null) return;
        // Also restore on the next editor if accessibility was turned off or the process restarted.
        SharedPreferences prefs = getSharedPreferences("settings", MODE_PRIVATE);
        String old = prefs.getString(PREVIOUS, null);
        if (old != null && !old.equals(ID)) {
            for (InputMethodInfo ime : getSystemService(InputMethodManager.class).getEnabledInputMethodList()) {
                if (old.equals(ime.getId())) {
                    switchInputMethod(old);
                    return;
                }
            }
        }
        if (!switchToPreviousInputMethod()) getSystemService(InputMethodManager.class).showInputMethodPicker();
    }

    private boolean navigate(KeyEvent e) {
        int key = e.getKeyCode();
        if (key != KeyEvent.KEYCODE_BACK && key != KeyEvent.KEYCODE_FORWARD
                && key != KeyEvent.KEYCODE_UNKNOWN) return false;
        return target(getCurrentInputEditorInfo()) && MacService.live.mouse(e);
    }

    @Override public boolean onKeyDown(int key, KeyEvent e) {
        return navigate(e) || super.onKeyDown(key, e);
    }

    @Override public boolean onKeyUp(int key, KeyEvent e) {
        return navigate(e) || super.onKeyUp(key, e);
    }
}
