package kr.mackey.jump;

/** Keeps only the jamo of the one syllable that can still change. */
final class Dubeol {
    private static final String PLAIN = "ㅁㅠㅊㅇㄷㄹㅎㅗㅑㅓㅏㅣㅡㅜㅐㅔㅂㄱㄴㅅㅕㅍㅈㅌㅛㅋ";
    private static final String SHIFT = "ㅁㅠㅊㅇㄸㄹㅎㅗㅑㅓㅏㅣㅡㅜㅒㅖㅃㄲㄴㅆㅕㅍㅉㅌㅛㅋ";
    private static final String INITIAL = "ㄱㄲㄴㄷㄸㄹㅁㅂㅃㅅㅆㅇㅈㅉㅊㅋㅌㅍㅎ";
    private static final String VOWEL = "ㅏㅐㅑㅒㅓㅔㅕㅖㅗㅘㅙㅚㅛㅜㅝㅞㅟㅠㅡㅢㅣ";
    private static final String FINAL = " ㄱㄲㄳㄴㄵㄶㄷㄹㄺㄻㄼㄽㄾㄿㅀㅁㅂㅄㅅㅆㅇㅈㅊㅋㅌㅍㅎ";
    private static final String[] PAIRS = {
        "ㅗㅏㅘ","ㅗㅐㅙ","ㅗㅣㅚ","ㅜㅓㅝ","ㅜㅔㅞ","ㅜㅣㅟ","ㅡㅣㅢ",
        "ㄱㅅㄳ","ㄴㅈㄵ","ㄴㅎㄶ","ㄹㄱㄺ","ㄹㅁㄻ","ㄹㅂㄼ","ㄹㅅㄽ","ㄹㅌㄾ","ㄹㅍㄿ","ㄹㅎㅀ","ㅂㅅㅄ"
    };

    private String pending = "";

    private static char pair(char a, char b) {
        for (String rule : PAIRS)
            if (rule.charAt(0) == a && rule.charAt(1) == b) return rule.charAt(2);
        return 0;
    }

    // Zero means that the candidate cannot form a single Korean character.
    private static char compose(String s) {
        int n = s.length();
        if (n == 0) return 0;
        if (n == 1) return s.charAt(0);
        int lead = INITIAL.indexOf(s.charAt(0));
        if (lead < 0) return n == 2 ? pair(s.charAt(0), s.charAt(1)) : 0;
        int vowel = VOWEL.indexOf(s.charAt(1));
        if (vowel < 0) return 0;
        int pos = 2;
        if (pos < n && VOWEL.indexOf(s.charAt(pos)) >= 0) {
            vowel = VOWEL.indexOf(pair(s.charAt(1),s.charAt(pos++)));
            if (vowel < 0) return 0;
        }
        int tail = 0;
        if (pos < n) {
            char consonant = s.charAt(pos++);
            if (pos < n) consonant = pair(consonant, s.charAt(pos++));
            tail = FINAL.indexOf(consonant);
            if (tail < 0 || pos != n) return 0;
        }
        return (char) (0xac00 + (lead * 21 + vowel) * 28 + tail);
    }

    String feed(int latinIndex, boolean shift) {
        char jamo = (shift ? SHIFT : PLAIN).charAt(latinIndex);
        String candidate = pending + jamo;
        if (compose(candidate) != 0) {
            pending = candidate;
            return "";
        }
        // A following vowel moves the last consonant to the next syllable.
        int last = pending.length() - 1;
        String done;
        if (last >= 2 && VOWEL.indexOf(jamo) >= 0 && INITIAL.indexOf(pending.charAt(last)) >= 0) {
            done = String.valueOf(compose(pending.substring(0,last)));
            pending = pending.substring(last) + jamo;
        } else {
            done = take();
            pending = String.valueOf(jamo);
        }
        return done;
    }

    boolean erase() {
        if (pending.isEmpty()) return false;
        pending = pending.substring(0,pending.length()-1);
        return true;
    }

    boolean empty() { return pending.isEmpty(); }
    boolean single() { return pending.length() == 1; }
    void clear() { pending = ""; }

    String preview() {
        return empty() ? "" : String.valueOf(compose(pending));
    }

    String take() {
        if (empty()) return "";
        String output = preview();
        clear();
        return output;
    }
}
