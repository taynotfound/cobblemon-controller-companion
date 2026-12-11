package net.tay.pokecontrols;

/**
 * Turns the smooth scrolling of a controller stick into whole list rows.
 *
 * Controlify scrolls a little every frame (0.05, 0.1, ...). Legendary Monuments' phone lists do
 * {@code offset -= (int) amount}, which is 0 for anything under 1, so the lists never moved.
 * Whole amounts (a real mouse wheel) pass through untouched.
 */
public final class ScrollSteps {
    private ScrollSteps() {
    }

    /** Rows per unit of stick scrolling: full tilt is about 10 rows a second. */
    private static final double SPEED = 0.5;

    private static double pending;
    private static long lastNanos;

    public static double whole(double amount) {
        if (amount == Math.rint(amount)) {
            pending = 0;
            return amount;
        }
        long now = System.nanoTime();
        if (now - lastNanos > 400_000_000L || Math.signum(pending) == -Math.signum(amount)) {
            pending = 0;
        }
        lastNanos = now;
        pending += amount * SPEED;
        double steps = pending < 0 ? Math.ceil(pending) : Math.floor(pending);
        pending -= steps;
        return steps;
    }
}
