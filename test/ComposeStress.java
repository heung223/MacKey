package kr.mackey.jump;
public class ComposeStress {
    public static void main(String[] args) {
        String[] cases={"rkskekfkakqktkwkckzkxkvkgk","rkqt","rkr","dlfr","qkfr","dml","Rnj","tptkd","dkssudgktpdy","dksw","aksg","Rhk","rhkd","dp","dP","dhks","wlq","tlf","spr","sk","rhkwk","gksrmf","dnjsrur","dlsfur","ckfr","Qk","rPr","dhk","gksskd","qkf","dlf","sg"};
        int n = 0;
        for (String a:cases) for(String b:cases) {
            String actual=DubeolTest.type(a+b);
            String expected=DubeolTest.type(a)+DubeolTest.type(b);
            if(!b.equals("sg") && !a.equals("sg") && !actual.equals(expected))
              throw new AssertionError(a+" "+b+" "+actual+" "+expected);
            n++;
        }
        System.out.println(n+" pairs tested");
    }
}
