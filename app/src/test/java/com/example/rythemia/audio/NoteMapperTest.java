package com.example.rythemia.audio;

import org.junit.Test;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for {@link NoteMapper}.
 *
 * <p>String numbering follows guitar tab convention: string 1 = e4 (highest),
 * string 6 = E2 (lowest).
 *
 * <p>Open-string frequencies (Hz):
 * <pre>
 *   String 1  e4  329.63
 *   String 2  B3  246.94
 *   String 3  G3  196.00
 *   String 4  D3  146.83
 *   String 5  A2  110.00
 *   String 6  E2   82.41
 * </pre>
 */
public class NoteMapperTest {

    // -----------------------------------------------------------------------
    // Acceptance criteria
    // -----------------------------------------------------------------------

    @Test
    public void match_82_4Hz_string6_fret0_returnsTrue() {
        assertTrue(NoteMapper.match(82.4f, 6, 0));
    }

    @Test
    public void match_82_4Hz_string5_fret0_returnsFalse() {
        assertFalse(NoteMapper.match(82.4f, 5, 0));
    }

    @Test
    public void nearestNote_82_4Hz_returns_string6_fret0() {
        assertArrayEquals(new int[]{6, 0}, NoteMapper.nearestNote(82.4f));
    }

    // -----------------------------------------------------------------------
    // All 6 open strings — exact nominal frequencies must match fret 0
    // -----------------------------------------------------------------------

    @Test
    public void match_openString_e4_string1_fret0() {
        assertTrue(NoteMapper.match(329.63f, 1, 0));
    }

    @Test
    public void match_openString_B3_string2_fret0() {
        assertTrue(NoteMapper.match(246.94f, 2, 0));
    }

    @Test
    public void match_openString_G3_string3_fret0() {
        assertTrue(NoteMapper.match(196.00f, 3, 0));
    }

    @Test
    public void match_openString_D3_string4_fret0() {
        assertTrue(NoteMapper.match(146.83f, 4, 0));
    }

    @Test
    public void match_openString_A2_string5_fret0() {
        assertTrue(NoteMapper.match(110.00f, 5, 0));
    }

    @Test
    public void match_openString_E2_string6_fret0() {
        assertTrue(NoteMapper.match(82.41f, 6, 0));
    }

    // -----------------------------------------------------------------------
    // Fret 5 on each string — equal temperament: open * 2^(5/12) ≈ open * 1.3348
    // -----------------------------------------------------------------------

    @Test
    public void match_fret5_string1_e4() {
        // e4 (329.63) fret 5 → A4 ≈ 440.00 Hz
        assertTrue(NoteMapper.match(fret5Hz(329.63f), 1, 5));
    }

    @Test
    public void match_fret5_string2_B3() {
        // B3 (246.94) fret 5 → E4 ≈ 329.63 Hz
        assertTrue(NoteMapper.match(fret5Hz(246.94f), 2, 5));
    }

    @Test
    public void match_fret5_string3_G3() {
        // G3 (196.00) fret 5 → C4 ≈ 261.63 Hz
        assertTrue(NoteMapper.match(fret5Hz(196.00f), 3, 5));
    }

    @Test
    public void match_fret5_string4_D3() {
        // D3 (146.83) fret 5 → G3 ≈ 196.00 Hz
        assertTrue(NoteMapper.match(fret5Hz(146.83f), 4, 5));
    }

    @Test
    public void match_fret5_string5_A2() {
        // A2 (110.00) fret 5 → D3 ≈ 146.83 Hz
        assertTrue(NoteMapper.match(fret5Hz(110.00f), 5, 5));
    }

    @Test
    public void match_fret5_string6_E2() {
        // E2 (82.41) fret 5 → A2 ≈ 110.00 Hz
        assertTrue(NoteMapper.match(fret5Hz(82.41f), 6, 5));
    }

    // -----------------------------------------------------------------------
    // 15-cent deviation — must NOT match (tolerance is ±10 cents)
    // -----------------------------------------------------------------------

    @Test
    public void match_15CentsSharp_string6_fret0_returnsFalse() {
        // Raise E2 by 15 cents: 82.41 * 2^(15/1200)
        float sharpHz = (float) (82.41 * Math.pow(2.0, 15.0 / 1200.0));
        assertFalse(NoteMapper.match(sharpHz, 6, 0));
    }

    @Test
    public void match_15CentsFlat_string6_fret0_returnsFalse() {
        // Lower E2 by 15 cents: 82.41 * 2^(-15/1200)
        float flatHz = (float) (82.41 * Math.pow(2.0, -15.0 / 1200.0));
        assertFalse(NoteMapper.match(flatHz, 6, 0));
    }

    // -----------------------------------------------------------------------
    // nearestNote — open string round-trips
    // -----------------------------------------------------------------------

    @Test
    public void nearestNote_329_63Hz_returns_string1_fret0() {
        assertArrayEquals(new int[]{1, 0}, NoteMapper.nearestNote(329.63f));
    }

    @Test
    public void nearestNote_246_94Hz_returns_string2_fret0() {
        assertArrayEquals(new int[]{2, 0}, NoteMapper.nearestNote(246.94f));
    }

    @Test
    public void nearestNote_196_00Hz_returns_string3_fret0() {
        assertArrayEquals(new int[]{3, 0}, NoteMapper.nearestNote(196.00f));
    }

    @Test
    public void nearestNote_146_83Hz_returns_string4_fret0() {
        assertArrayEquals(new int[]{4, 0}, NoteMapper.nearestNote(146.83f));
    }

    @Test
    public void nearestNote_110_00Hz_returns_string5_fret0() {
        assertArrayEquals(new int[]{5, 0}, NoteMapper.nearestNote(110.00f));
    }

    @Test
    public void nearestNote_82_41Hz_returns_string6_fret0() {
        assertArrayEquals(new int[]{6, 0}, NoteMapper.nearestNote(82.41f));
    }

    // -----------------------------------------------------------------------
    // Helpers
    // -----------------------------------------------------------------------

    /** Equal-temperament frequency at fret 5: openHz * 2^(5/12). */
    private static float fret5Hz(float openHz) {
        return (float) (openHz * Math.pow(2.0, 5.0 / 12.0));
    }
}
