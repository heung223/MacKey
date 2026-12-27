package kr.mackey.jump;
public class DubeolTest {
    static String type(String raw) {
        Dubeol engine = new Dubeol();
        String result = "";
        for (char c: raw.toCharArray()) {
            if (c == '<') { engine.erase(); continue; }
            if (c == ' ') { result += engine.take()+" "; continue; }
            result += engine.feed(Character.toLowerCase(c)-'a', Character.isUpperCase(c));
        }
        return result + engine.take();
    }
    static void check(String raw, String expected) {
        String value=type(raw);
        if (!value.equals(expected)) throw new AssertionError(raw + " -> " + value + " expected " + expected);
    }
    public static void main(String[] args) {
        check("dkssudgktpdy","안녕하세요");
        check("rkskek","가나다");
        check("gksrmf wjsghks","한글 전환");
        check("dlfrdj","읽어");
        check("rkqtdl","값이");
        check("RkRk","까까");
        check("rhk<","고");
        check("dlfr<","일");
        check("rmf<wk","그자");
        check("dks<","아");
        check("rkrk","가가");
        check("dldjTtmqslek","이었습니다");
        check("dkssudgktpdy<","안녕하세ㅇ");
        check("r","ㄱ");
        String[] vowels="k o i O j p u P h hk ho hl y n nj np nl b m ml l".split(" ");
        String[] finals=" r R rt s sw sg e f fr fa fq ft fx fv fg a q qt t T d w c z x v g".split(" ");
        int n=0;
        for(char initial:"rRseEfaqQtTdwWczxvg".toCharArray())
            for(String v:vowels)for(String f:finals){
                String syllable=String.valueOf((char)(0xac00+n++));
                check(initial+v+f,syllable);
                check(initial+v+f+"dk",syllable+"아");
            }
        System.out.println(n+" syllables, boundaries and editing OK");
    }
}
