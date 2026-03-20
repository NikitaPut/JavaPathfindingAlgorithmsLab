import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;

//——————————————————————————————————————————————————————————————————
// Swing визуализация алгоритмов поиска пути
//——————————————————————————————————————————————————————————————————
public class SwingMapVisualizer extends JPanel {
    private int[][] map;
    private List<Node> path;
    private int startX = 0, startY = 0;
    private int goalX = 14, goalY = 14;
    private int startX3 = 1, startY3 = 1;    // для карты 3
    private int goalX3 = 13, goalY3 = 13;    // для карты 3
    private int cellSize = 40;

    // Режимы редактирования
    private boolean startMode = false;
    private boolean goalMode = false;

    // Результаты алгоритмов
    private Map<String, AlgorithmResult> results = new LinkedHashMap<>();

    // Компоненты для статистики
    private JLabel pathLengthLabel;
    private JLabel pathCostLabel;
    private JLabel timeLabel;
    private JLabel visitedLabel;
    private JLabel generatedLabel;
    private JTextArea statsArea;
    private JTextArea pathCoordsArea;

    // Анимация - используем javax.swing.Timer
    private javax.swing.Timer animationTimer;
    private int currentStep = 0;
    private List<Node> animatedPath;

    public SwingMapVisualizer() {
        setPreferredSize(new Dimension(MapGenerator.SIZE * cellSize,
                MapGenerator.SIZE * cellSize));
        setBackground(Color.WHITE);

        // Загружаем карту по умолчанию
        loadMap(1);

        // Добавляем обработчик кликов
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                handleClick(e.getX(), e.getY());
            }
        });
    }

    /**
     * Обработка кликов для установки старта/цели
     */
    private void handleClick(int x, int y) {
        int row = y / cellSize;
        int col = x / cellSize;

        if (row >= 0 && row < MapGenerator.SIZE &&
                col >= 0 && col < MapGenerator.SIZE &&
                map[row][col] == 0) {

            if (startMode) {
                startX = row;
                startY = col;
                startMode = false;
                repaint();
                showTemporaryMessage("Старт установлен в (" + row + "," + col + ")");
            } else if (goalMode) {
                goalX = row;
                goalY = col;
                goalMode = false;
                repaint();
                showTemporaryMessage("Цель установлена в (" + row + "," + col + ")");
            }
        }
    }

    /**
     * Загрузка карты
     */
    public void loadMap(int mapNumber) {
        switch (mapNumber) {
            case 1:
                map = MapGenerator.getMap1();
                break;
            case 2:
                map = MapGenerator.getMap2();
                break;
            case 3:
                map = MapGenerator.getMap3();
                break;
        }
        path = null;
        startX = 0;
        startY = 0;
        goalX = 14;
        goalY = 14;
        repaint();

        // Очищаем статистику
        if (pathLengthLabel != null) {
            pathLengthLabel.setText("Длина пути: 0 шагов");
            pathCostLabel.setText("Стоимость пути: 0");
            timeLabel.setText("Время выполнения: 0 мс");
            visitedLabel.setText("Посещённые узлы: 0");
            generatedLabel.setText("Сгенерированные узлы: 0");
            if (statsArea != null) statsArea.setText("");
            if (pathCoordsArea != null) pathCoordsArea.setText("");
        }
    }

    /**
     * Отрисовка карты
     */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Set<String> pathSet = new HashSet<>();
        if (path != null) {
            for (Node node : path) {
                pathSet.add(node.getX() + "," + node.getY());
            }
        }

        for (int i = 0; i < MapGenerator.SIZE; i++) {
            for (int j = 0; j < MapGenerator.SIZE; j++) {
                int x = j * cellSize;
                int y = i * cellSize;

                // Заливка клетки
                if (map[i][j] == 1) {
                    g2d.setColor(new Color(44, 62, 80)); // Темно-серый - стена
                    g2d.fillRect(x, y, cellSize, cellSize);
                    g2d.setColor(new Color(52, 73, 94));
                    g2d.drawRect(x, y, cellSize, cellSize);
                } else if (i == startX && j == startY) {
                    // Градиент для старта
                    GradientPaint gradient = new GradientPaint(x, y, new Color(46, 204, 113),
                            x + cellSize, y + cellSize, new Color(39, 174, 96));
                    g2d.setPaint(gradient);
                    g2d.fillRect(x, y, cellSize, cellSize);
                    g2d.setColor(Color.WHITE);
                    g2d.setFont(new Font("Arial", Font.BOLD, 18));
                    g2d.drawString("S", x + cellSize/2 - 6, y + cellSize/2 + 6);
                } else if (i == goalX && j == goalY) {
                    // Градиент для цели
                    GradientPaint gradient = new GradientPaint(x, y, new Color(241, 196, 15),
                            x + cellSize, y + cellSize, new Color(243, 156, 18));
                    g2d.setPaint(gradient);
                    g2d.fillRect(x, y, cellSize, cellSize);
                    g2d.setColor(Color.WHITE);
                    g2d.setFont(new Font("Arial", Font.BOLD, 18));
                    g2d.drawString("G", x + cellSize/2 - 6, y + cellSize/2 + 6);
                } else if (pathSet.contains(i + "," + j)) {
                    // Градиент для пути
                    GradientPaint gradient = new GradientPaint(x, y, new Color(52, 152, 219),
                            x + cellSize, y + cellSize, new Color(41, 128, 185));
                    g2d.setPaint(gradient);
                    g2d.fillRect(x, y, cellSize, cellSize);
                    g2d.setColor(Color.WHITE);
                    g2d.fillOval(x + cellSize/2 - 4, y + cellSize/2 - 4, 8, 8);
                } else {
                    g2d.setColor(Color.WHITE);
                    g2d.fillRect(x, y, cellSize, cellSize);
                    g2d.setColor(new Color(236, 240, 241));
                    g2d.drawRect(x, y, cellSize, cellSize);
                }
            }
        }

        // Рисуем линии пути
        if (path != null && path.size() > 1) {
            g2d.setStroke(new BasicStroke(4, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2d.setColor(new Color(231, 76, 60));

            for (int i = 0; i < path.size() - 1; i++) {
                Node current = path.get(i);
                Node next = path.get(i + 1);
                int x1 = current.getY() * cellSize + cellSize/2;
                int y1 = current.getX() * cellSize + cellSize/2;
                int x2 = next.getY() * cellSize + cellSize/2;
                int y2 = next.getX() * cellSize + cellSize/2;
                g2d.drawLine(x1, y1, x2, y2);
            }
        }

        // Рисуем сетку
        g2d.setColor(new Color(189, 195, 199));
        g2d.setStroke(new BasicStroke(1));
        for (int i = 0; i <= MapGenerator.SIZE; i++) {
            g2d.drawLine(0, i * cellSize, MapGenerator.SIZE * cellSize, i * cellSize);
            g2d.drawLine(i * cellSize, 0, i * cellSize, MapGenerator.SIZE * cellSize);
        }
    }

    /**
     * Запуск A* алгоритма
     */
    public void runAStar() {
        showTemporaryMessage("Запуск алгоритма A*...");

        AStar aStar = new AStar(map, startX, startY, goalX, goalY);
        path = aStar.findPath();

        if (path != null) {
            AlgorithmResult result = new AlgorithmResult(
                    aStar.getPathLength(),
                    aStar.getPathCost(),
                    aStar.getExecutionTimeMs(),
                    aStar.getNodesVisited(),
                    aStar.getNodesGenerated(),
                    path
            );
            results.put("A*", result);
            updateStatistics(result);
            repaint();
            showTemporaryMessage("A* нашел путь! Длина: " + result.pathLength + " шагов");
        } else {
            showTemporaryMessage("A*: Путь не найден!");
        }
    }

    /**
     * Запуск Greedy алгоритма
     */
    public void runGreedy() {
        showTemporaryMessage("Запуск алгоритма Greedy BFS...");

        GreedyBestFirst greedy = new GreedyBestFirst(map, startX, startY, goalX, goalY);
        path = greedy.findPath();

        if (path != null) {
            AlgorithmResult result = new AlgorithmResult(
                    greedy.getPathLength(),
                    greedy.getPathCost(),
                    greedy.getExecutionTimeMs(),
                    greedy.getNodesVisited(),
                    greedy.getNodesGenerated(),
                    path
            );
            results.put("Greedy", result);
            updateStatistics(result);
            repaint();
            showTemporaryMessage("Greedy BFS нашел путь! Длина: " + result.pathLength + " шагов");
        } else {
            showTemporaryMessage("Greedy BFS: Путь не найден!");
        }
    }

    /**
     * Запуск алгоритма Дейкстры
     */
    public void runDijkstra() {
        showTemporaryMessage("Запуск алгоритма Дейкстры...");

        Dijkstra dijkstra = new Dijkstra(map, startX, startY, goalX, goalY);
        path = dijkstra.findPath();

        if (path != null) {
            AlgorithmResult result = new AlgorithmResult(
                    dijkstra.getPathLength(),
                    dijkstra.getPathCost(),
                    dijkstra.getExecutionTimeMs(),
                    dijkstra.getNodesVisited(),
                    dijkstra.getNodesGenerated(),
                    path
            );
            results.put("Dijkstra", result);
            updateStatistics(result);
            repaint();
            showTemporaryMessage("Дейкстра нашел путь! Длина: " + result.pathLength + " шагов");
        } else {
            showTemporaryMessage("Дейкстра: Путь не найден!");
        }
    }

    /**
     * Анимация найденного пути - исправленная версия
     */
    public void animatePath() {
        if (path == null || path.isEmpty()) {
            showTemporaryMessage("Сначала запустите алгоритм!");
            return;
        }

        if (animationTimer != null) {
            animationTimer.stop();
        }

        animatedPath = new ArrayList<>(path);
        currentStep = 0;

        // Явно указываем javax.swing.Timer
        animationTimer = new javax.swing.Timer(50, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (currentStep < animatedPath.size()) {
                    Node node = animatedPath.get(currentStep);
                    highlightNode(node);
                    currentStep++;
                } else {
                    animationTimer.stop();
                    repaint();
                    showTemporaryMessage("Анимация завершена!");
                }
            }
        });
        animationTimer.start();
    }

    /**
     * Подсветка узла во время анимации
     */
    private void highlightNode(Node node) {
        Graphics2D g2d = (Graphics2D) getGraphics();
        if (g2d != null) {
            int x = node.getY() * cellSize;
            int y = node.getX() * cellSize;

            g2d.setColor(new Color(231, 76, 60, 150));
            g2d.fillRect(x, y, cellSize, cellSize);

            // Восстанавливаем содержимое
            if (node.getX() == startX && node.getY() == startY) {
                g2d.setColor(Color.WHITE);
                g2d.setFont(new Font("Arial", Font.BOLD, 18));
                g2d.drawString("S", x + cellSize/2 - 6, y + cellSize/2 + 6);
            } else if (node.getX() == goalX && node.getY() == goalY) {
                g2d.setColor(Color.WHITE);
                g2d.drawString("G", x + cellSize/2 - 6, y + cellSize/2 + 6);
            } else {
                g2d.setColor(Color.WHITE);
                g2d.fillOval(x + cellSize/2 - 4, y + cellSize/2 - 4, 8, 8);
            }
        }
    }

    /**
     * Обновление статистики
     */
    private void updateStatistics(AlgorithmResult result) {
        if (pathLengthLabel != null) {
            pathLengthLabel.setText("Длина пути: " + result.pathLength + " шагов");
            pathCostLabel.setText("Стоимость пути: " + result.pathCost);
            timeLabel.setText("Время выполнения: " + String.format("%.3f", result.executionTime) + " мс");
            visitedLabel.setText("Посещённые узлы: " + result.nodesVisited);
            generatedLabel.setText("Сгенерированные узлы: " + result.nodesGenerated);
        }

        // Вывод координат пути
        if (pathCoordsArea != null) {
            StringBuilder sb = new StringBuilder();
            if (result.path != null) {
                sb.append("START");
                for (int i = 1; i < result.path.size(); i++) {
                    Node node = result.path.get(i);
                    sb.append(" → (").append(node.getX()).append(",").append(node.getY()).append(")");
                    if (i == result.path.size() - 1) sb.append("GOAL");
                    if (i % 8 == 0) sb.append("\n");
                }
            }
            pathCoordsArea.setText(sb.toString());
        }

        // Вывод статистики в текстовую область
        if (statsArea != null) {
            StringBuilder sb = new StringBuilder();
            for (Map.Entry<String, AlgorithmResult> entry : results.entrySet()) {
                sb.append("Длина: ").append(entry.getValue().pathLength).append(" шагов\n");
                sb.append("Стоимость: ").append(entry.getValue().pathCost).append("\n");
                sb.append("Время: ").append(String.format("%.3f", entry.getValue().executionTime)).append(" мс\n");
                sb.append("Узлов: ").append(entry.getValue().nodesVisited).append("/").append(entry.getValue().nodesGenerated).append("\n\n");
            }
            statsArea.setText(sb.toString());
        }
    }

    /**
     * Показ временного сообщения - исправленная версия без Timer
     */
    private void showTemporaryMessage(String message) {
        JFrame frame = (JFrame) SwingUtilities.getWindowAncestor(this);
        if (frame != null) {
            JOptionPane.showMessageDialog(frame, message, "Информация", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    /**
     * Сброс вида
     */
    public void reset() {
        path = null;
        repaint();
        if (pathLengthLabel != null) {
            pathLengthLabel.setText("Длина пути: 0 шагов");
            pathCostLabel.setText("Стоимость пути: 0");
            timeLabel.setText("Время выполнения: 0 мс");
            visitedLabel.setText("Посещённые узлы: 0");
            generatedLabel.setText("Сгенерированные узлы: 0");
            if (pathCoordsArea != null) pathCoordsArea.setText("");
        }
        showTemporaryMessage("Вид сброшен");
    }

    /**
     * Показ сравнения алгоритмов
     */
    public void showComparison() {
        if (results.isEmpty()) {
            showTemporaryMessage("Сначала запустите алгоритмы для сравнения!");
            return;
        }

        JDialog dialog = new JDialog((JFrame) SwingUtilities.getWindowAncestor(this),
                "Сравнение алгоритмов", true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(600, 400);
        dialog.setLocationRelativeTo(this);

        JTextArea comparisonArea = new JTextArea();
        comparisonArea.setEditable(false);
        comparisonArea.setFont(new Font("Monospaced", Font.PLAIN, 12));

        StringBuilder sb = new StringBuilder();
        sb.append("=".repeat(80)).append("\n");
        sb.append(String.format("%-20s | %-12s | %-12s | %-15s | %-12s | %-12s\n",
                "Алгоритм", "Длина пути", "Стоимость", "Время (мс)", "Посещено", "Сгенерировано"));
        sb.append("-".repeat(80)).append("\n");

        for (Map.Entry<String, AlgorithmResult> entry : results.entrySet()) {
            AlgorithmResult r = entry.getValue();
            sb.append(String.format("%-20s | %-12d | %-12d | %-15.3f | %-12d | %-12d\n",
                    entry.getKey(), r.pathLength, r.pathCost,
                    r.executionTime, r.nodesVisited, r.nodesGenerated));
        }
        sb.append("=".repeat(80)).append("\n");

        // Находим лучшие показатели
        String bestTime = "", bestMemory = "", bestPath = "";
        double minTime = Double.MAX_VALUE;
        int minGenerated = Integer.MAX_VALUE;
        int minCost = Integer.MAX_VALUE;

        for (Map.Entry<String, AlgorithmResult> entry : results.entrySet()) {
            AlgorithmResult r = entry.getValue();
            if (r.executionTime < minTime) {
                minTime = r.executionTime;
                bestTime = entry.getKey();
            }
            if (r.nodesGenerated < minGenerated) {
                minGenerated = r.nodesGenerated;
                bestMemory = entry.getKey();
            }
            if (r.pathCost < minCost) {
                minCost = r.pathCost;
                bestPath = entry.getKey();
            }
        }

        sb.append("\nАНАЛИЗ ЭФФЕКТИВНОСТИ:\n");
        sb.append("Самый быстрый: ").append(bestTime).append(" (").append(String.format("%.3f", minTime)).append(" мс)\n");
        sb.append("Самый экономичный по памяти: ").append(bestMemory).append(" (").append(minGenerated).append(" узлов)\n");
        sb.append("Оптимальный путь: ").append(bestPath).append(" (стоимость: ").append(minCost).append(")\n");

        comparisonArea.setText(sb.toString());

        JScrollPane scrollPane = new JScrollPane(comparisonArea);
        dialog.add(scrollPane, BorderLayout.CENTER);

        JButton closeBtn = new JButton("Закрыть");
        closeBtn.addActionListener(e -> dialog.dispose());
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(closeBtn);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }

    // Setters для компонентов
    public void setPathLengthLabel(JLabel label) { this.pathLengthLabel = label; }
    public void setPathCostLabel(JLabel label) { this.pathCostLabel = label; }
    public void setTimeLabel(JLabel label) { this.timeLabel = label; }
    public void setVisitedLabel(JLabel label) { this.visitedLabel = label; }
    public void setGeneratedLabel(JLabel label) { this.generatedLabel = label; }
    public void setStatsArea(JTextArea area) { this.statsArea = area; }
    public void setPathCoordsArea(JTextArea area) { this.pathCoordsArea = area; }

    public void setStartMode(boolean enabled) {
        startMode = enabled;
        goalMode = false;
        if (enabled) showTemporaryMessage("Кликните на карту, чтобы установить старт");
    }

    public void setGoalMode(boolean enabled) {
        goalMode = enabled;
        startMode = false;
        if (enabled) showTemporaryMessage("Кликните на карту, чтобы установить цель");
    }

    /**
     * Класс для хранения результатов
     */
    public static class AlgorithmResult {
        public int pathLength;
        public int pathCost;
        public double executionTime;
        public int nodesVisited;
        public int nodesGenerated;
        public List<Node> path;

        public AlgorithmResult(int pathLength, int pathCost, double executionTime,
                               int nodesVisited, int nodesGenerated, List<Node> path) {
            this.pathLength = pathLength;
            this.pathCost = pathCost;
            this.executionTime = executionTime;
            this.nodesVisited = nodesVisited;
            this.nodesGenerated = nodesGenerated;
            this.path = path;
        }
    }
}