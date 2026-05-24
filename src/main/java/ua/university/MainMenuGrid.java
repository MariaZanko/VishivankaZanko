package ua.university;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class MainMenuGrid {

    private final VBox layout;
    private final MainApp app;

    public MainMenuGrid(MainApp app) {
        this.app = app;
        this.layout = new VBox(15); // трохи зменшив відступ, щоб усе вмістилося
        initLayout();
    }

    private void initLayout() {
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(25));
        layout.setStyle("-fx-background-color: #fbf9f5; -fx-border-color: #8B0000; -fx-border-width: 3; -fx-border-insets: 10;");

        Label title = new Label("УКРАЇНСЬКА ВИШИВКА");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 26));
        title.setTextFill(Color.DARKRED);

        Label subtitle = new Label("Конструктор орнаментів");
        subtitle.setFont(Font.font("Arial", 13));
        subtitle.setTextFill(Color.GRAY);

        Button btnNew = new Button("Створити нову схему");
        Button btnLoad = new Button("Відкрити схему (PNG)");
        Button btnExit = new Button("Вихід");

        String btnStyle = "-fx-font-size: 13px; -fx-min-width: 200px; -fx-padding: 8px; -fx-font-weight: bold; -fx-background-radius: 5;";
        btnNew.setStyle(btnStyle + " -fx-background-color: #D32F2F; -fx-text-fill: white;");
        btnLoad.setStyle(btnStyle + " -fx-background-color: #388E3C; -fx-text-fill: white;");
        btnExit.setStyle(btnStyle + " -fx-background-color: #757575; -fx-text-fill: white;");

        // При кліку на "Нова схема" відкриваємо редактор. Анімація запуститься вже там!
        btnNew.setOnAction(e -> app.showEditor(true));
        btnLoad.setOnAction(e -> app.showEditor(false)); // відкриваємо порожній для завантаження
        btnExit.setOnAction(e -> System.exit(0));

        layout.getChildren().addAll(title, subtitle, btnNew, btnLoad, btnExit);

        // --- МІНІ-ПРЕВ'Ю ОРНАМЕНТУ ІМЕНІ ЗНИЗУ ---
        Label lblPreview = new Label("Оберіг імені твоєї програми (Марія):");
        lblPreview.setFont(Font.font("Arial", FontWeight.SEMI_BOLD, 11));
        lblPreview.setTextFill(Color.DARKSLATEGRAY);
        layout.getChildren().add(lblPreview);

        int[][] matrix = app.getModel().getMariaMatrix();
        int previewCell = 4; // маленький розмір пікселя для прев'ю
        Canvas previewCanvas = new Canvas(matrix[0].length * previewCell, matrix.length * previewCell);
        GraphicsContext gc = previewCanvas.getGraphicsContext2D();

        // Малюємо маленьку копію
        for (int r = 0; r < matrix.length; r++) {
            for (int c = 0; c < matrix[r].length; c++) {
                if (matrix[r][c] == 1) gc.setFill(Color.BLACK);
                else if (matrix[r][c] == 2) gc.setFill(Color.RED);
                else gc.setFill(Color.WHITE);

                gc.fillRect(c * previewCell, r * previewCell, previewCell, previewCell);
            }
        }
        layout.getChildren().add(previewCanvas);
    }

    public VBox getLayout() {
        return layout;
    }
}