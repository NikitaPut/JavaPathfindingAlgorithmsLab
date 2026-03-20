import java.util.*;

//——————————————————————————————————————————————————————————————————
// Класс для генерации карт с препятствиями
//——————————————————————————————————————————————————————————————————
public class MapGenerator {
    public static final int SIZE = 15;
    public static final int ORTHOGONAL_COST = 10;
    public static final int DIAGONAL_COST = 14;

    // Действия: 0-8 (влево-вверх, вверх, вправо-вверх, влево, центр, вправо, влево-вниз, вниз, вправо-вниз)
    public static final int[][] ACTIONS = {
            {-1, -1}, {-1, 0}, {-1, 1},
            {0, -1},  {0, 0},  {0, 1},
            {1, -1},  {1, 0},  {1, 1}
    };

    /**
     * Карта №1 - легкое поле с маленькими препятствиями
     */
    public static int[][] getMap1() {
        int[][] map = new int[SIZE][SIZE];
        // Инициализация пустым полем
        for (int i = 0; i < SIZE; i++) {
            Arrays.fill(map[i], 0);
        }

        // Добавление препятствий
        // Небольшие группы стен
        map[2][2] = 1; map[2][3] = 1;
        map[5][5] = 1; map[5][6] = 1; map[6][5] = 1;
        map[8][9] = 1; map[9][8] = 1; map[9][9] = 1;
        map[11][3] = 1; map[11][4] = 1; map[12][3] = 1;
        map[3][10] = 1; map[4][10] = 1; map[4][11] = 1;

        return map;
    }

    /**
     * Карта №2 - средняя сложность с различными типами препятствий
     */
    public static int[][] getMap2() {
        int[][] map = new int[SIZE][SIZE];
        for (int i = 0; i < SIZE; i++) {
            Arrays.fill(map[i], 0);
        }

        // Лабиринт средней сложности
        // Вертикальная стена
        for (int i = 3; i <= 10; i++) {
            map[i][7] = 1;
        }
        // Горизонтальная стена
        for (int j = 3; j <= 11; j++) {
            map[7][j] = 1;
        }
        // Отдельные препятствия
        map[2][10] = 1; map[2][11] = 1;
        map[4][3] = 1; map[5][3] = 1; map[6][3] = 1;
        map[10][10] = 1; map[11][10] = 1;
        map[12][4] = 1; map[12][5] = 1;

        return map;
    }

    /**
     * Карта №3 - сложная карта с узкими проходами
     */
    public static int[][] getMap3() {
        int[][] map = new int[SIZE][SIZE];
        for (int i = 0; i < SIZE; i++) {
            Arrays.fill(map[i], 0);
        }

        // Внешние стены
        for (int i = 0; i < SIZE; i++) {
            map[i][0] = 1;
            map[i][SIZE-1] = 1;
            map[0][i] = 1;
            map[SIZE-1][i] = 1;
        }

        // Внутренний лабиринт
        // Первый слой
        for (int i = 2; i <= 12; i++) {
            map[3][i] = 1;
            map[i][12] = 1;
        }

        // Второй слой
        for (int i = 2; i <= 12; i++) {
            map[11][i] = 1;
            map[i][2] = 1;
        }

        // ========== ДОБАВЛЯЕМ ОТВЕРСТИЯ (ПРОХОДЫ) ==========

        // Отверстие в клетках (3,4) и (3,5) - убираем стены
        map[3][4] = 0;  // проход
        map[3][5] = 0;  // проход

        // Дополнительные внутренние стены (создаем лабиринт)
        map[4][6] = 1; map[5][4] = 1;
        map[6][4] = 1; map[7][5] = 1;

        map[9][10] = 1; map[10][9] = 1; map[10][10] = 1;
        map[9][11] = 1; map[10][11] = 1;

        return map;
    }

    /**
     * Проверка возможности прохода через клетку
     */
    public static boolean isWalkable(int[][] map, int x, int y) {
        return x >= 0 && x < SIZE && y >= 0 && y < SIZE && map[x][y] == 0;
    }

    /**
     * Проверка возможности срезать угол (для диагонального движения)
     */
    public static boolean canCutCorner(int[][] map, int currentX, int currentY, int dx, int dy) {
        // Проверка, что обе соседние клетки (ортогональные) проходимы
        return isWalkable(map, currentX + dx, currentY) &&
                isWalkable(map, currentX, currentY + dy);
    }

    /**
     * Вычисление октильного расстояния (эвристика)
     */
    public static int octileDistance(int x1, int y1, int x2, int y2) {
        int dx = Math.abs(x1 - x2);
        int dy = Math.abs(y1 - y2);
        return ORTHOGONAL_COST * (dx + dy) + (DIAGONAL_COST - 2 * ORTHOGONAL_COST) * Math.min(dx, dy);
    }
}