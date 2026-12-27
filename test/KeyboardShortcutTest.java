package kr.mackey.jump;
import static android.view.KeyEvent.*;
public class KeyboardShortcutTest {
    static void expect(int want, int input, int scan, boolean same, boolean win, boolean del, int action, int repeat) {
        int actual = KeyboardShortcut.restore(input,scan,same,win,del,action,repeat);
        if (want != actual) throw new AssertionError("expected "+want+", received "+actual);
    }
    public static void main(String[] args) {
        int cmd = META_META_ON | META_META_LEFT_ON;
        int leftAlt = META_ALT_ON | META_ALT_LEFT_ON;
        if (!KeyboardShortcut.commandHeld(leftAlt,false) || !KeyboardShortcut.commandHeld(0,true)
                || KeyboardShortcut.commandHeld(META_ALT_ON | META_ALT_RIGHT_ON,false)
                || KeyboardShortcut.commandHeld(META_META_ON | META_META_LEFT_ON,false)
                || KeyboardShortcut.commandHeld(0,false))
            throw new AssertionError("Physical Command detection");
        if (KeyboardShortcut.commandModifiers(0,leftAlt)!=cmd
                || KeyboardShortcut.commandModifiers(cmd,0)!=cmd
                || KeyboardShortcut.commandModifiers(0,leftAlt|META_SHIFT_RIGHT_ON)
                    !=(cmd|META_SHIFT_ON|META_SHIFT_RIGHT_ON)
                || KeyboardShortcut.commandModifiers(cmd,leftAlt|META_CTRL_ON|META_META_ON)
                    !=(cmd|META_CTRL_ON|META_ALT_ON|META_ALT_LEFT_ON))
            throw new AssertionError("Shortcut modifiers");
        if (KeyboardShortcut.commandKey(KEYCODE_BACK,1)!=KEYCODE_ESCAPE
                || KeyboardShortcut.commandKey(KEYCODE_BACK,14)!=KEYCODE_BACK
                || KeyboardShortcut.commandKey(KEYCODE_BACK,158)!=KEYCODE_BACK)
            throw new AssertionError("Escape vs Back");
        System.out.println("Left Alt, missing modifier down, Shift, Control, Option, Escape and Back OK");
        if (!KeyboardShortcut.wordDeleteCandidate(KEYCODE_BACK,14,0,false)
                || !KeyboardShortcut.wordDeleteCandidate(KEYCODE_DEL,14,META_META_ON,false)
                || !KeyboardShortcut.wordDeleteCandidate(KEYCODE_DEL,14,0,true)
                || KeyboardShortcut.wordDeleteCandidate(KEYCODE_BACK,158,META_META_ON,true)
                || KeyboardShortcut.wordDeleteCandidate(KEYCODE_BACK,0,0,false)
                || KeyboardShortcut.wordDeleteCandidate(KEYCODE_DEL,14,0,false))
            throw new AssertionError("Disconnected input filter");
        expect(KEYCODE_DEL,KEYCODE_BACK,14,true,true,false,ACTION_DOWN,0);
        expect(KEYCODE_DEL,KEYCODE_BACK,14,true,true,true,ACTION_DOWN,1);
        expect(KEYCODE_DEL,KEYCODE_BACK,14,true,true,true,ACTION_UP,0);
        expect(KEYCODE_DEL,KEYCODE_BACK,14,true,false,true,ACTION_UP,0);
        expect(KEYCODE_BACK,KEYCODE_BACK,14,true,true,false,ACTION_UP,0);
        expect(KEYCODE_BACK,KEYCODE_BACK,14,true,false,false,ACTION_DOWN,0);
        expect(KEYCODE_BACK,KEYCODE_BACK,14,false,true,false,ACTION_DOWN,0);
        for (int scan : new int[]{0,1,111,158,275,278}) {
            expect(KEYCODE_BACK,KEYCODE_BACK,scan,true,true,false,ACTION_DOWN,0);
            expect(KEYCODE_BACK,KEYCODE_BACK,scan,true,true,true,ACTION_UP,0);
        }
        for (int key : new int[]{KEYCODE_DEL,KEYCODE_FORWARD_DEL,KEYCODE_ESCAPE,KEYCODE_A,KEYCODE_HOME})
            expect(key,key,14,true,true,false,ACTION_DOWN,0);
        System.out.println("Word delete: down, repeat, both release orders, ordinary Back, mouse, device and key isolation OK");
    }
}
