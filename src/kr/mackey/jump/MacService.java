package kr.mackey.jump;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.InputMethod;
import android.content.Intent;
import android.os.SystemClock;
import android.os.Handler;
import android.os.Looper;
import android.hardware.input.InputManager;
import android.view.InputDevice;
import android.view.KeyEvent;
import android.view.accessibility.AccessibilityEvent;
import android.view.inputmethod.EditorInfo;
import android.widget.Toast;
import java.util.LinkedHashMap;
import java.util.Map;
import static android.view.KeyEvent.*;

public final class MacService extends AccessibilityService implements InputManager.InputDeviceListener {
    static final String[] CLIENTS = {"com.p5sys.jump.android", "com.p5sys.android.jump"};
    static MacService live;
    static boolean testing;
    static boolean connectedOnce;
    static boolean sentOnce;
    private boolean foreground;
    private long nextHint;
    private final Map<Integer, KeyEvent> pressed = new LinkedHashMap<>();
    private InputMethod.AccessibilityInputConnection channel;
    private int deviceId;
    private final java.util.Set<Integer> commandKeys = new java.util.HashSet<>();
    private boolean syntheticCommand;
    static final String LOCAL = "localDubeol";
    static final String KOREAN = "useHangul";
    static final String FAST = "fastHangul";
    static final String HOST = "hostComposition";
    private final TypingPace pace = new TypingPace();
    private final Dubeol composer = new Dubeol();
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable idleCommit = () -> {
        flush();
        pace.reset();
    };
    private final java.util.Set<Integer> typed = new java.util.HashSet<>();
    private EditorInfo compositionTarget;
    private Toast languageToast;

    private boolean local() {
        return getSharedPreferences("settings", MODE_PRIVATE).getBoolean(LOCAL, true);
    }

    private boolean host() {
        return getSharedPreferences("settings", MODE_PRIVATE).getBoolean(HOST, false);
    }

    private boolean korean() {
        return getSharedPreferences("settings", MODE_PRIVATE).getBoolean(KOREAN, true);
    }

    static boolean jump(String pkg) {
        for (String id : CLIENTS) if (id.equals(pkg)) return true;
        return false;
    }

    boolean enabled() {
        return getSharedPreferences("settings", MODE_PRIVATE).getBoolean("active", true);
    }

    private boolean eligible(String pkg) {
        return jump(pkg) || (testing && getPackageName().equals(pkg));
    }

    boolean wantsBridge(String pkg) {
        return eligible(pkg) && enabled() && local()
                && getSharedPreferences("settings", MODE_PRIVATE).getBoolean(MouseIme.OPT_IN, false);
    }

    private String currentIme() {
        return android.provider.Settings.Secure.getString(getContentResolver(),
                android.provider.Settings.Secure.DEFAULT_INPUT_METHOD);
    }

    void restoreIme() {
        android.content.SharedPreferences prefs = getSharedPreferences("settings", MODE_PRIVATE);
        String previous = prefs.getString(MouseIme.PREVIOUS,null);
        if (previous != null && !MouseIme.ID.equals(previous) && MouseIme.ID.equals(currentIme())) {
            try { getSoftKeyboardController().switchToInputMethod(previous); }
            catch (RuntimeException unavailable) { /* MouseIme also restores on the next editor. */ }
        }
    }

    private void bridge(EditorInfo info) {
        if (info == null || info.packageName == null) return;
        if (!wantsBridge(info.packageName)) { restoreIme(); return; }
        String old = currentIme();
        if (old == null || old.isEmpty() || MouseIme.ID.equals(old) || !MouseIme.available(this)) return;
        getSharedPreferences("settings", MODE_PRIVATE).edit().putString(MouseIme.PREVIOUS,old).apply();
        try { getSoftKeyboardController().switchToInputMethod(MouseIme.ID); }
        catch (RuntimeException unavailable) { /* Keep using the original keyboard. */ }
    }

    @Override protected void onServiceConnected() {
        android.content.SharedPreferences prefs = getSharedPreferences("settings", MODE_PRIVATE);
        if (!prefs.getBoolean("localDefault127",false)) {
            android.content.SharedPreferences.Editor edit = prefs.edit().putBoolean("localDefault127",true);
            if (host()) edit.putBoolean(HOST,false).putBoolean(KOREAN,true);
            edit.apply();
        }
        live = this;
        getSystemService(InputManager.class).registerInputDeviceListener(this, null);
    }

    @Override public void onInputDeviceAdded(int id) {}
    @Override public void onInputDeviceChanged(int id) {}
    @Override public void onInputDeviceRemoved(int id) {
        if (deviceId == id) releaseKeys();
    }

