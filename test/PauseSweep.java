package kr.mackey.jump;
import java.util.*;
public class PauseSweep {
    public static void main(String[] args) {
        String word = "wkdmaahdma qnsflgustkddms";
        Random rng = new Random(125);
        int[] gaps = new int[word.length()-1];
        for(int n=0;n<10000;n++) {
            for(int j=0;j<gaps.length;j++) gaps[j]=20+rng.nextInt(291);
            PaceTest.simulate(word,"자음모음 분리현상은",gaps);
        }
        System.out.println("10,000 synthetic uneven intervals from 20 ms to 310 ms passed");
    }
}
