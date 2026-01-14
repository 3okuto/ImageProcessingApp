package com.example.paintfx.ui;

import com.example.paintfx.controller.FilterController;
import com.example.paintfx.model.ImageHistory;
import com.example.paintfx.model.ImageManager;
import com.example.paintfx.model.filter.ImageFilter;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.ScrollEvent;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.util.Optional;

public class MainView {

    private final BorderPane root = new BorderPane();
    private final Stage stage;

    private final ImageManager imageManager;
    private final ImageHistory history;
    private final FilterController controller;

    private final ImageView imageView = new ImageView();
    private final StackPane contentHolder = new StackPane();
    private final Group contentGroup = new Group(contentHolder);
    private final ScrollPane scrollPane = new ScrollPane();

    private final Slider zoomSlider = new Slider(0.10, 10.00, 1.00);

    private final TextArea logArea = new TextArea();
    private final Label statusLabel = new Label("Ready");

    private final Button undoBtn = new Button("Undo");
    private final Button redoBtn = new Button("Redo");
    private final Button resetBtn = new Button("Reset to Original");
    private final Button resizeBtn = new Button("Resize...");

    private double baseFitWidth = -1;
    private double baseFitHeight = -1;

    public MainView(Stage stage, ImageManager imageManager) {
        this.stage = stage;
        this.imageManager = imageManager;
        this.history = new ImageHistory(30);
        this.controller = new FilterController(imageManager, history);

        createLayout();
        refreshUiState();
    }

    public Parent getRoot() {
        return root;
    }

    private void createLayout() {
        root.setTop(createMenuBar());
        root.setLeft(createLeftPanel());
        root.setCenter(createImageArea());
        root.setBottom(createBottomPane());
    }

    private MenuBar createMenuBar() {
        Menu file = new Menu("File");
        MenuItem generate = new MenuItem("Generate RGB Image...");
        MenuItem load = new MenuItem("Load Image...");
        MenuItem save = new MenuItem("Save Image...");
        MenuItem exit = new MenuItem("Exit");

        generate.setOnAction(e -> onGenerate());

        load.setOnAction(e -> {
            try {
                imageManager.loadImage(stage);
                controller.clearHistory();
                zoomSlider.setValue(1.0);
                updateImageView(true);
                log("Image loaded.");
                status("Image loaded");
                refreshUiState();
                centerViewport();
            } catch (Exception ex) {
                error(ex.getMessage());
            }
        });

        save.setOnAction(e -> {
            try {
                imageManager.saveImage(stage);
                log("Image saved.");
                status("Image saved");
            } catch (Exception ex) {
                error(ex.getMessage());
            }
        });

        exit.setOnAction(e -> stage.close());

        file.getItems().addAll(generate, new SeparatorMenuItem(), load, save, new SeparatorMenuItem(), exit);

        Menu edit = new Menu("Edit");
        MenuItem miUndo = new MenuItem("Undo");
        MenuItem miRedo = new MenuItem("Redo");
        MenuItem miReset = new MenuItem("Reset to Original");
        MenuItem miResize = new MenuItem("Resize...");

        miUndo.setOnAction(e -> { controller.undo(); updateImageView(false); refreshUiState(); });
        miRedo.setOnAction(e -> { controller.redo(); updateImageView(false); refreshUiState(); });
        miReset.setOnAction(e -> { controller.resetToOriginal(); updateImageView(true); refreshUiState(); centerViewport(); });
        miResize.setOnAction(e -> onResize());

        edit.getItems().addAll(miUndo, miRedo, new SeparatorMenuItem(), miReset, miResize);

        Menu help = new Menu("Help");
        MenuItem about = new MenuItem("About");
        about.setOnAction(e -> new AboutDialog(stage).show());
        help.getItems().add(about);

        return new MenuBar(file, edit, help);
    }

