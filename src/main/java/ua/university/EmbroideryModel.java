package ua.university;

import javafx.scene.paint.Color;

public class EmbroideryModel {
    private int rows;
    private int cols;
    private Color[][] pattern;

    public EmbroideryModel(int rows, int cols) {
        this.rows = rows;
        this.cols = cols;
        this.pattern = new Color[rows][cols];
        clear();
    }

    public void clear() {
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                pattern[r][c] = Color.WHITE;
            }
        }
    }

    // Метод виключно для сумісності з твоїм головним меню, щоб не було помилок
    public int[][] getMariaMatrix() {
        return generateCustomMatrix("МАРІЯ");
    }

    // Головний метод: бере ім'я і збирає символи з класу EmbroideryAlphabet
    public int[][] generateCustomMatrix(String name) {
        String cleanName = name.trim().toUpperCase();
        int size = 40;
        int[][] matrix = new int[size][size];

        // Тут ми просто послідовно беремо символи літер
        for (int i = 0; i < cleanName.length(); i++) {
            char letter = cleanName.charAt(i);
            int[][] letterMatrix = EmbroideryAlphabet.getMatrix(letter);

            // Накладаємо матрицю літери на загальну сітку
            for (int r = 0; r < letterMatrix.length; r++) {
                for (int c = 0; c < letterMatrix[0].length; c++) {
                    // Якщо в матриці літери стоїть 1 або 2 — переносимо її в загальний малюнок
                    if (letterMatrix[r][c] > 0 && r < size && c < size) {
                        matrix[r][c] = letterMatrix[r][c];
                    }
                }
            }
        }
        return matrix;
    }

    public Color getColor(int r, int c) {
        if (r >= 0 && r < rows && c >= 0 && c < cols) return pattern[r][c];
        return Color.WHITE;
    }
    public void setColor(int r, int c, Color color) {
        if (r >= 0 && r < rows && c >= 0 && c < cols) pattern[r][c] = color;
    }
    public int getRows() { return rows; }
    public int getCols() { return cols; }
    public void resize(int newRows, int newCols) {
        this.rows = newRows;
        this.cols = newCols;
        this.pattern = new Color[newRows][newCols];
        clear();
    }
}