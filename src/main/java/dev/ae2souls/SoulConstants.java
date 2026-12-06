package dev.ae2souls;

/**
 * Balancing constants grounded in Industrial Foregoing: Souls quantities:
 * <ul>
 *     <li>1 soul is an indivisible integer unit (15 seconds of 4x surge acceleration).</li>
 *     <li>Soul Laser Base stores {@code 1,350} souls and produces {@code 2} souls per operation.</li>
 *     <li>Soul Pipe and Soul Surge each add {@code 4} souls of network buffer capacity, and Soul Pipes move {@code 4} souls/tick.</li>
 * </ul>
 */
public final class SoulConstants {
    /**
     * Discrete souls stored per byte in soul storage cells (matches AE2 item byte density:
     * 1k cell = 8,128 souls ~ 6 full Soul Laser Base buffers).
     */
    public static final int DEFAULT_SOULS_PER_BYTE = 8;

    /**
     * Souls moved per AE2 transfer operation (matches IF: Souls Soul Pipe per-tick rate
     * and single Soul Surge / Soul Pipe buffer size of 4 souls).
     */
    public static final int DEFAULT_SOULS_PER_OPERATION = 4;

    /**
     * Slot capacity in ME Interfaces and Pattern Providers (~3 full Soul Laser Base tanks).
     */
    public static final long DEFAULT_SOUL_SLOT_CAPACITY = 4096L;

    /**
     * IF: Souls has a single soul resource type (Warden / Sculk Soul).
     */
    public static final int SOUL_STORAGE_CELL_TYPES = 1;

    private SoulConstants() {
    }
}