    private VBox createLeftPanel() {
        VBox box = new VBox(10);
        box.setPadding(new Insets(10));
        box.setPrefWidth(280);

        Label filtersLbl = new Label("Filters");
        filtersLbl.setStyle("-fx-font-size: 13; -fx-font-weight: bold;");

        VBox filterButtons = new VBox(6);
        controller.getFilters().keySet().forEach(name -> {
            Button b = new Button(name);
            b.setMaxWidth(Double.MAX_VALUE);
            b.setOnAction(e -> {
                try {
                    controller.applyFilter(name);
                    updateImageView(false);
                    log("Filter applied: " + name);
                    status("Filter applied");
                    refreshUiState();
                } catch (ImageFilter.FilterException ex) {
                    error(ex.getMessage());
                }
            });
            filterButtons.getChildren().add(b);
        });

        ScrollPane filtersScroll = new ScrollPane(filterButtons);
        filtersScroll.setFitToWidth(true);
        VBox.setVgrow(filtersScroll, Priority.ALWAYS);

        Label zoomLbl = new Label("Zoom");
        zoomSlider.setShowTickLabels(true);
        zoomSlider.setShowTickMarks(true);
        zoomSlider.valueProperty().addListener((obs, ov, nv) -> updateZoomKeepCenter());

        HBox editButtons = new HBox(8, undoBtn, redoBtn);
        editButtons.setAlignment(Pos.CENTER_LEFT);

        undoBtn.setOnAction(e -> { controller.undo(); updateImageView(false); refreshUiState(); });
        redoBtn.setOnAction(e -> { controller.redo(); updateImageView(false); refreshUiState(); });

        resetBtn.setMaxWidth(Double.MAX_VALUE);
        resetBtn.setOnAction(e -> { controller.resetToOriginal(); updateImageView(true); refreshUiState(); centerViewport(); });

        resizeBtn.setMaxWidth(Double.MAX_VALUE);
        resizeBtn.setOnAction(e -> onResize());

        box.getChildren().addAll(filtersLbl, filtersScroll, new Separator(), zoomLbl, zoomSlider, editButtons, resetBtn, resizeBtn);
        return box;
    }

    private Parent createImageArea() {
        imageView.setPreserveRatio(true);
        imageView.setSmooth(true);

        contentHolder.getChildren().setAll(imageView);
        contentHolder.setPadding(new Insets(24));
        contentHolder.setMinSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);

        scrollPane.setContent(contentGroup);
        scrollPane.setPannable(true);
        scrollPane.setFitToWidth(false);
        scrollPane.setFitToHeight(false);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

        scrollPane.addEventFilter(ScrollEvent.SCROLL, e -> {
            if (e.isControlDown()) {
                double step = e.getDeltaY() > 0 ? 0.10 : -0.10;
                zoomSlider.setValue(clamp(zoomSlider.getValue() + step, zoomSlider.getMin(), zoomSlider.getMax()));
                e.consume();
            }
        });

