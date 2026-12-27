package kr.mackey.jump;

import static android.view.KeyEvent.*;

final class KeyboardShortcut {
    private KeyboardShortcut() {}

    static boolean wordDeleteCandidate(int key, int scan, int modifiers, boolean windowsDown) {
        return scan == 14 && (key == KEYCODE_BACK ||
                (key == KEYCODE_DEL && (windowsDown || (modifiers & META_META_ON) != 0)));
    }

    // Android may replace Meta + Backspace with BACK and clear the Meta bits.
    // Only reverse this for a physical backspace on the same external keyboard.
    // The Windows key can be released first, so match the held DEL on key-up too.
    static int restore(int key, int scan, boolean sameKeyboard, boolean windowsDown,
                       boolean deleteDown, int action, int repeat) {
        if (key != KEYCODE_BACK || scan != 14 || !sameKeyboard) return key;
        if (action == ACTION_DOWN && repeat == 0) return windowsDown ? KEYCODE_DEL : key;
        return deleteDown ? KEYCODE_DEL : key;
    }
}
