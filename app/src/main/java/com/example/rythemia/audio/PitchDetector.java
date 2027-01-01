package com.example.rythemia.audio;

import androidx.annotation.NonNull;

/**
 * Estimates the fundamental frequency of a guitar note using the YIN algorithm.
 * Takes a window of samples and returns the pitch in Hz, or -1 if the signal
 * doesn't look like a pitched note (confidence too low).
 */
public final class PitchDetector {

    // Values to tune
    // Reject results whose normalised SDF minimum is above this
    private static final float CONFIDENCE_THRESHOLD = 0.15f;
    // Lowest frequency we care about: open low-E is 82.4 Hz
    private static final float MIN_FREQUENCY_HZ = 60f;
    // Highest frequency we care about: e4 is 329.6 Hz, with some headroom
    private static final float MAX_FREQUENCY_HZ = 400f;

    private final int sampleRate;
    private final int windowSize;
    // Reused buffer for the difference function
    private final float[] diff;

    public PitchDetector(int sampleRate, int windowSize) {
        if (sampleRate <= 0) {
            throw new IllegalArgumentException("Sample rate must be positive: " + sampleRate);
        }
        if (windowSize < 2) {
            throw new IllegalArgumentException("Window size must be at least 2: " + windowSize);
        }
        this.sampleRate = sampleRate;
        this.windowSize = windowSize;
        // YIN only uses lags up to half the window
        this.diff = new float[windowSize / 2];
    }

    /**
     * Detects the fundamental frequency in the given audio window.
     *
     * @param window exactly windowSize samples, normalised to [-1, 1]
     * @return frequency in Hz, or -1 if confidence is below the threshold
     */
    public float detect(@NonNull float[] window) {
        if (window.length != windowSize) {
            throw new IllegalArgumentException("Expected " + windowSize + " samples, got " + window.length);
        }

        int halfSize = windowSize / 2;
        int minLag = Math.max(1, (int) Math.floor(sampleRate / MAX_FREQUENCY_HZ));
        int maxLag = Math.min(halfSize - 1, (int) Math.ceil(sampleRate / MIN_FREQUENCY_HZ));

        // Step 1 & 2: difference function d(tau) = sum of squared differences
        diff[0] = 0f;
        for (int tau = 1; tau < halfSize; tau++) {
            float sum = 0f;
            for (int j = 0; j < halfSize; j++) {
                float delta = window[j] - window[j + tau];
                sum += delta * delta;
            }
            diff[tau] = sum;
        }

        // Step 3: cumulative mean normalised difference function (CMNDF)
        // d'(0) = 1 by convention; d'(tau) = d(tau) / (1/tau * sum_{j=1}^{tau} d(j))
        float[] cmndf = diff; // reuse the same array in-place to save allocation
        cmndf[0] = 1f;
        float runningSum = 0f;
        for (int tau = 1; tau < halfSize; tau++) {
            runningSum += diff[tau];
            cmndf[tau] = (runningSum == 0f) ? 0f : diff[tau] * tau / runningSum;
        }

        // Step 4: find the first lag where CMNDF dips below the threshold, then
        // keep going to find the absolute minimum in that dip
        int bestTau = -1;
        for (int tau = minLag; tau <= maxLag; tau++) {
            if (cmndf[tau] < CONFIDENCE_THRESHOLD) {
                // Walk forward while still descending
                while (tau + 1 <= maxLag && cmndf[tau + 1] < cmndf[tau]) {
                    tau++;
                }
                bestTau = tau;
                break;
            }
        }

        // If nothing crossed the threshold, pick the global minimum and check it
        if (bestTau == -1) {
            float minVal = Float.MAX_VALUE;
            for (int tau = minLag; tau <= maxLag; tau++) {
                if (cmndf[tau] < minVal) {
                    minVal = cmndf[tau];
                    bestTau = tau;
                }
            }
            if (minVal >= CONFIDENCE_THRESHOLD) {
                return -1f;
            }
        }

        // Step 5: parabolic interpolation around bestTau for sub-sample accuracy
        float refinedTau = parabolicInterpolation(cmndf, bestTau, minLag, maxLag);

        return sampleRate / refinedTau;
    }

    // Fits a parabola to the three points around the peak and returns the refined minimum
    private static float parabolicInterpolation(float[] values, int tau, int minTau, int maxTau) {
        if (tau <= minTau || tau >= maxTau) {
            return tau;
        }
        float prev = values[tau - 1];
        float curr = values[tau];
        float next = values[tau + 1];
        float denom = 2f * (prev - 2f * curr + next);
        if (denom == 0f) {
            return tau;
        }
        float offset = (prev - next) / denom;
        // Clamp to stay within half a sample of the integer lag
        if (offset < -0.5f) offset = -0.5f;
        if (offset >  0.5f) offset =  0.5f;
        return tau + offset;
    }
}
