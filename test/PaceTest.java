package kr.mackey.jump;
public final class PaceTest {
    public static void main(String[] args) {
        for (int gap : new int[]{40,60,80,100,120,150,180,230,280,350,400}) {
            TypingPace pace = new TypingPace();
            Dubeol engine = new Dubeol();
            long now = 100000;
            String result = "";
            for(char c : "dkssudgktpdy".toCharArray()) {
                result += engine.feed(c-'a',false);
                pace.note(now);
                int delay = pace.delay(engine.single(),true);
                if(delay <= gap || delay > (engine.single() ? 800 : 420))
                    throw new AssertionError("delay = "+delay+" at gap = "+gap);
                if (pace.delay(engine.single(),false)!=(engine.single()?800:420))
                    throw new AssertionError("fallback");
                now+=gap;
            }
            result+=engine.take();
            if(!result.equals("안녕하세요")) throw new AssertionError(result);
            System.out.println(gap+" ms per key -> "+pace.delay(false,true)+" ms until idle commit");
            pace.reset();
            if(pace.delay(false,true)!=320 || pace.delay(true,true)!=650) throw new AssertionError("reset");
        }
        simulate("gksk", "하나", 70, 130, 205);
        simulate("dlfrdj", "읽어", 80, 86, 140, 210, 250);
        simulate("rkqtdl", "값이", 65, 88, 150, 204, 110);
        simulate("dkssudgktpdy", "안녕하세요", 80, 100, 160, 180, 120, 85, 130, 150, 170, 200, 90);
        simulate("rhks", "관", 55, 118, 165);
        simulate("gksrmf", "한글", 300, 370, 375, 340, 330);
        for (int step : new int[]{35,40,50,60,80,100,130,160,190,220,300,400}) {
            steady("qnsflgustkd","분리현상",step);
            steady("chlthgksdml wldus","최소한의 지연",step);
            steady("gksrmf dlqfur","한글 입력",step);
        }
        TypingPace p = new TypingPace();
        for(int t=0;t<=160;t+=40) p.note(t);
        if (p.delay(false,true)!=320) throw new AssertionError("floor");
        p.note(240);
        if (p.delay(false,true)<320) throw new AssertionError("jitter");
        p.reset();
        p.note(300); p.note(340);
        if (p.delay(false,true)<320) throw new AssertionError("cold start");
        System.out.println("Mixed timing and final consonants OK");
    }

    static void steady(String raw, String expected, int gap) {
        int[] intervals = new int[raw.length()-1];
        java.util.Arrays.fill(intervals, gap);
        simulate(raw, expected, intervals);
    }

    static void simulate(String raw, String expected, int... intervals) {
        TypingPace pace = new TypingPace();
        Dubeol composer = new Dubeol();
        String result = "";
        long now = 1000;
        long deadline = Long.MAX_VALUE;
        for (int i=0; i<raw.length(); i++) {
            if (i>0) now += intervals[i-1];
            if (now >= deadline) {
                result += composer.take();
                pace.reset();
            }
            if (raw.charAt(i)==' ') {
                result += composer.take()+" ";
                pace.reset();
                deadline = Long.MAX_VALUE;
                continue;
            }
            result += composer.feed(raw.charAt(i)-'a',false);
            pace.note(now);
            deadline = now + pace.delay(composer.single(),true);
        }
        result += composer.take();
        if (!result.equals(expected)) throw new AssertionError(raw + " -> " + result);
    }
}
