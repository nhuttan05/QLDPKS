package Util;

import java.util.Map;

/**
 * AI-lite: Revenue Forecasting Service
 * Predicts next period revenue using simple linear trend analysis.
 */
public class ForecastService {
    
    public static double predictNext(Map<String, Double> history) {
        if (history == null || history.size() < 2) return 0.0;
        
        // Convert map to sorted list of values
        Double[] values = history.values().toArray(new Double[0]);
        int n = values.length;
        
        // Simple linear regression (y = mx + b)
        double sumX = 0, sumY = 0, sumXY = 0, sumX2 = 0;
        for (int i = 0; i < n; i++) {
            sumX += i;
            sumY += values[i];
            sumXY += (i * values[i]);
            sumX2 += (i * i);
        }
        
        double denominator = (n * sumX2 - sumX * sumX);
        if (denominator == 0) return values[n-1]; // No trend
        
        double slope = (n * sumXY - sumX * sumY) / denominator;
        double intercept = (sumY - slope * sumX) / n;
        
        // Predict next value (x = n)
        double prediction = slope * n + intercept;
        
        // Ensure not negative
        return Math.max(0, prediction);
    }
}
