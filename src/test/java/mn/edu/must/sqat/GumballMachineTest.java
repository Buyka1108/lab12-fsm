package mn.edu.must.sqat;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static mn.edu.must.sqat.GumballMachine.State.*;

class GumballMachineTest {

    // 1. Эхлэл -> IDLE
    @Test
    void initialIdle() {
        GumballMachine m = new GumballMachine(3);

        assertEquals(IDLE, m.getState());
        assertEquals(3, m.getGumballs());
        assertFalse(m.hasCoin());
        assertEquals(0, m.getDispensed());
    }

    // 2. Эхлэл -> SOLD_OUT
    @Test
    void initialSoldOut() {
        GumballMachine m = new GumballMachine(0);

        assertEquals(SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertFalse(m.hasCoin());
        assertEquals(0, m.getDispensed());
    }

    // 3. IDLE -> READY
    @Test
    void idleInsertCoin() {
        GumballMachine m = new GumballMachine(3);

        assertTrue(m.insertCoin());
        assertEquals(READY, m.getState());
        assertTrue(m.hasCoin());
        assertEquals(3, m.getGumballs());
    }

    // 4. IDLE -> IDLE
    @Test
    void idleEjectCoin() {
        GumballMachine m = new GumballMachine(3);

        assertFalse(m.ejectCoin());
        assertEquals(IDLE, m.getState());
        assertEquals(3, m.getGumballs());
        assertFalse(m.hasCoin());
    }

    // 5. IDLE -> IDLE
    @Test
    void idleTurnCrank() {
        GumballMachine m = new GumballMachine(3);

        assertFalse(m.turnCrank());
        assertEquals(IDLE, m.getState());
        assertEquals(3, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    // 6. IDLE -> IDLE
    @Test
    void idleRefill() {
        GumballMachine m = new GumballMachine(3);

        assertTrue(m.refill(2));
        assertEquals(IDLE, m.getState());
        assertEquals(5, m.getGumballs());
        assertFalse(m.hasCoin());
    }

    // 7. READY -> READY
    @Test
    void readyInsertCoin() {
        GumballMachine m = new GumballMachine(3);
        m.insertCoin();

        assertFalse(m.insertCoin());
        assertEquals(READY, m.getState());
        assertTrue(m.hasCoin());
        assertEquals(3, m.getGumballs());
    }

    // 8. READY -> IDLE
    @Test
    void readyEjectCoin() {
        GumballMachine m = new GumballMachine(3);
        m.insertCoin();

        assertTrue(m.ejectCoin());
        assertEquals(IDLE, m.getState());
        assertFalse(m.hasCoin());
        assertEquals(3, m.getGumballs());
    }

    // 9. READY -> IDLE (gumballs > 1)
    @Test
    void readyTurnCrankToIdle() {
        GumballMachine m = new GumballMachine(3);
        m.insertCoin();

        assertTrue(m.turnCrank());
        assertEquals(IDLE, m.getState());
        assertEquals(2, m.getGumballs());
        assertEquals(1, m.getDispensed());
        assertFalse(m.hasCoin());
    }

    // 10. READY -> SOLD_OUT (gumballs == 1)
    @Test
    void readyTurnCrankToSoldOut() {
        GumballMachine m = new GumballMachine(1);
        m.insertCoin();

        assertTrue(m.turnCrank());
        assertEquals(SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertEquals(1, m.getDispensed());
    }

    // 11. READY -> READY
    @Test
    void readyRefill() {
        GumballMachine m = new GumballMachine(3);
        m.insertCoin();

        assertTrue(m.refill(2));
        assertEquals(READY, m.getState());
        assertEquals(5, m.getGumballs());
        assertTrue(m.hasCoin());
    }

    // 12. SOLD_OUT -> SOLD_OUT
    @Test
    void soldOutInsertCoin() {
        GumballMachine m = new GumballMachine(0);

        assertFalse(m.insertCoin());
        assertEquals(SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertFalse(m.hasCoin());
    }

    // 13. SOLD_OUT -> SOLD_OUT
    @Test
    void soldOutEjectCoin() {
        GumballMachine m = new GumballMachine(0);

        assertFalse(m.ejectCoin());
        assertEquals(SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertFalse(m.hasCoin());
    }

    // 14. SOLD_OUT -> SOLD_OUT
    @Test
    void soldOutTurnCrank() {
        GumballMachine m = new GumballMachine(0);

        assertFalse(m.turnCrank());
        assertEquals(SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    // 15. SOLD_OUT -> IDLE
    @Test
    void soldOutRefill() {
        GumballMachine m = new GumballMachine(0);

        assertTrue(m.refill(2));
        assertEquals(IDLE, m.getState());
        assertEquals(2, m.getGumballs());
        assertFalse(m.hasCoin());
    }

    // 16. Буруу утгатай refill
    @Test
    void invalidRefill() {
        for (int initial : new int[]{0, 3}) {
            GumballMachine m = new GumballMachine(initial);
            var state = m.getState();

            assertFalse(m.refill(0));
            assertFalse(m.refill(-2));
            assertEquals(state, m.getState());
            assertEquals(initial, m.getGumballs());
            assertFalse(m.hasCoin());
        }

        GumballMachine m = new GumballMachine(3);
        m.insertCoin();

        assertFalse(m.refill(0));
        assertFalse(m.refill(-2));
        assertEquals(READY, m.getState());
        assertEquals(3, m.getGumballs());
        assertTrue(m.hasCoin());
    }
        // 17. Regression test for I3 violation
    @Test
    void regressionLastGumball() {
        GumballMachine m = new GumballMachine(1);

        assertTrue(m.insertCoin());
        assertTrue(m.turnCrank());

        assertEquals(SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertEquals(1, m.getDispensed());

        assertFalse(m.hasCoin(),
                "Coin must be cleared after dispensing the last gumball");
    }
}