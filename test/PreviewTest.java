package kr.mackey.jump;
public class PreviewTest {
    static void expect(String actual,String expected) {
        if (!actual.equals(expected)) throw new AssertionError(actual+" != "+expected);
    }
    public static void main(String[] args) {
        Dubeol d = new Dubeol();
        expect(d.preview(),"");
        String input="gksrmf";
        String[] previews={"ㅎ","하","한","ㄱ","그","글"};
        String result="";
        for (int i=0;i<input.length();i++) {
            result+=d.feed(input.charAt(i)-'a',false);
            expect(d.preview(),previews[i]);
            expect(d.preview(),previews[i]);
        }
        expect(result+d.take(),"한글");
        expect(d.preview(),"");
        for (char c:"dlfr".toCharArray()) d.feed(c-'a',false);
        expect(d.preview(),"읽");
        d.erase(); expect(d.preview(),"일");
        d.erase(); expect(d.preview(),"이");
        d.clear(); expect(d.preview(),"");
        System.out.println("Preview transitions, commit, erase, clear OK");
    }
}
