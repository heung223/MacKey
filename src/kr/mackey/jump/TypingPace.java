package kr.mackey.jump;

/** Estimate inter-key time without retaining the typed text. */
final class TypingPace {
    private long previous = -1;
    private int gap;
    void reset() {
        previous = -1;
        gap = 0;
    }

    void note(long now) {
        long elapsed = now - previous;
        if (previous >= 0 && elapsed > 0 && elapsed <= 800) {
            int sample = (int) Math.min(elapsed, 280);
            // Allow a slower typist to add a final consonant. Adapt back
            // gradually so one pair of overlapping presses won't split a word.
            if (gap == 0 || sample > gap) gap = sample;
            else gap = (gap * 2 + sample) / 3;
        } else if (elapsed > 800 || elapsed < 0) {
            reset();
        }
        previous = now;
    }

    int delay(boolean isolated, boolean fast) {
        if (!fast) return isolated ? 800 : 420;
        if (isolated) return Math.max(650, Math.min(800, 3 * gap + 40));
        return Math.max(320, Math.min(420, gap + gap / 2 + 40));
    }
}
