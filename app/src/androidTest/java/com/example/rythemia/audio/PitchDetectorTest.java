package com.example.rythemia.audio;

import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.Random;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Verifies PitchDetector against synthesised sine waves for each open guitar string
 * and confirms it rejects white noise.
 */
@RunWith(AndroidJUnit4.class)
public class PitchDetectorTest {

    private static final int SAMPLE_RATE = 44100;
    private static final int WINDOW_SIZE = OnsetDetector.WINDOW_SIZE; // 1024
    // +-5 Hz tolerance per the acceptance criteria
    private static final float TOLERANCE_HZ = 5f;
    // Keep the sine amplitude well below clipping
    private static final float AMPLITUDE = 0.5f;

    private PitchDetector detector;

    @Before
    public void setUp() {
        detector = new PitchDetector(SAMPLE_RATE, WINDOW_SIZE);
    }

    // ---- open strings ----

    @Test
    public void detect_E2_82_4Hz() {
        assertPitch(82.4f);
    }

    @Test
    public void detect_A2_110Hz() {
        assertPitch(110f);
    }

    @Test
    public void detect_D3_146_8Hz() {
        assertPitch(146.8f);
    }

    @Test
    public void detect_G3_196Hz() {
        assertPitch(196f);
    }

    @Test
    public void detect_B3_246_9Hz() {
        assertPitch(246.9f);
    }

    @Test
    public void detect_e4_329_6Hz() {
        assertPitch(329.6f);
    }

    // ---- noise rejection ----

    @Test
    public void detect_whiteNoise_returnsNegativeOne() {
        float[] noise = whiteNoise(WINDOW_SIZE, 12345L);
        float result = detector.detect(noise);
        assertEquals("white noise should return -1", -1f, result, 0f);
    }

    // ---- helpers ----

    private void assertPitch(float expectedHz) {
        float[] window = sineWave(expectedHz, WINDOW_SIZE, SAMPLE_RATE, AMPLITUDE);
        float detected = detector.detect(window);
        assertTrue(
                String.format("Expected %.1f Hz ±%.0f Hz but got %.2f Hz", expectedHz, TOLERANCE_HZ, detected),
                Math.abs(detected - expectedHz) <= TOLERANCE_HZ
        );
    }

    /** Pure sine wave, no DC offset, no windowing (YIN works on the raw signal). */
    private static float[] sineWave(float frequencyHz, int length, int sampleRate, float amplitude) {
        float[] buf = new float[length];
        double step = 2.0 * Math.PI * frequencyHz / sampleRate;
        for (int i = 0; i < length; i++) {
            buf[i] = (float) (amplitude * Math.sin(step * i));
        }
        return buf;
    }

    /** Uniform white noise in [-1, 1]. */
    private static float[] whiteNoise(int length, long seed) {
        Random rng = new Random(seed);
        float[] buf = new float[length];
        for (int i = 0; i < length; i++) {
            buf[i] = rng.nextFloat() * 2f - 1f;
        }
        return buf;
    }
}
