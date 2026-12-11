package com.example.stockflow;

import javafx.beans.property.StringProperty;
import javafx.collections.ListChangeListener;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ComboBoxBase;
import javafx.scene.control.Control;
import javafx.scene.control.Labeled;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextInputControl;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.util.ArrayList;
import java.util.List;

/**
 * Language support (English / Filipino).
 * Screens are written in English. When Filipino is chosen, text is translated
 * before it is drawn, using the table in {@link Translations}.
 */
final class I18n {
    // marks a scene as already hooked
    private static final String INSTALLED = "stockflow.i18n.installed";
    private I18n() {}

    static boolean isFilipino() { return Settings.FILIPINO.equals(Settings.language()); }

    /** Translates one text. Unchanged for English. */
    static String t(String text) { return isFilipino() ? Translations.toFilipino(text) : text; }

    /** Translates a scene and keeps translating when it changes. */
    static void install(Scene scene) {
        if (scene == null || scene.getProperties().containsKey(INSTALLED)) return;
        scene.getProperties().put(INSTALLED, Boolean.TRUE);
        // Runs before each layout pass
        scene.addPreLayoutPulseListener(() -> refresh(scene));
        refresh(scene);
    }

    /** Makes dialogs and pop-ups translate too. Call once at start-up. */
    static void installWindowHook() {
        Window.getWindows().addListener((ListChangeListener<Window>) change -> {
            while (change.next()) {
                if (change.wasAdded()) for (Window w : change.getAddedSubList()) hook(w);
            }
        });
        for (Window w : new ArrayList<>(Window.getWindows())) hook(w);
    }

    private static void hook(Window w) {
        install(w.getScene());
        w.sceneProperty().addListener((obs, oldScene, newScene) -> install(newScene));
    }

    private static void refresh(Scene scene) {
        if (!isFilipino()) return;
        // window title
        if (scene.getWindow() instanceof Stage stage) translate(stage.titleProperty());
        apply(scene.getRoot());
    }

    /** Translates a node and everything inside it. */
    static void apply(Node node) {
        if (node == null) return;
        // labels and buttons
        if (node instanceof Labeled l) translate(l.textProperty());
        // hint text in fields
        if (node instanceof TextInputControl tic) translate(tic.promptTextProperty());
        if (node instanceof ComboBoxBase<?> cb) translate(cb.promptTextProperty());
        // table headers
        if (node instanceof TableView<?> tv) columns(tv.getColumns());
        // tooltips
        if (node instanceof Control c && c.getTooltip() != null) translate(c.getTooltip().textProperty());
        // go through the children
        if (node instanceof Parent parent) {
            for (Node child : parent.getChildrenUnmodifiable()) apply(child);
        }
    }

    private static void columns(List<? extends TableColumn<?, ?>> cols) {
        for (TableColumn<?, ?> col : cols) {
            translate(col.textProperty());
            columns(col.getColumns());
        }
    }

    private static void translate(StringProperty prop) {
        // skip bound text
        if (prop == null || prop.isBound()) return;
        String before = prop.get();
        String after = Translations.toFilipino(before);
        // only set if it changed
        if (after != null && !after.equals(before)) prop.set(after);
    }
}
