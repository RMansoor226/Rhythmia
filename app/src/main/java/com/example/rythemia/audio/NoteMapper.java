package com.example.rythemia.audio;

/**
 * Maps a detected Hz value to a guitar string and fret number.
 *
 * <p>Strings are numbered 1–6 from highest to lowest pitch (e4 = 1, E2 = 6), matching
 * standard guitar tab convention. Frets 0–12 are covered.
 *
 * <p>The lookup table is built once from the six open-string frequencies using equal
 * temperament: f(fret) = openHz * 2^(fret / 12).
 */
public final class NoteMapper {

    // ---- tuning ----

    // Open-string frequencies in Hz, index 0 = string 1 (e4) … index 5 = string 6 (E2)
    private static final double[] OPEN_HZ = {
            329.63,  // string 1  e4
            246.94,  // string 2  B3
            196.00,  // string 3  G3
            146.83,  // string 4  D3
            110.00,  // string 5  A2
             82.41   // string 6  E2
    };

    // ---- constants ----

    public static final int STRING_COUNT = 6;
    public static final int FRET_COUNT   = 13;   // frets 0–12 inclusive
    // Tolerance for match(): ±10 cents
    private static final double CENTS_TOLERANCE = 10.0;

    // ---- lookup table ----

    // TABLE[stringIndex][fret] — stringIndex 0 corresponds to string number 1
    private static final double[][] TABLE = buildTable();

    private static double[][] buildTable() {
        double[][] table = new double[STRING_COUNT][FRET_COUNT];
        for (int s = 0; s < STRING_COUNT; s++) {
            for (int fret = 0; fret < FRET_COUNT; fret++) {
                table[s][fret] = OPEN_HZ[s] * Math.pow(2.0, fret / 12.0);
            }
        }
        return table;
    }

    // Utility class — no instances
    private NoteMapper() {}

    // ---- public API ----

    /**
     * Returns {@code true} if {@code detectedHz} is within ±10 cents of the note at
     * {@code targetString} / {@code targetFret}.
     *
     * @param detectedHz   frequency measured by the pitch detector
     * @param targetString guitar string number, 1 (e4, highest) to 6 (E2, lowest)
     * @param targetFret   fret number, 0–12
     */
    public static boolean match(float detectedHz, int targetString, int targetFret) {
        if (targetString < 1 || targetString > STRING_COUNT) {
            throw new IllegalArgumentException("String must be 1–6, got: " + targetString);
        }
        if (targetFret < 0 || targetFret >= FRET_COUNT) {
            throw new IllegalArgumentException("Fret must be 0–12, got: " + targetFret);
        }
        double referenceHz = TABLE[targetString - 1][targetFret];
        return Math.abs(centsBetween(detectedHz, referenceHz)) <= CENTS_TOLERANCE;
    }

    /**
     * Returns the {string, fret} pair whose equal-temperament frequency is closest
     * to {@code detectedHz}, across all 72 positions (6 strings × 13 frets).
     *
     * @param detectedHz frequency measured by the pitch detector
     * @return int array of length 2: {@code [string, fret]}, string in range 1–6
     */
    public static int[] nearestNote(float detectedHz) {
        int bestString = 1;
        int bestFret   = 0;
        double bestCents = Double.MAX_VALUE;

        for (int s = 0; s < STRING_COUNT; s++) {
            for (int fret = 0; fret < FRET_COUNT; fret++) {
                double cents = Math.abs(centsBetween(detectedHz, TABLE[s][fret]));
                if (cents < bestCents) {
                    bestCents  = cents;
                    bestString = s + 1;
                    bestFret   = fret;
                }
            }
        }
        return new int[]{bestString, bestFret};
    }

    // ---- internal helpers ----

    // Signed cents from referenceHz to detectedHz.
    // 1200 * log2(detected / reference)
    private static double centsBetween(double detectedHz, double referenceHz) {
        return 1200.0 * Math.log(detectedHz / referenceHz) / Math.log(2.0);
    }
}
