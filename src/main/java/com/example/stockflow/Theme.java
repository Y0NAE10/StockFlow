package com.example.stockflow;

import javafx.collections.ListChangeListener;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ScrollPane;
import javafx.stage.Window;

import java.util.LinkedHashMap;
import java.util.Map;

/** Light and dark mode. Dark mode loads Dark.css on top of the light look. */
final class Theme {
    private Theme() {}

    /** Light colours in some FXML files and the dark colour that replaces each one. */
    private static final Map<String, String> SWAP = new LinkedHashMap<>();
    static {
        SWAP.put("-fx-background-color: white", "-fx-background-color: #1a2332");
        for (String c : new String[]{"#f5f7fb", "#f4f7fb", "#f4f6f8"}) SWAP.put(c, "#0f1623");   // page backgrounds
        for (String c : new String[]{"#e2e6ec", "#e1e7ef", "#e0e5ec"}) SWAP.put(c, "#2b3a52");   // borders
        for (String c : new String[]{"#1c2d45", "#17365d", "#244b3b", "#202a25", "#34465d", "#596a80", "#53657c"})
            SWAP.put(c, "#e6edf7");                                                                // dark text -> light text
        for (String c : new String[]{"#718096", "#667085", "#6b7b91", "#8290a3", "#6b778a", "#637188", "#98a2b3"})
            SWAP.put(c, "#8fa1ba");                                                                // grey text
        SWAP.put("#147d64", "#3ecf9e");
        SWAP.put("#b42318", "#ff8b85");
    }

    /** Call once at start-up for pop-ups to follow dark mode. */
    static void install() {
        Window.getWindows().addListener((ListChangeListener<Window>) change -> {
            while (change.next()) {
                if (!change.wasAdded()) continue;
                for (Window w : change.getAddedSubList()) {
                    if (w != StockFlowApp.stage && w.getScene() != null) apply(w.getScene());
                }
            }
        });
    }

    /** Applies dark mode to a screen. Does nothing in light mode. */
    static void apply(Scene scene) {
        if (scene == null || !Settings.darkMode()) return;
        String css = Resources.stylesheet("Dark.css");
        if (css == null) return;
        Parent root = scene.getRoot();
        if (!root.getStylesheets().contains(css)) root.getStylesheets().add(css);
        darkenInlineStyles(root);
    }

    // swap light colors in inline styles
    private static void darkenInlineStyles(Node node) {
        String style = node.getStyle();
        if (style != null && !style.isEmpty()) {
            String result = style;
            for (Map.Entry<String, String> e : SWAP.entrySet()) result = result.replace(e.getKey(), e.getValue());
            if (!result.equals(style)) node.setStyle(result);
        }
        // look inside scroll panes too
        if (node instanceof ScrollPane sp && sp.getContent() != null) darkenInlineStyles(sp.getContent());
        if (node instanceof Parent p) for (Node child : p.getChildrenUnmodifiable()) darkenInlineStyles(child);
    }
}