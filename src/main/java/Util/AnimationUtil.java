package Util;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * 11/10 Standard: Micro-interaction and Animation Utility
 * Provides smooth transitions and premium feel for Swing components.
 */
public class AnimationUtil {

    /**
     * Smoothly fades in a component from transparent to opaque.
     */
    public static void fadeIn(JComponent comp, int durationMs) {
        // [TODO]: Requires custom LayerUI or wrapper to support alpha in standard Swing
        // comp.setAlpha(0.0f); 
    }

    /**
     * Slides a component up from its current position.
     */
    public static void slideUp(JComponent comp, int distance, int durationMs) {
        Point target = comp.getLocation();
        comp.setLocation(target.x, target.y + distance);
        
        Timer timer = new Timer(10, null);
        long start = System.currentTimeMillis();
        
        timer.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                float elapsed = (System.currentTimeMillis() - start) / (float) durationMs;
                if (elapsed >= 1.0f) {
                    comp.setLocation(target);
                    timer.stop();
                } else {
                    int currentY = target.y + (int) (distance * (1.0f - elapsed));
                    comp.setLocation(target.x, currentY);
                }
            }
        });
        timer.start();
    }
}
