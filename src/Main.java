import java.util.List;

//——————————————————————————————————————————————————————————————————
// Главный класс для тестирования алгоритмов поиска пути
//——————————————————————————————————————————————————————————————————
public class Main {

    public static void main(String[] args) {
        System.out.println("=" .repeat(60));
        System.out.println("Лабораторная работа №4.2");
        System.out.println("Поиск кратчайшего пути на двумерной карте");
        System.out.println("=" .repeat(60));

        // Начальная и целевая точки
        int startX = 0, startY = 0;
        int goalX = 14, goalY = 14;

        // Тестирование на трех картах
        testMap(MapGenerator.getMap1(), startX, startY, goalX, goalY, "Карта №1 (легкая)");
        testMap(MapGenerator.getMap2(), startX, startY, goalX, goalY, "Карта №2 (средняя)");
        testMap(MapGenerator.getMap3(), startX, startY, goalX, goalY, "Карта №3 (сложная)");
    }

    private static void testMap(int[][] map, int startX, int startY, int goalX, int goalY, String mapName) {
        System.out.println("\n" + "=" .repeat(50));
        System.out.println("Тестирование на " + mapName);
        System.out.println("=" .repeat(50));

        // Тестирование A*
        System.out.println("\n--- Алгоритм A* ---");
        AStar aStar = new AStar(map, startX, startY, goalX, goalY);
        List<Node> pathAStar = aStar.findPath();
        if (pathAStar != null) {
            System.out.println("Путь найден!");
            System.out.println("Длина пути (шагов): " + aStar.getPathLength());
            System.out.println("Стоимость пути: " + aStar.getPathCost());
            System.out.printf("Время выполнения: %.3f мс\n", aStar.getExecutionTimeMs());
            System.out.println("Посещённые узлы: " + aStar.getNodesVisited());
            System.out.println("Сгенерированные узлы: " + aStar.getNodesGenerated());
        } else {
            System.out.println("Путь не найден!");
        }

        // Тестирование Greedy Best-First Search
        System.out.println("\n--- Алгоритм Первый-Лучший (Greedy BFS) ---");
        GreedyBestFirst greedy = new GreedyBestFirst(map, startX, startY, goalX, goalY);
        List<Node> pathGreedy = greedy.findPath();
        if (pathGreedy != null) {
            System.out.println("Путь найден!");
            System.out.println("Длина пути (шагов): " + greedy.getPathLength());
            System.out.println("Стоимость пути: " + greedy.getPathCost());
            System.out.printf("Время выполнения: %.3f мс\n", greedy.getExecutionTimeMs());
            System.out.println("Посещённые узлы: " + greedy.getNodesVisited());
            System.out.println("Сгенерированные узлы: " + greedy.getNodesGenerated());
        } else {
            System.out.println("Путь не найден!");
        }

        // Тестирование Дейкстры
        System.out.println("\n--- Алгоритм Дейкстры ---");
        Dijkstra dijkstra = new Dijkstra(map, startX, startY, goalX, goalY);
        List<Node> pathDijkstra = dijkstra.findPath();
        if (pathDijkstra != null) {
            System.out.println("Путь найден!");
            System.out.println("Длина пути (шагов): " + dijkstra.getPathLength());
            System.out.println("Стоимость пути: " + dijkstra.getPathCost());
            System.out.printf("Время выполнения: %.3f мс\n", dijkstra.getExecutionTimeMs());
            System.out.println("Посещённые узлы: " + dijkstra.getNodesVisited());
            System.out.println("Сгенерированные узлы: " + dijkstra.getNodesGenerated());
        } else {
            System.out.println("Путь не найден!");
        }
    }
    // Запускаем Swing визуализацию

}