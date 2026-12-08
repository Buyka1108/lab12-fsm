package mn.edu.must.sqat;

import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static mn.edu.must.sqat.GumballMachine.State.*;

class ExplorerTest {

    private int checked = 0;
    private int violations = 0;
    private String firstCounterexample = null;

    private final String[] events = {
        "insertCoin",
        "ejectCoin",
        "turnCrank",
        "refill(2)"
    };

    @Test
    void checkAllSequences() {

        checked = 0;
        violations = 0;
        firstCounterexample = null;

        for (int depth = 0; depth <= 5; depth++) {
            for (int initial : new int[]{0, 1, 3}) {
                explore(initial, depth, new ArrayList<>());
            }
        }

        System.out.println("Checked: " + checked);
        System.out.println("Violations: " + violations);
        System.out.println(
            "First counterexample: " + firstCounterexample
        );

        assertEquals(4095, checked);
        assertEquals(0, violations, firstCounterexample);
    }

    private void explore(
            int initial,
            int depth,
            List<String> sequence) {

        if (depth == 0) {

            GumballMachine m = new GumballMachine(initial);

            for (String event : sequence) {
                apply(m, event);
            }

            checked++;

            List<String> broken = new ArrayList<>();

            // I1: Бохьны тоо сөрөг байж болохгүй
            if (m.getGumballs() < 0) {
                broken.add("I1");
            }

            // I2: SOLD_OUT <=> gumballs == 0
            if ((m.getState() == SOLD_OUT)
                    != (m.getGumballs() == 0)) {
                broken.add("I2");
            }

            // I3: hasCoin <=> READY
            if (m.hasCoin() != (m.getState() == READY)) {
                broken.add("I3");
            }

            if (!broken.isEmpty()) {

                violations++;

                if (firstCounterexample == null) {

                    firstCounterexample =
                        "Initial=" + initial
                        + ", Sequence=" + sequence
                        + ", Broken=" + broken
                        + ", State=" + m.getState()
                        + ", Gumballs=" + m.getGumballs()
                        + ", HasCoin=" + m.hasCoin();
                }
            }

            return;
        }

        for (String event : events) {

            sequence.add(event);

            explore(initial, depth - 1, sequence);

            sequence.remove(sequence.size() - 1);
        }
    }

    private void apply(GumballMachine m, String event) {

        switch (event) {

            case "insertCoin":
                m.insertCoin();
                break;

            case "ejectCoin":
                m.ejectCoin();
                break;

            case "turnCrank":
                m.turnCrank();
                break;

            case "refill(2)":
                m.refill(2);
                break;
        }
    }
}