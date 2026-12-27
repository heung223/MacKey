package kr.mackey.jump;
import static android.view.KeyEvent.*;
public class KeyboardShortcutTest {
    static void expect(int want, int input, int scan, boolean same, boolean win, boolean del, int action, int repeat) {
        int actual = KeyboardShortcut.restore(input,scan,same,win,del,action,repeat);
        if (want != actual) throw new AssertionError("expected "+want+", received "+actual);
    }
    public static void main(String[] args) {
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