        StackPane wrapper = new StackPane(scrollPane);
        wrapper.setStyle("-fx-background-color: #2f2f2f;");
        return wrapper;
    }

    private VBox createBottomPane() {
        VBox box = new VBox(6);
        box.setPadding(new Insets(8));

        logArea.setEditable(false);
        logArea.setWrapText(true);
        logArea.setPrefRowCount(6);
        logArea.setStyle("-fx-font-size: 13px;");

        HBox statusBox = new HBox(statusLabel);
        statusLabel.setStyle("-fx-text-fill: #666;");

        box.getChildren().addAll(logArea, statusBox);
        return box;
    }

    private void onGenerate() {
        Optional<Size> sizeOpt = askSize("Generate RGB Image", 800, 600);
        if (sizeOpt.isEmpty()) return;

        Size s = sizeOpt.get();
        if (s.width <= 0 || s.height <= 0) {
            error("Width and height must be positive.");
            return;
        }

        controller.generateImage(s.width, s.height);
        zoomSlider.setValue(1.0);
        updateImageView(true);
        log("Image generated: " + s.width + "x" + s.height);
        status("Image generated");
        refreshUiState();
        centerViewport();
    }

    private void onResize() {
        if (!imageManager.hasImage()) return;

        int curW = imageManager.getCurrentImage().getWidth();
        int curH = imageManager.getCurrentImage().getHeight();

        Optional<Size> sizeOpt = askSize("Resize Image", curW, curH);
        if (sizeOpt.isEmpty()) return;

        Size s = sizeOpt.get();
        if (s.width <= 0 || s.height <= 0) {
            error("Width and height must be positive.");
            return;
        }

        controller.resizeImage(s.width, s.height);
        zoomSlider.setValue(1.0);
        updateImageView(true);
        log("Image resized: " + s.width + "x" + s.height);
        status("Image resized");
        refreshUiState();
        centerViewport();
    }

    private void updateImageView(boolean resetBaseSize) {
        Image img = imageManager.getFxImage();
        imageView.setImage(img);

        if (img == null) {
            baseFitWidth = -1;
            baseFitHeight = -1;
            return;
        }

        if (resetBaseSize || baseFitWidth <= 0 || baseFitHeight <= 0) {
            baseFitWidth = img.getWidth();
            baseFitHeight = img.getHeight();
        }

        applyZoomToFitSize();
    }

    private void updateZoomKeepCenter() {
        if (imageView.getImage() == null) return;

        double oldH = scrollPane.getHvalue();
        double oldV = scrollPane.getVvalue();

        applyZoomToFitSize();

        scrollPane.applyCss();
        scrollPane.layout();

        scrollPane.setHvalue(oldH);
        scrollPane.setVvalue(oldV);

        status(String.format("Zoom: %.2fx", zoomSlider.getValue()));
    }

    private void applyZoomToFitSize() {
        double z = zoomSlider.getValue();

        imageView.setFitWidth(baseFitWidth * z);
        imageView.setFitHeight(baseFitHeight * z);

        contentHolder.applyCss();
        contentHolder.layout();
    }

    private void refreshUiState() {
        boolean has = imageManager.hasImage();

        undoBtn.setDisable(!has || !controller.canUndo());
        redoBtn.setDisable(!has || !controller.canRedo());
        resetBtn.setDisable(!has);
        resizeBtn.setDisable(!has);
        zoomSlider.setDisable(!has);

        VBox left = (VBox) root.getLeft();
        ScrollPane filtersScroll = (ScrollPane) left.getChildren().get(1);
        VBox filterButtons = (VBox) filtersScroll.getContent();
        filterButtons.getChildren().forEach(n -> n.setDisable(!has));
    }

    private void centerViewport() {
        scrollPane.setHvalue(0.5);
        scrollPane.setVvalue(0.5);
    }

    private void log(String msg) {
        logArea.appendText("[" + java.time.LocalTime.now().withNano(0) + "] " + msg + "\n");
    }

    private void status(String msg) {
        statusLabel.setText(msg);
    }

    private void error(String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK);
        a.initOwner(stage);
        a.setTitle("Error");
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }

    private static double clamp(double v, double lo, double hi) {
        return Math.max(lo, Math.min(hi, v));
    }

    private static final class Size {
        final int width;
        final int height;

        Size(int width, int height) {
            this.width = width;
            this.height = height;
        }
    }

    private Optional<Size> askSize(String title, int defaultWidth, int defaultHeight) {
        Dialog<Size> dialog = new Dialog<>();
        dialog.initOwner(stage);
        dialog.setTitle(title);
        dialog.setHeaderText(null);

        ButtonType okType = new ButtonType("OK", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(okType, ButtonType.CANCEL);

        TextField widthField = new TextField(String.valueOf(defaultWidth));
        TextField heightField = new TextField(String.valueOf(defaultHeight));

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(10));

        grid.add(new Label("Width (px):"), 0, 0);
        grid.add(widthField, 1, 0);
        grid.add(new Label("Height (px):"), 0, 1);
        grid.add(heightField, 1, 1);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(button -> {
            if (button != okType) return null;
            try {
                int w = Integer.parseInt(widthField.getText().trim());
                int h = Integer.parseInt(heightField.getText().trim());
                return new Size(w, h);
            } catch (Exception ex) {
                return null;
            }
        });

        return dialog.showAndWait();
    }
}
