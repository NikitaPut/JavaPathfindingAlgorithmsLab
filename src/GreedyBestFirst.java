import java.util.*;

//——————————————————————————————————————————————————————————————————
// Реализация жадного алгоритма "Первый-лучший" (Greedy Best-First Search)
//——————————————————————————————————————————————————————————————————
public class GreedyBestFirst {
    private int[][] map;
    private int startX, startY;
    private int goalX, goalY;
    private Node startNode;
    private Node goalNode;

    private int[][] bestH;           // Хранит эвристические значения
    private boolean[][] closedList;
    private PriorityQueue<Node> openList;

    private int nodesVisited;
    private int nodesGenerated;
    private long executionTime;

    public GreedyBestFirst(int[][] map, int startX, int startY, int goalX, int goalY) {
        this.map = map;
        this.startX = startX;
        this.startY = startY;
        this.goalX = goalX;
        this.goalY = goalY;

        bestH = new int[MapGenerator.SIZE][MapGenerator.SIZE];
        closedList = new boolean[MapGenerator.SIZE][MapGenerator.SIZE];
        openList = new PriorityQueue<>(Comparator.comparingInt(Node::getHeuristic));

        nodesVisited = 0;
        nodesGenerated = 0;
    }

    /**
     * Запуск алгоритма Greedy Best-First Search
     */
    public List<Node> findPath() {
        long startTime = System.nanoTime();

        // Инициализация
        for (int i = 0; i < MapGenerator.SIZE; i++) {
            Arrays.fill(bestH[i], Integer.MAX_VALUE);
            Arrays.fill(closedList[i], false);
        }

        // Создание стартового узла
        int startH = MapGenerator.octileDistance(startX, startY, goalX, goalY);
        startNode = new Node(startX, startY, null, 0, startH, 4);
        openList.add(startNode);
        bestH[startX][startY] = startH;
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

                int newH = MapGenerator.octileDistance(newX, newY, goalX, goalY);

                // Проверка на наличие в открытом списке
                boolean exists = false;
                for (Node node : openList) {
                    if (node.getX() == newX && node.getY() == newY) {
                        exists = true;
                        if (newH < node.getH()) {
                            node.setH(newH);
                            node.setParent(current);
                        }
                        break;
                    }
                }

                if (!exists) {
                    Node neighbor = new Node(newX, newY, current, 0, newH, i);
                    openList.add(neighbor);
                    nodesGenerated++;
                    bestH[newX][newY] = newH;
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
        List<Node> path = reconstructPath(goalNode);
        int cost = 0;
        for (int i = 0; i < path.size() - 1; i++) {
            Node current = path.get(i);
            Node next = path.get(i + 1);
            int dx = Math.abs(next.getX() - current.getX());
            int dy = Math.abs(next.getY() - current.getY());
            if (dx == 1 && dy == 1) {
                cost += MapGenerator.DIAGONAL_COST;
            } else {
                cost += MapGenerator.ORTHOGONAL_COST;
            }
        }
        return cost;
    }

    public int getNodesVisited() { return nodesVisited; }
    public int getNodesGenerated() { return nodesGenerated; }
    public double getExecutionTimeMs() { return executionTime / 1_000_000.0; }
}