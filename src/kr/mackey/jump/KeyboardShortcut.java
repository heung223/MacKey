package kr.mackey.jump;

import static android.view.KeyEvent.*;

final class KeyboardShortcut {
    private KeyboardShortcut() {}

    // Android can start delivering events partway through a shortcut, e.g. after
    // Jump opens its editor. Restore the chord from the current hardware flags.
    static boolean commandHeld(int hardware, boolean leftAltDown) {
        return leftAltDown || (hardware & META_ALT_LEFT_ON) != 0 ||
                ((hardware & META_ALT_ON) != 0 && (hardware & META_ALT_RIGHT_ON) == 0);
    }

    static int commandModifiers(int held, int hardware) {
        int out = held | META_META_ON | META_META_LEFT_ON;
        int shift = hardware & META_SHIFT_MASK;
        int control = hardware & META_CTRL_MASK;
        if (shift != 0) out |= shift | META_SHIFT_ON;
        if (control != 0) out |= control | META_CTRL_ON;
        if ((hardware & META_META_MASK) != 0) out |= META_ALT_ON | META_ALT_LEFT_ON;
        return out;
    }

    static int commandKey(int key, int scan) {
        // Some keyboards report physical Escape as Android Back.
        return key == KEYCODE_BACK && scan == 1 ? KEYCODE_ESCAPE : key;
    }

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
