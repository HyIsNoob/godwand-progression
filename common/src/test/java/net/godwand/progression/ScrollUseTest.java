package net.godwand.progression;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ScrollUseTest {
    private static final java.util.function.BooleanSupplier DOWN = () -> false, UP = () -> true;

    @Test
    void oneShotCostsOneCardAndDoesNotRefresh() {
        ScrollUse use = new ScrollUse();
        assertTrue(use.cast("supernova", 0));
        assertFalse(use.cast("supernova", 10)); // duplicate report of the same cast
        assertTrue(use.active("supernova", 20, DOWN));
        assertFalse(use.active("supernova", 21, DOWN)); // the duplicate did not extend it
        assertTrue(use.cast("supernova", 25));
    }

    @Test
    void sessionStaysOpenWhileItKeepsCasting() {
        ScrollUse use = new ScrollUse();
        assertTrue(use.cast("block_dominion", 0));
        assertFalse(use.cast("block_dominion", 150));
        assertFalse(use.cast("block_dominion", 300));
        assertTrue(use.active("block_dominion", 500, DOWN));
        assertTrue(use.cast("block_dominion", 501));
    }

    @Test
    void eaStaysOpenThroughItsShot() {
        ScrollUse use = new ScrollUse();
        assertTrue(use.cast("enuma_elish", 0));
        assertTrue(use.active("enuma_elish", 300, DOWN));
        assertFalse(use.cast("enuma_elish", 350));
        assertFalse(use.active("enuma_elish", 361, DOWN));
    }

    @Test
    void fugaAndAtomicStayOpenUntilGodWandCanNoLongerCancelThem() {
        ScrollUse use = new ScrollUse();
        assertTrue(use.cast("fuga", 0));
        assertTrue(use.active("fuga", 45 + 14 + 305, DOWN));
        assertTrue(use.cast("fuga", 1 + 14 + 305 + 200)); // shortest shot, then a full charge: pays again
        assertTrue(use.cast("atomic", 0));
        assertTrue(use.active("atomic", 29 + 8, DOWN));
        assertTrue(use.cast("atomic", 380));
    }

    @Test
    void kiStaysOpenForTheWorldSphereThrow() {
        ScrollUse use = new ScrollUse();
        assertTrue(use.cast("ki", 0));
        assertFalse(use.cast("ki", 100)); // the next move of the same use is free and restarts the window
        assertTrue(use.active("ki", 100 + 164 + 400 + 42, DOWN));
        assertFalse(use.active("ki", 100 + 621, DOWN));
    }

    @Test
    void domainKeepsTheUseOpenUntilItFalls() {
        ScrollUse use = new ScrollUse();
        assertTrue(use.cast("ice_domain", 0));
        assertFalse(use.active("fuga", 0, UP)); // never cast: a domain alone opens nothing
        assertTrue(use.active("ice_domain", 1000, UP));
        assertTrue(use.active("ice_domain", 1020, DOWN));
        assertFalse(use.active("ice_domain", 1021, DOWN));
        assertFalse(use.active("ice_domain", 1022, UP)); // closed for good once it lapsed
        assertTrue(use.cast("ice_domain", 1030));
    }
}
