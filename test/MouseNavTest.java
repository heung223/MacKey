package kr.mackey.jump;
import static android.view.KeyEvent.*;
import java.util.ArrayList;
import java.util.Arrays;
public class MouseNavTest {
    static void check(boolean ok) { if (!ok) throw new AssertionError(); }
    public static void main(String[] args) {
        for (int dir = 0; dir < 2; dir++) {
            int bracket = dir == 0 ? KEYCODE_LEFT_BRACKET : KEYCODE_RIGHT_BRACKET;
            int key = dir == 0 ? KEYCODE_BACK : KEYCODE_FORWARD;
            check(MouseNav.bracket(0x46d,0xb034,key,0)==bracket);
            check(MouseNav.bracket(0x46d,0xb034,0,275+dir)==bracket);
            check(MouseNav.bracket(0x46d,0xb034,0,278-dir)==bracket);
            check(MouseNav.bracket(0x46d,0xb030,key,0)==0);
            check(MouseNav.bracket(0,0,key,0)==0);
            check(MouseNav.bracket(0x46d,0xb034,KEYCODE_HOME,0)==0);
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
        System.out.println("MX 3S back, forward, scans, unrelated device, Cmd held/released OK");
    }
}
