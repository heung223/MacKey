package kr.mackey.jump;
import java.util.Arrays;
public class TimingRegression {
    public static void main(String[] args) {
        int failures = 0, tries = 0;
        for (String[] sample : new String[][]{{"gustkddms","현상은"},{"wkdmaahdma","자음모음"},{"qnsflgustkd","분리현상"},{"dlfrdj","읽어"},{"rkqtdl","값이"},{"gksrmf","한글"}}) {
            int start = failures;
            for (int base : new int[]{40,60,80,110}) {
                int[] gaps = new int[sample[0].length()-1];
                for (int pos=0; pos<gaps.length; pos++) {
                    for (int pause : new int[]{130,170,215,260,290}) {
                        Arrays.fill(gaps,base);
                        gaps[pos]=pause;
                        tries++;
                        try { PaceTest.simulate(sample[0],sample[1],gaps); }
                        catch (AssertionError e) {
                            if (failures==start) System.out.println(e.getMessage()+" at "+Arrays.toString(gaps));
                            failures++;
                        }
                    }
                }
            }
            System.out.println(sample[1]+" failures: "+(failures-start));
        }
        System.out.println("Failed "+failures+" of "+tries);
        if (failures>0) throw new AssertionError("unexpected split");
    }
}
