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

    public int[][] getMariaMatrix() {
        return generateCustomMatrix("МАРІЯ");
    }

    // ОНОВЛЕНИЙ МЕТОД: Розподіляє літери від центра по колу (вгору, вправо, вниз, вліво)
    public int[][] generateCustomMatrix(String name) {
        String cleanName = name.trim().toUpperCase();
        int size = 40; // Розмір нашої великої матриці орнаменту
        int[][] matrix = new int[size][size];

        // Знаходимо центр великої сітки (це буде точка 20, 20)
        int centerR = size / 2;
        int centerC = size / 2;

        // Крок зміщення між літерами (відстань від центра для кожної нової літери)
        int step = 6;

        for (int i = 0; i < cleanName.length(); i++) {
            char letter = cleanName.charAt(i);

            // Тепер цей метод викликається без помилок, бо ти додала його в алфавіт!
            int[][] letterMatrix = EmbroideryAlphabet.getMatrix(letter);

            if (letterMatrix == null) continue;

            // Початкова точка для поточної літери (за замовчуванням — центр)
            int letterCenterR = centerR;
            int letterCenterC = centerC;

            // Якщо це не перша літера імені, ми зміщуємо її центр в один із боків
            if (i > 0) {
                int direction = (i - 1) % 4; // 0 - вгору, 1 - вправо, 2 - вниз, 3 - вліво
                int distance = ((i - 1) / 4 + 1) * step;

                switch (direction) {
                    case 0 -> letterCenterR -= distance; // Зміщуємо вгору
                    case 1 -> letterCenterC += distance; // Зміщуємо вправо
                    case 2 -> letterCenterR += distance; // Зміщуємо вниз
                    case 3 -> letterCenterC -= distance; // Зміщуємо вліво
                }
            }

            // Вираховуємо лівий верхній кут для маленької матриці літери,
            // щоб її геометричний центр збігався з розрахованим `letterCenter`
            int startR = letterCenterR - (letterMatrix.length / 2);
            int startC = letterCenterC - (letterMatrix[0].length / 2);

            // Накладаємо маленьку матрицю літери на велику сітку 40х40
            for (int r = 0; r < letterMatrix.length; r++) {
                for (int c = 0; c < letterMatrix[0].length; c++) {
                    int targetR = startR + r;
                    int targetC = startC + c;

                    // Перевіряємо, чи не виходимо ми за межі сітки 40х40
                    if (targetR >= 0 && targetR < size && targetC >= 0 && targetC < size) {
                        // Якщо в матриці літери є зафарбований піксель (1), копіюємо його
                        if (letterMatrix[r][c] > 0) {
                            matrix[targetR][targetC] = letterMatrix[r][c];
                        }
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
        Color[][] newPattern = new Color[newRows][newCols];
        for (int r = 0; r < newRows; r++) {
            for (int c = 0; c < newCols; c++) {
                if (r < rows && c < cols) {
                    newPattern[r][c] = pattern[r][c];
                } else {
                    newPattern[r][c] = Color.WHITE;
                }
            }
        }
        this.rows = newRows;
        this.cols = newCols;
        this.pattern = newPattern;
    }
}