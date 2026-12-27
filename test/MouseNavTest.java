package kr.mackey.jump;
import static android.view.KeyEvent.*;
import static android.view.InputDevice.*;
import java.util.ArrayList;
import java.util.Arrays;
public class MouseNavTest {
    static void check(boolean ok) { if (!ok) throw new AssertionError(); }
    public static void main(String[] args) {
        for (int dir = 0; dir < 2; dir++) {
            int bracket = dir == 0 ? KEYCODE_LEFT_BRACKET : KEYCODE_RIGHT_BRACKET;
            int key = dir == 0 ? KEYCODE_BACK : KEYCODE_FORWARD;
            int mouse = SOURCE_MOUSE;
            int composite = mouse | SOURCE_KEYBOARD;
            int none = KEYBOARD_TYPE_NONE;
            int keyboard = KEYBOARD_TYPE_ALPHABETIC;
            check(MouseNav.bracket(true,mouse,mouse,none,key,0)==bracket);
            check(MouseNav.bracket(true,mouse,mouse,none,KEYCODE_UNKNOWN,275+dir)==bracket);
            check(MouseNav.bracket(true,mouse,mouse,none,KEYCODE_UNKNOWN,278-dir)==bracket);
            check(MouseNav.bracket(true,SOURCE_MOUSE_RELATIVE,SOURCE_MOUSE_RELATIVE,none,key,0)==bracket);
            check(MouseNav.bracket(true,composite,SOURCE_KEYBOARD,none,key,0)==bracket);
            check(MouseNav.bracket(true,composite,SOURCE_KEYBOARD,keyboard,key,275+dir)==bracket);
            check(MouseNav.bracket(true,composite,mouse,keyboard,key,0)==bracket);
            check(MouseNav.bracket(false,mouse,mouse,none,key,0)==0);
            check(MouseNav.bracket(true,SOURCE_KEYBOARD,SOURCE_KEYBOARD,keyboard,key,0)==0);
            check(MouseNav.bracket(true,SOURCE_KEYBOARD,SOURCE_KEYBOARD,keyboard,KEYCODE_UNKNOWN,275+dir)==0);
            check(MouseNav.bracket(true,composite,SOURCE_KEYBOARD,keyboard,key,158)==0);
            check(MouseNav.bracket(true,composite,SOURCE_KEYBOARD,keyboard,key,14)==0);
            check(MouseNav.bracket(true,SOURCE_TOUCHSCREEN,SOURCE_TOUCHSCREEN,none,key,0)==0);
            check(MouseNav.bracket(true,mouse,mouse,none,KEYCODE_HOME,0)==0);
            check(MouseNav.bracket(true,mouse,mouse,none,KEYCODE_UNKNOWN,272)==0);
            ArrayList<Integer> keys = new ArrayList<>();
            MouseNav.Output output = (action,k,mods,scan) -> {
                check((mods & META_META_ON) != 0 || (action == ACTION_UP && k == KEYCODE_META_LEFT));
                check(scan==(k==KEYCODE_META_LEFT?125:(k==KEYCODE_LEFT_BRACKET?26:27)));
                keys.add(action == ACTION_DOWN ? k : -k);
            };
            MouseNav.chord(bracket,0,output);
            check(keys.equals(Arrays.asList(KEYCODE_META_LEFT,bracket,-bracket,-KEYCODE_META_LEFT)));
            keys.clear();
            MouseNav.chord(bracket,META_META_ON|META_META_LEFT_ON,output);
            check(keys.equals(Arrays.asList(bracket,-bracket)));
        }
        System.out.println("External mouse buttons, combined receivers, keyboard isolation and Command state OK");
    }
}
