package sn.senthioonodiexna.util;

import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.ParallelTransition;
import javafx.animation.TranslateTransition;
import javafx.scene.Node;
import javafx.util.Duration;

import java.util.List;

/**
 * Utilitaire centralisé d'animations JavaFX fluides et discrètes.
 * Durées courtes (180-230 ms) pour ne jamais bloquer les interactions.
 */
public class TransitionUtil {

    private TransitionUtil() {}

    public static void animateSceneEnter(Node node) {
        if (node == null) return;
        node.setOpacity(0.0);

        FadeTransition fade = new FadeTransition(Duration.millis(210), node);
        fade.setFromValue(0.0);
        fade.setToValue(1.0);
        fade.setInterpolator(Interpolator.EASE_OUT);
        fade.play();
    }

    public static void animateContentEnter(Node node) {
        if (node == null) return;
        node.setOpacity(0.0);
        node.setTranslateX(14.0);

        FadeTransition fade = new FadeTransition(Duration.millis(200), node);
        fade.setFromValue(0.0);
        fade.setToValue(1.0);
        fade.setInterpolator(Interpolator.EASE_OUT);

        TranslateTransition slide = new TranslateTransition(Duration.millis(200), node);
        slide.setFromX(14.0);
        slide.setToX(0.0);
        slide.setInterpolator(Interpolator.EASE_OUT);

        ParallelTransition pt = new ParallelTransition(fade, slide);
        pt.play();
    }

    public static void animateCardAppear(List<? extends Node> nodes) {
        if (nodes == null || nodes.isEmpty()) return;
        int index = 0;
        for (Node n : nodes) {
            n.setOpacity(0.0);
            n.setTranslateY(8.0);

            int delayMs = Math.min(index * 28, 160);
            FadeTransition fade = new FadeTransition(Duration.millis(180), n);
            fade.setFromValue(0.0);
            fade.setToValue(1.0);
            fade.setDelay(Duration.millis(delayMs));
            fade.setInterpolator(Interpolator.EASE_OUT);

            TranslateTransition slide = new TranslateTransition(Duration.millis(180), n);
            slide.setFromY(8.0);
            slide.setToY(0.0);
            slide.setDelay(Duration.millis(delayMs));
            slide.setInterpolator(Interpolator.EASE_OUT);

            new ParallelTransition(fade, slide).play();
            index++;
        }
    }
}