    @Override public InputMethod onCreateInputMethod() {
        return new InputMethod(this) {
            @Override public void onStartInput(EditorInfo info, boolean restarting) {
                super.onStartInput(info, restarting);
                if (compositionTarget != info) clearComposition();
                foreground = info != null && eligible(info.packageName);
                if (foreground && jump(info.packageName) && getCurrentInputConnection() != null) {
                    connectedOnce = true;
                }
                bridge(info);
            }
            @Override public void onFinishInput() {
                releaseKeys();
                super.onFinishInput();
            }
        };
    }

    @Override public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event.getEventType() != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return;
        CharSequence pkg = event.getPackageName();
        if (pkg == null) return;
        // Showing the soft keyboard changes the reported window, while the editor keeps focus.
        String imeId = android.provider.Settings.Secure.getString(getContentResolver(),
                android.provider.Settings.Secure.DEFAULT_INPUT_METHOD);
        if (imeId != null && imeId.startsWith(pkg.toString() + "/")) return;
        boolean wasForeground = foreground;
        foreground = eligible(pkg.toString());
        if (!wasForeground && jump(pkg.toString())) {
            sentOnce = false;
            connectedOnce = false;
        }
        if (!foreground) {
            releaseKeys();
            restoreIme();
        }
    }

    @Override public void onInterrupt() { releaseKeys(); }

    @Override public boolean onUnbind(Intent intent) {
        releaseKeys();
        restoreIme();
        getSystemService(InputManager.class).unregisterInputDeviceListener(this);
        live = null;
        return super.onUnbind(intent);
    }

    // Only send the releases for keys that this service actually forwarded.
    void releaseKeys() {
        clearComposition();
        typed.clear();
        commandKeys.clear();
        syntheticCommand = false;
        if (channel != null) {
            KeyEvent[] held = pressed.values().toArray(new KeyEvent[0]);
            for (int i = held.length - 1; i >= 0; i--) {
                KeyEvent e = held[i];
                pressed.remove(e.getKeyCode());
                try {
                    send(e, mapped(e.getKeyCode()), ACTION_UP, meta(), 0, SystemClock.uptimeMillis());
                } catch (RuntimeException disconnected) { break; }
            }
        }
        pressed.clear();
        channel = null;
    }

    private static int mapped(int key) {
        if (key == KEYCODE_ALT_LEFT) return KEYCODE_META_LEFT;
        if (key == KEYCODE_META_LEFT) return KEYCODE_ALT_LEFT;
        return key;
    }

    private static int flag(int key) {
        switch (key) {
            case KEYCODE_META_LEFT: return META_META_LEFT_ON | META_META_ON;
            case KEYCODE_META_RIGHT: return META_META_RIGHT_ON | META_META_ON;
            case KEYCODE_ALT_LEFT: return META_ALT_LEFT_ON | META_ALT_ON;
            case KEYCODE_ALT_RIGHT: return META_ALT_RIGHT_ON | META_ALT_ON;
            case KEYCODE_CTRL_LEFT: return META_CTRL_LEFT_ON | META_CTRL_ON;
            case KEYCODE_CTRL_RIGHT: return META_CTRL_RIGHT_ON | META_CTRL_ON;
            case KEYCODE_SHIFT_LEFT: return META_SHIFT_LEFT_ON | META_SHIFT_ON;
            case KEYCODE_SHIFT_RIGHT: return META_SHIFT_RIGHT_ON | META_SHIFT_ON;
            default: return 0;
        }
    }

    private int meta() {
        int state = 0;
        for (int key : pressed.keySet()) state |= flag(mapped(key));
        return state;
    }

    private void send(KeyEvent src, int key, int action, int mods, int repeat, long time) {
        int scan = src.getScanCode();
        if (key != src.getKeyCode()) {
            switch (key) {
                case KEYCODE_META_LEFT: scan = 125; break;
                case KEYCODE_ALT_LEFT: scan = 56; break;
                case KEYCODE_CTRL_LEFT: scan = 29; break;
                case KEYCODE_SPACE: scan = 57; break;
                default: scan = 0;
            }
        }
        channel.sendKeyEvent(new KeyEvent(src.getDownTime(), time, action, key, repeat,
              mods, src.getDeviceId(), scan, 0, InputDevice.SOURCE_KEYBOARD));
    }

    private void switchLanguage(KeyEvent e) {
        if (local() && e.getKeyCode() == KEYCODE_CAPS_LOCK && (meta() & META_SHIFT_ON) != 0
                && (meta() & (META_CTRL_ON | META_ALT_ON | META_META_ON)) == 0) {
            // Same local Hangul selection as before, without showing typed text.
            getSharedPreferences("settings", MODE_PRIVATE).edit()
                    .putBoolean(HOST,false).putBoolean(KOREAN,true).apply();
            if (languageToast != null) languageToast.cancel();
            languageToast = Toast.makeText(this, "MacKey  ·  한글", Toast.LENGTH_SHORT);
            languageToast.show();
            return;
        }
        if (local() && e.getKeyCode() == KEYCODE_CAPS_LOCK && (meta() & META_CTRL_ON) != 0) {
            boolean next = !host();
            getSharedPreferences("settings", MODE_PRIVATE).edit().putBoolean(HOST,next).apply();
            if (languageToast != null) languageToast.cancel();
            languageToast = Toast.makeText(this, next ? "맥 조합  ·  맥에서 두벌식을 선택하세요"
                    : "태블릿 조합  ·  맥은 ABC로 두세요", Toast.LENGTH_SHORT);
            languageToast.show();
            return;
        }
        if (local() && !host()) {
            boolean next = !korean();
            getSharedPreferences("settings", MODE_PRIVATE).edit().putBoolean(KOREAN,next).apply();
            if (languageToast != null) languageToast.cancel();
            languageToast = Toast.makeText(this, next ? "MacKey  ·  한글" : "MacKey  ·  ABC", Toast.LENGTH_SHORT);
            languageToast.show();
            return;
        }
        int state = meta();
        boolean addCtrl = (state & META_CTRL_ON) == 0;
        int ctrlState = state | (addCtrl ? flag(KEYCODE_CTRL_LEFT) : 0);
        long t = e.getEventTime();
        if (addCtrl) send(e, KEYCODE_CTRL_LEFT, ACTION_DOWN, ctrlState, 0, t);
        send(e, KEYCODE_SPACE, ACTION_DOWN, ctrlState, 0, t);
        send(e, KEYCODE_SPACE, ACTION_UP, ctrlState, 0, t);
        if (addCtrl) send(e, KEYCODE_CTRL_LEFT, ACTION_UP, state, 0, t);
    }

    private void clearComposition() {
        handler.removeCallbacks(idleCommit);
        composer.clear();
        pace.reset();
        compositionTarget = null;
    }

    private void flush() {
        handler.removeCallbacks(idleCommit);
        if (composer.empty()) return;
        InputMethod ime = getInputMethod();
        EditorInfo target = compositionTarget;
        compositionTarget = null;
        String last = composer.take();
        if (!foreground || !enabled() || ime == null || target == null ||
                ime.getCurrentInputEditorInfo() != target || !eligible(target.packageName)) return;
        InputMethod.AccessibilityInputConnection dest = ime.getCurrentInputConnection();
        if (dest != null) {
            try { dest.commitText(last, 1, null); }
            catch (RuntimeException disconnected) { clearComposition(); }
        }
    }

    private void schedule(EditorInfo target, long eventTime) {
        handler.removeCallbacks(idleCommit);
        compositionTarget = target;
        if (composer.empty()) {
            compositionTarget = null;
            return;
        }
        pace.note(eventTime);
        android.content.SharedPreferences prefs = getSharedPreferences("settings", MODE_PRIVATE);
        int wait = pace.delay(composer.single(), prefs.getBoolean(FAST,true));
        // A queued Bluetooth event must still get its full composition window.
        handler.postDelayed(idleCommit, wait);
    }

    private boolean typeHangul(KeyEvent event, EditorInfo info) {
        int key = event.getKeyCode();
        int state = meta();
        if (!local() || host() || !korean() || (state & (META_META_ON|META_ALT_ON|META_CTRL_ON)) != 0) return false;
        if (key == KEYCODE_DEL) {
            if (!composer.erase()) return false;
        } else if (key >= KEYCODE_A && key <= KEYCODE_Z) {
            String done = composer.feed(key - KEYCODE_A, (state & META_SHIFT_ON) != 0);
            if (!done.isEmpty()) channel.commitText(done, 1, null);
        } else return false;
        typed.add(key);
        schedule(info, event.getEventTime());
        return true;
    }

    private boolean directTyping(int key, KeyEvent event) {
        if (!local()) return false;
        if (key >= KEYCODE_A && key <= KEYCODE_Z) return true;
        if (key >= KEYCODE_0 && key <= KEYCODE_9) return true;
        if (key >= KEYCODE_NUMPAD_0 && key <= KEYCODE_NUMPAD_RIGHT_PAREN) return true;
        switch (key) {
            case KEYCODE_SPACE: case KEYCODE_TAB: case KEYCODE_ENTER:
            case KEYCODE_DEL: case KEYCODE_FORWARD_DEL: case KEYCODE_ESCAPE:
            case KEYCODE_DPAD_LEFT: case KEYCODE_DPAD_RIGHT:
            case KEYCODE_DPAD_UP: case KEYCODE_DPAD_DOWN:
            case KEYCODE_MOVE_HOME: case KEYCODE_MOVE_END:
            case KEYCODE_PAGE_UP: case KEYCODE_PAGE_DOWN: case KEYCODE_INSERT:
                return true;
            default: return event.isPrintingKey();
        }
    }

    private static boolean systemButton(int key) {
        switch (key) {
            case KEYCODE_POWER: case KEYCODE_SLEEP: case KEYCODE_WAKEUP:
            case KEYCODE_HOME: case KEYCODE_BACK: case KEYCODE_APP_SWITCH:
            case KEYCODE_VOLUME_UP: case KEYCODE_VOLUME_DOWN: case KEYCODE_VOLUME_MUTE:
            case KEYCODE_BRIGHTNESS_UP: case KEYCODE_BRIGHTNESS_DOWN:
                return true;
            default: return KeyEvent.isMediaSessionKey(key);
        }
    }

    boolean mouse(KeyEvent event) {
        if (!foreground || !enabled()) return false;
        int bracket = MouseNav.bracket(event);
        if (bracket == 0) return false;
        if (event.getAction() != ACTION_DOWN || event.getRepeatCount() != 0 || event.isCanceled()) return true;
        InputMethod ime = getInputMethod();
        EditorInfo info = ime == null ? null : ime.getCurrentInputEditorInfo();
        InputMethod.AccessibilityInputConnection active = ime == null ? null : ime.getCurrentInputConnection();
        if (info == null || !eligible(info.packageName) || active == null) {
            Toast.makeText(this, "Jump 하단의 키보드 버튼으로 입력을 연결하세요.", Toast.LENGTH_SHORT).show();
            return true;
        }
        try {
            flush();
            pace.reset();
            MouseNav.send(bracket, meta(), SystemClock.uptimeMillis(), active::sendKeyEvent);
            if (jump(info.packageName)) sentOnce = true;
        } catch (RuntimeException disconnected) {
            releaseKeys();
        }
        return true;
    }

    private void showInputHint(KeyEvent event) {
        if (event.getAction() != ACTION_DOWN || event.getRepeatCount() != 0
                || SystemClock.uptimeMillis() <= nextHint) return;
        nextHint = SystemClock.uptimeMillis() + 8000;
        Toast.makeText(this, "Jump 화면 아래의 키보드 버튼을 눌러 주세요.", Toast.LENGTH_SHORT).show();
    }

    // A real Alt press stays held across shortcuts, including repeated Tab presses.
    // If only the chord reaches us, pair the missing modifier with the last key-up.
    private void sendCommand(KeyEvent event, int key, boolean down) {
        int state = KeyboardShortcut.commandModifiers(meta(), event.getMetaState());
        if (down && !pressed.containsKey(KEYCODE_ALT_LEFT)) {
            pressed.put(KEYCODE_ALT_LEFT, new KeyEvent(event.getEventTime(), event.getEventTime(),
                    ACTION_DOWN, KEYCODE_ALT_LEFT, 0, 0, event.getDeviceId(), 56, 0,
                    InputDevice.SOURCE_KEYBOARD));
            syntheticCommand = true;
            send(pressed.get(KEYCODE_ALT_LEFT), KEYCODE_META_LEFT, ACTION_DOWN,
                    state, 0, event.getEventTime());
        }
        if (down) {
            commandKeys.add(key);
            pressed.putIfAbsent(key, new KeyEvent(event));
        } else {
            commandKeys.remove(key);
            pressed.remove(key);
        }
        send(event, key, event.getAction(), state, event.getRepeatCount(), event.getEventTime());
        if (!down && syntheticCommand && commandKeys.isEmpty()) {
            KeyEvent modifier = pressed.remove(KEYCODE_ALT_LEFT);
            syntheticCommand = false;
            if (modifier != null) send(modifier, KEYCODE_META_LEFT, ACTION_UP, meta(), 0, event.getEventTime());
        }
    }

    @Override protected boolean onKeyEvent(KeyEvent event) {
        int key = event.getKeyCode();
        if ((key == KEYCODE_BACK || key == KEYCODE_FORWARD || key == KEYCODE_UNKNOWN) && mouse(event)) return true;
        if (!foreground || !enabled() || !event.isFromSource(InputDevice.SOURCE_KEYBOARD)
            || event.getDeviceId() < 0 || event.getAction() == ACTION_MULTIPLE)
            return false;
        InputDevice device = event.getDevice();
        if (device == null || !device.isExternal() || device.getKeyboardType() != InputDevice.KEYBOARD_TYPE_ALPHABETIC)
            return false;
        boolean windowsDown = deviceId == event.getDeviceId() && pressed.containsKey(KEYCODE_META_LEFT);
        boolean altDown = deviceId == event.getDeviceId() && pressed.containsKey(KEYCODE_ALT_LEFT);
        boolean command = KeyboardShortcut.commandHeld(event.getMetaState(), altDown);
        if (command || (deviceId == event.getDeviceId() && commandKeys.contains(KEYCODE_ESCAPE)))
            key = KeyboardShortcut.commandKey(key, event.getScanCode());
        boolean wordDelete = KeyboardShortcut.wordDeleteCandidate(key, event.getScanCode(),
                event.getMetaState(), windowsDown);
        if (key == KEYCODE_BACK) {
            key = KeyboardShortcut.restore(key, event.getScanCode(), deviceId == event.getDeviceId(),
                    pressed.containsKey(KEYCODE_META_LEFT), pressed.containsKey(KEYCODE_DEL),
                    event.getAction(), event.getRepeatCount());
            if (key == KEYCODE_BACK) {
                // Never turn an unpaired Backspace into navigation or an unintended deletion.
                if (wordDelete) showInputHint(event);
                return wordDelete;
            }
            event = new KeyEvent(event.getDownTime(), event.getEventTime(), event.getAction(),
                    key, event.getRepeatCount(), event.getMetaState(), event.getDeviceId(),
                    event.getScanCode(), event.getFlags(), event.getSource());
        }
        if (systemButton(key)) return false;
        InputMethod ime = getInputMethod();
        EditorInfo info = ime == null ? null : ime.getCurrentInputEditorInfo();
        InputMethod.AccessibilityInputConnection active = ime == null ? null : ime.getCurrentInputConnection();
        boolean language = key == KEYCODE_CAPS_LOCK || event.getScanCode() == 58
                || key == KEYCODE_LANGUAGE_SWITCH || key == KEYCODE_ALT_RIGHT
                || event.getScanCode() == 122;
        if (info == null || !eligible(info.packageName) || active == null) {
            if (wordDelete || language || command || key == KEYCODE_ALT_LEFT || key == KEYCODE_META_LEFT)
                showInputHint(event);
            return wordDelete;
        }
        if (channel != null && deviceId != event.getDeviceId()) releaseKeys();
        boolean down = event.getAction() == ACTION_DOWN;
        if (!down && typed.remove(key)) return true;
        boolean held = pressed.containsKey(key);
        if (key == KEYCODE_ALT_LEFT && syntheticCommand) {
            syntheticCommand = false;
            if (down) return true;
        }
        boolean shortcut = !language && flag(key) == 0 && (commandKeys.contains(key)
                || (down && !held && command));
        if (language && (!down || event.getRepeatCount() > 0)) return true;
        if (!held && (!down || (event.getRepeatCount() > 0 && !typed.contains(key)))) return false;
        if (!held && !language && !shortcut && flag(key) == 0 && meta() == 0 && !directTyping(key, event))
            return false;
        deviceId = event.getDeviceId();
        channel = active;
        try {
            if (down && !held && !language && !shortcut && typeHangul(event,info)) {
                if (jump(info.packageName)) sentOnce = true;
                return true;
            }
            if (down && key != KEYCODE_SHIFT_LEFT && key != KEYCODE_SHIFT_RIGHT) {
                flush();
                pace.reset();
            }
            if (shortcut) {
                sendCommand(event, key, down);
            } else if (language) {
                switchLanguage(event);
            } else {
                if (down && !held) {
                    typed.remove(key);
                    pressed.put(key, new KeyEvent(event));
                }
                else if (!down) pressed.remove(key);
                if (flag(key) == 0 || event.getRepeatCount() == 0)
                    send(event, mapped(key), event.getAction(), meta() |
                        (event.getMetaState() & (META_NUM_LOCK_ON | META_SCROLL_LOCK_ON)),
                        event.getRepeatCount(), event.getEventTime());
            }
            if (jump(info.packageName)) sentOnce = true;
            return true;
        } catch (RuntimeException disconnected) {
            releaseKeys();
            if (wordDelete) showInputHint(event);
            return wordDelete;
        }
    }
}
