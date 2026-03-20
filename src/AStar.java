import java.util.*;

//——————————————————————————————————————————————————————————————————
// Реализация алгоритма A*
//——————————————————————————————————————————————————————————————————
public class AStar {
    private int[][] map;
    private int startX, startY;
    private int goalX, goalY;
    private Node startNode;
    private Node goalNode;

    private int[][] bestG;           // Лучшая стоимость достижения клетки
    private boolean[][] closedList;  // Закрытый список (обработанные узлы)
    private PriorityQueue<Node> openList; // Открытый список (очередь с приоритетом)

    private int nodesVisited;        // Посещённые узлы
    private int nodesGenerated;      // Сгенерированные узлы
    private long executionTime;      // Время выполнения (наносекунды)

    public AStar(int[][] map, int startX, int startY, int goalX, int goalY) {
        this.map = map;
        this.startX = startX;
        this.startY = startY;
        this.goalX = goalX;
        this.goalY = goalY;

        bestG = new int[MapGenerator.SIZE][MapGenerator.SIZE];
        closedList = new boolean[MapGenerator.SIZE][MapGenerator.SIZE];
        openList = new PriorityQueue<>(Comparator.comparingInt(Node::getF));

        nodesVisited = 0;
        nodesGenerated = 0;
    }

    /**
     * Запуск алгоритма A*
     */
    public List<Node> findPath() {
        long startTime = System.nanoTime();

        // Инициализация
        for (int i = 0; i < MapGenerator.SIZE; i++) {
            Arrays.fill(bestG[i], Integer.MAX_VALUE);
            Arrays.fill(closedList[i], false);
        }

        // Создание стартового узла
        int startH = MapGenerator.octileDistance(startX, startY, goalX, goalY);
        startNode = new Node(startX, startY, null, 0, startH, 4);
        openList.add(startNode);
        bestG[startX][startY] = 0;
        nodesGenerated = 1;

        while (!openList.isEmpty()) {
            Node current = openList.poll();

            // Пропускаем, если уже обработан
            if (closedList[current.getX()][current.getY()]) {
                continue;
            }

            closedList[current.getX()][current.getY()] = true;
            nodesVisited++;

            // Проверка достижения цели
            if (current.getX() == goalX && current.getY() == goalY) {
                goalNode = current;
                executionTime = System.nanoTime() - startTime;
                return reconstructPath(current);
            }

            // Обработка соседей
            for (int i = 0; i < MapGenerator.ACTIONS.length; i++) {
                if (i == 4) continue; // Пропуск центра

                int dx = MapGenerator.ACTIONS[i][0];
                int dy = MapGenerator.ACTIONS[i][1];
                int newX = current.getX() + dx;
                int newY = current.getY() + dy;

                // Проверка проходимости клетки
                if (!MapGenerator.isWalkable(map, newX, newY)) continue;

                // Проверка среза угла для диагонального движения
                if (dx != 0 && dy != 0) {
                    if (!MapGenerator.canCutCorner(map, current.getX(), current.getY(), dx, dy)) {
                        continue;
                    }
                }

                // Вычисление новой стоимости
                int newG = current.getG() + (dx != 0 && dy != 0 ?
                        MapGenerator.DIAGONAL_COST : MapGenerator.ORTHOGONAL_COST);
                int newH = MapGenerator.octileDistance(newX, newY, goalX, goalY);

                // Проверка, найден ли лучший путь
                if (newG < bestG[newX][newY]) {
                    bestG[newX][newY] = newG;
                    Node neighbor = new Node(newX, newY, current, newG, newH, i);

                    // Проверка на уникальность для подсчета сгенерированных узлов
                    boolean exists = false;
                    for (Node node : openList) {
                        if (node.getX() == newX && node.getY() == newY) {
                            exists = true;
                            if (newG < node.getG()) {
                                node.setG(newG);
                                node.setParent(current);
                            }
                            break;
                        }
                    }

                    if (!exists && !closedList[newX][newY]) {
                        openList.add(neighbor);
                        nodesGenerated++;
                    }
                }
            }
        }

        executionTime = System.nanoTime() - startTime;
        return null; // Путь не найден
    }

    /**
     * Восстановление пути от цели к старту
     */
    private List<Node> reconstructPath(Node node) {
        List<Node> path = new ArrayList<>();
        while (node != null) {
            path.add(0, node);
            node = node.getParent();
        }
        return path;
    }

    /**
     * Вычисление длины пути (количество шагов)
     */
    public int getPathLength() {
        if (goalNode == null) return -1;
        List<Node> path = reconstructPath(goalNode);
        return path.size() - 1;
    }

    /**
     * Вычисление стоимости пути
     */
    public int getPathCost() {
        if (goalNode == null) return -1;
        return goalNode.getG();
    }

    public int getNodesVisited() { return nodesVisited; }
    public int getNodesGenerated() { return nodesGenerated; }
    public double getExecutionTimeMs() { return executionTime / 1_000_000.0; }

    /**
     * Вывод карты с результатами
     */
    public void printMapWithPath() {
        List<Node> path = reconstructPath(goalNode);
        Set<String> pathSet = new HashSet<>();
        for (Node node : path) {
            pathSet.add(node.getX() + "," + node.getY());
        }

        System.out.println("Карта с найденным путем (A*):");
        System.out.print("   ");
        for (int j = 0; j < MapGenerator.SIZE; j++) {
            System.out.printf("%4d", j);
        }
        System.out.println();

        for (int i = 0; i < MapGenerator.SIZE; i++) {
            System.out.printf("%2d ", i);
            for (int j = 0; j < MapGenerator.SIZE; j++) {
                if (map[i][j] == 1) {
                    System.out.print(" ####");
                } else if (i == startX && j == startY) {
                    System.out.print(" СТАР");
                } else if (i == goalX && j == goalY) {
                    System.out.print(" ЦЕЛь");
                } else if (pathSet.contains(i + "," + j)) {
                    System.out.printf("  %2d", bestG[i][j]);
                } else if (bestG[i][j] != Integer.MAX_VALUE) {
                    System.out.printf("  %2d", bestG[i][j]);
                } else {
                    System.out.print("  --");
                }
            }
            System.out.println();
        }
        System.out.println();
    }
}