package kr.mackey.jump;

import android.view.InputDevice;
import android.view.KeyCharacterMap;
import android.view.KeyEvent;
import static android.view.KeyEvent.*;

final class MouseNav {
    private MouseNav() {}

    private static boolean mouseSource(int sources) {
        return (sources & InputDevice.SOURCE_MOUSE) == InputDevice.SOURCE_MOUSE
                || (sources & InputDevice.SOURCE_MOUSE_RELATIVE) == InputDevice.SOURCE_MOUSE_RELATIVE;
    }

    static int bracket(boolean external, int sources, int eventSource, int keyboardType, int key, int scan) {
        if (!external || !mouseSource(sources) || scan == 14) return 0;
        // Some receivers expose a single device for both a keyboard and a mouse.
        // A keyboard event from such a device needs a mouse button scan code.
        boolean backButton = scan == 275 || scan == 278;
        boolean forwardButton = scan == 276 || scan == 277;
        if (!mouseSource(eventSource) && keyboardType == InputDevice.KEYBOARD_TYPE_ALPHABETIC
                && !backButton && !forwardButton) return 0;
        if (key == KEYCODE_BACK) return KEYCODE_LEFT_BRACKET;
        if (key == KEYCODE_FORWARD) return KEYCODE_RIGHT_BRACKET;
        if (key == KEYCODE_UNKNOWN) {
            if (backButton) return KEYCODE_LEFT_BRACKET;
            if (forwardButton) return KEYCODE_RIGHT_BRACKET;
        }
        return 0;
    }

    static int bracket(KeyEvent event) {
        if (event.getAction() == ACTION_MULTIPLE || event.getDeviceId() < 0) return 0;
        InputDevice device = event.getDevice();
        if (device == null || device.isVirtual()) return 0;
        return bracket(device.isExternal(), device.getSources(), event.getSource(),
                device.getKeyboardType(), event.getKeyCode(), event.getScanCode());
    }

    private static int keyboard() {
        for (int id : InputDevice.getDeviceIds()) {
            InputDevice d = InputDevice.getDevice(id);
            if (d != null && d.isExternal() && d.getKeyboardType() == InputDevice.KEYBOARD_TYPE_ALPHABETIC)
                return id;
        }
        return KeyCharacterMap.VIRTUAL_KEYBOARD;
    }

    interface Output { void send(int action, int key, int mods, int scan); }

    static void chord(int key, int state, Output output) {
        boolean addCmd = (state & META_META_ON) == 0;
        int mods = addCmd ? state | META_META_ON | META_META_LEFT_ON : state;
        int scan = key == KEYCODE_LEFT_BRACKET ? 26 : 27;
        if (addCmd) output.send(ACTION_DOWN, KEYCODE_META_LEFT, mods, 125);
        try {
            output.send(ACTION_DOWN, key, mods, scan);
            output.send(ACTION_UP, key, mods, scan);
        } finally {
            if (addCmd) output.send(ACTION_UP, KEYCODE_META_LEFT, state, 125);
        }
    }

    static void send(int key, int state, long now, java.util.function.Consumer<KeyEvent> dest) {
        int id = keyboard();
        chord(key, state, (action, code, mods, scan) -> dest.accept(new KeyEvent(
                now, now, action, code, 0, mods, id, scan, 0, InputDevice.SOURCE_KEYBOARD)));
    }
}
