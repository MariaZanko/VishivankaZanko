package ua.university;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {

    private Stage mainStage;
    private EmbroideryModel model;

    @Override
    public void start(Stage primaryStage) {
        this.mainStage = primaryStage;

        // Створюємо модель вишивки (наприклад, стандартно 40х40)
        this.model = new EmbroideryModel(40, 40);

        // Показуємо головне меню при старті
        showMainMenu();

        primaryStage.setTitle("Створення схем української вишивки");
        primaryStage.show();
    }

    // Додали геттер, щоб модель була доступна іншим класам
    public EmbroideryModel getModel() {
        return this.model;
    }

    public void showMainMenu() {
        MainMenuGrid menuGrid = new MainMenuGrid(this);
        Scene scene = new Scene(menuGrid.getLayout(), 450, 400);
        mainStage.setScene(scene);
    }

    public void showEditor(boolean animateMaria) {
        // Передаємо параметр анімації в конструктор екрана редактора
        EditorGrid editorGrid = new EditorGrid(this, model, animateMaria);

        int width = model.getCols() * 15 + 40;
        int height = model.getRows() * 15 + 140;
        Scene scene = new Scene(editorGrid.getLayout(), width, height);
        mainStage.setScene(scene);
    }

    public static void main(String[] args) {
        launch(args);
    }
}