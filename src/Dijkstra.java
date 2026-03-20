import java.util.*;

//——————————————————————————————————————————————————————————————————
// Реализация алгоритма Дейкстры
//——————————————————————————————————————————————————————————————————
public class Dijkstra {
    private int[][] map;
    private int startX, startY;
    private int goalX, goalY;
    private Node startNode;
    private Node goalNode;

    private int[][] bestG;
    private boolean[][] closedList;
    private PriorityQueue<Node> openList;

    private int nodesVisited;
    private int nodesGenerated;
    private long executionTime;

    public Dijkstra(int[][] map, int startX, int startY, int goalX, int goalY) {
        this.map = map;
        this.startX = startX;
        this.startY = startY;
        this.goalX = goalX;
        this.goalY = goalY;

        bestG = new int[MapGenerator.SIZE][MapGenerator.SIZE];
        closedList = new boolean[MapGenerator.SIZE][MapGenerator.SIZE];
        openList = new PriorityQueue<>(Comparator.comparingInt(Node::getG));

        nodesVisited = 0;
        nodesGenerated = 0;
    }

    /**
     * Запуск алгоритма Дейкстры
     */
    public List<Node> findPath() {
        long startTime = System.nanoTime();

        // Инициализация
        for (int i = 0; i < MapGenerator.SIZE; i++) {
            Arrays.fill(bestG[i], Integer.MAX_VALUE);
            Arrays.fill(closedList[i], false);
        }

        // Создание стартового узла
        startNode = new Node(startX, startY, null, 0, 0, 4);
        openList.add(startNode);
        bestG[startX][startY] = 0;
        nodesGenerated = 1;

        while (!openList.isEmpty()) {
            Node current = openList.poll();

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
                if (i == 4) continue;

                int dx = MapGenerator.ACTIONS[i][0];
                int dy = MapGenerator.ACTIONS[i][1];
                int newX = current.getX() + dx;
                int newY = current.getY() + dy;

                if (!MapGenerator.isWalkable(map, newX, newY) || closedList[newX][newY]) {
                    continue;
                }

                // Проверка среза угла
                if (dx != 0 && dy != 0) {
                    if (!MapGenerator.canCutCorner(map, current.getX(), current.getY(), dx, dy)) {
                        continue;
                    }
                }

                int newG = current.getG() + (dx != 0 && dy != 0 ?
                        MapGenerator.DIAGONAL_COST : MapGenerator.ORTHOGONAL_COST);

                if (newG < bestG[newX][newY]) {
                    bestG[newX][newY] = newG;
                    Node neighbor = new Node(newX, newY, current, newG, 0, i);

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

                    if (!exists) {
                        openList.add(neighbor);
                        nodesGenerated++;
                    }
                }
            }
        }

        executionTime = System.nanoTime() - startTime;
        return null;
    }

    private List<Node> reconstructPath(Node node) {
        List<Node> path = new ArrayList<>();
        while (node != null) {
            path.add(0, node);
            node = node.getParent();
        }
        return path;
    }

    public int getPathLength() {
        if (goalNode == null) return -1;
        List<Node> path = reconstructPath(goalNode);
        return path.size() - 1;
    }

    public int getPathCost() {
        if (goalNode == null) return -1;
        return goalNode.getG();
    }

    public int getNodesVisited() { return nodesVisited; }
    public int getNodesGenerated() { return nodesGenerated; }
    public double getExecutionTimeMs() { return executionTime / 1_000_000.0; }
}