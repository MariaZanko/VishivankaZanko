package ua.university;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.embed.swing.SwingFXUtils;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.*;
import javafx.scene.image.WritableImage;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.FileChooser;
import javafx.util.Duration;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class EditorGrid {

    private final BorderPane layout;
    private final MainApp app;
    private final EmbroideryModel model;

    private Canvas canvas;
    private final int cellSize = 15;
    private Color currentColor = Color.BLACK;

    private CheckBox cbHorizontal;
    private CheckBox cbVertical;
    private CheckBox cbMirror;
    private Timeline currentTimeline; // щоб зупиняти стару анімацію перед новою

    public EditorGrid(MainApp app, EmbroideryModel model, boolean animateDefault) {
        this.app = app;
        this.model = model;
        this.layout = new BorderPane();
        initLayout();

        if (animateDefault) {
            startEmbroideryAnimation("МАРІЯ");
        } else {
            drawGrid();
        }
    }

    private void initLayout() {
        canvas = new Canvas(model.getCols() * cellSize, model.getRows() * cellSize);

        canvas.addEventHandler(MouseEvent.MOUSE_PRESSED, this::handleMouseClick);
        canvas.addEventHandler(MouseEvent.MOUSE_DRAGGED, this::handleMouseClick);

        StackPane canvasCenterer = new StackPane(canvas);
        canvasCenterer.setAlignment(Pos.CENTER);
        canvasCenterer.setStyle("-fx-background-color: #f5f5f5;");

        ScrollPane scrollPane = new ScrollPane(canvasCenterer);
        scrollPane.setPannable(true);
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(true);
        layout.setCenter(scrollPane);

        // ВЕРХНЯ ПАНЕЛЬ: Додано генерацію за ім'ям людини!
        HBox topBar = new HBox(12);
        topBar.setPadding(new Insets(10));
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setStyle("-fx-background-color: #f0f0f0; -fx-border-color: #cccccc; -fx-border-width: 0 0 1 0;");

        TextField tfName = new TextField("Марія");
        tfName.setPromptText("Введіть ім'я...");
        tfName.setPrefWidth(120);
        Button btnGenName = new Button("Генерувати оберіг імені");
        btnGenName.setStyle("-fx-background-color: #D32F2F; -fx-text-fill: white; -fx-font-weight: bold;");

        btnGenName.setOnAction(e -> startEmbroideryAnimation(tfName.getText()));

        TextField tfRows = new TextField(String.valueOf(model.getRows()));
        tfRows.setPrefWidth(40);
        TextField tfCols = new TextField(String.valueOf(model.getCols()));
        tfCols.setPrefWidth(40);
        Button btnResize = new Button("Сітка");

        btnResize.setOnAction(e -> {
            try {
                int r = Integer.parseInt(tfRows.getText());
                int c = Integer.parseInt(tfCols.getText());
                if (r > 0 && c > 0) {
                    model.resize(r, c);
                    canvas.setWidth(c * cellSize);
                    canvas.setHeight(r * cellSize);
                    drawGrid();
                }
            } catch (NumberFormatException ex) {
                System.out.println("Помилка розміру");
            }
        });

        Button btnSave = new Button("Зберегти PNG");
        Button btnLoad = new Button("Відкрити PNG");
        btnSave.setOnAction(e -> saveToPNG());
        btnLoad.setOnAction(e -> loadFromPNG());

        topBar.getChildren().addAll(
                new Label("Ім'я:"), tfName, btnGenName, new Separator(),
                new Label("Рядки/Стовпчики:"), tfRows, tfCols, btnResize,
                new Separator(), btnSave, btnLoad
        );
        layout.setTop(topBar);

        // Нижня панель
        VBox bottomBar = new VBox(10);
        bottomBar.setPadding(new Insets(10));
        bottomBar.setStyle("-fx-background-color: #e0e0e0; -fx-border-color: #cccccc; -fx-border-width: 1 0 0 0;");

        HBox toolsRow = new HBox(15);
        toolsRow.setAlignment(Pos.CENTER);

        ColorPicker colorPicker = new ColorPicker(currentColor);
        colorPicker.setOnAction(e -> currentColor = colorPicker.getValue());

        cbHorizontal = new CheckBox("Горизонтальна симетрія");
        cbVertical = new CheckBox("Вертикальна симетрія");
        cbMirror = new CheckBox("Дзеркально");
        cbMirror.setSelected(true);

        Button btnClear = new Button("Очистити");
        btnClear.setOnAction(e -> {
            if (currentTimeline != null) currentTimeline.stop();
            model.clear();
            drawGrid();
        });

        Button btnBack = new Button("В меню");
        btnBack.setOnAction(e -> {
            if (currentTimeline != null) currentTimeline.stop();
            app.showMainMenu();
        });

        toolsRow.getChildren().addAll(
                new Label("Колір:"), colorPicker,
                cbHorizontal, cbVertical, cbMirror,
                btnClear, btnBack
        );
        bottomBar.getChildren().add(toolsRow);
        layout.setBottom(bottomBar);
    }

    // ДИНАМІЧНА АНІМАЦІЯ ВИТУРУНКУ ДЛЯ БУДЬ-ЯКОГО ІМЕНІ
    private void startEmbroideryAnimation(String name) {
        if (currentTimeline != null) {
            currentTimeline.stop(); // зупиняємо попередню анімацію, якщо вона ще малювалася
        }

        model.clear();
        drawGrid();

        int[][] matrix = model.generateCustomMatrix(name);
        int startR = (model.getRows() - matrix.length) / 2;
        int startC = (model.getCols() - matrix[0].length) / 2;

        List<int[]> points = new ArrayList<>();
        for (int r = 0; r < matrix.length; r++) {
            for (int c = 0; c < matrix[r].length; c++) {
                if (matrix[r][c] != 0) {
                    points.add(new int[]{startR + r, startC + c, matrix[r][c]});
                }
            }
        }

        currentTimeline = new Timeline();
        for (int i = 0; i < points.size(); i++) {
            int[] point = points.get(i);
            KeyFrame frame = new KeyFrame(Duration.millis(i * 12), e -> {
                Color col = (point[2] == 1) ? Color.BLACK : Color.RED;
                model.setColor(point[0], point[1], col);
                drawGrid();
            });
            currentTimeline.getKeyFrames().add(frame);
        }
        currentTimeline.play();
    }

    private void handleMouseClick(MouseEvent event) {
        int c = (int) (event.getX() / cellSize);
        int r = (int) (event.getY() / cellSize);

        if (c >= 0 && c < model.getCols() && r >= 0 && r < model.getRows()) {
            model.setColor(r, c, currentColor);
            applySymmetryLogic(r, c);
            drawGrid();
        }
    }

    private void applySymmetryLogic(int r, int c) {
        int maxR = model.getRows() - 1;
        int maxC = model.getCols() - 1;
        boolean hor = cbHorizontal.isSelected();
        boolean vert = cbVertical.isSelected();
        boolean mirror = cbMirror.isSelected();

        if (hor) {
            int targetR = mirror ? (maxR - r) : (r + model.getRows() / 2) % model.getRows();
            model.setColor(targetR, c, currentColor);
        }
        if (vert) {
            int targetC = mirror ? (maxC - c) : (c + model.getCols() / 2) % model.getCols();
            model.setColor(r, targetC, currentColor);
        }
        if (hor && vert) {
            int targetR = mirror ? (maxR - r) : (r + model.getRows() / 2) % model.getRows();
            int targetC = mirror ? (maxC - c) : (c + model.getCols() / 2) % model.getCols();
            model.setColor(targetR, targetC, currentColor);
        }
    }

    private void drawGrid() {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());

        for (int r = 0; r < model.getRows(); r++) {
            for (int c = 0; c < model.getCols(); c++) {
                gc.setFill(model.getColor(r, c));
                gc.fillRect(c * cellSize, r * cellSize, cellSize, cellSize);

                gc.setStroke(Color.LIGHTGRAY);
                gc.setLineWidth(0.5);
                gc.strokeRect(c * cellSize, r * cellSize, cellSize, cellSize);
            }
        }
    }

    private void saveToPNG() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Зберегти схему");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PNG файли (*.png)", "*.png"));
        File file = fileChooser.showSaveDialog(canvas.getScene().getWindow());

        if (file != null) {
            WritableImage writableImage = new WritableImage((int) canvas.getWidth(), (int) canvas.getHeight());
            canvas.snapshot(null, writableImage);
            BufferedImage bufferedImage = SwingFXUtils.fromFXImage(writableImage, null);
            try {
                ImageIO.write(bufferedImage, "png", file);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private void loadFromPNG() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Відкрити схему");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PNG файли (*.png)", "*.png"));
        File file = fileChooser.showOpenDialog(canvas.getScene().getWindow());

        if (file != null) {
            try {
                BufferedImage bufferedImage = ImageIO.read(file);
                if (bufferedImage != null) {
                    int newCols = bufferedImage.getWidth() / cellSize;
                    int newRows = bufferedImage.getHeight() / cellSize;
                    if (newCols == 0 || newRows == 0) return;

                    model.resize(newRows, newCols);
                    canvas.setWidth(newCols * cellSize);
                    canvas.setHeight(newRows * cellSize);

                    for (int r = 0; r < newRows; r++) {
                        for (int c = 0; c < newCols; c++) {
                            int x = c * cellSize + cellSize / 2;
                            int y = r * cellSize + cellSize / 2;
                            if (x < bufferedImage.getWidth() && y < bufferedImage.getHeight()) {
                                int argb = bufferedImage.getRGB(x, y);
                                java.awt.Color awtColor = new java.awt.Color(argb, true);
                                Color fxColor = Color.rgb(awtColor.getRed(), awtColor.getGreen(), awtColor.getBlue(), awtColor.getAlpha() / 255.0);
                                model.setColor(r, c, fxColor);
                            }
                        }
                    }
                    drawGrid();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public BorderPane getLayout() {
        return layout;
    }
}