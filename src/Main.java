import javax.swing.*;
import java.awt.*;
import java.util.List;

//——————————————————————————————————————————————————————————————————
// Главный класс для тестирования алгоритмов поиска пути
//——————————————————————————————————————————————————————————————————
public class Main {

    public static void main(String[] args) {
        // Устанавливаем Look and Feel для лучшего внешнего вида Swing
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        // ========== КОНСОЛЬНЫЙ ВЫВОД ==========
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
        testMap(MapGenerator.getMap3(), 1, 1, 13, 13, "Карта №3 (сложная) - старт(1,1) финиш(13,13)");
        System.out.println("\n" + "=" .repeat(60));
        System.out.println("Консольное тестирование завершено!");
        System.out.println("=" .repeat(60));

        // ========== ЗАПУСК SWING ВИЗУАЛИЗАЦИИ ==========
        System.out.println("\nЗапуск графической визуализации...");
        System.out.println("Закройте окно визуализации для завершения программы.");

        // Запускаем Swing в отдельном потоке
        SwingUtilities.invokeLater(() -> {
            createAndShowGUI();
        });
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

    /**
     * Создание и показ Swing окна визуализации
     */
    private static void createAndShowGUI() {
        JFrame frame = new JFrame("Pathfinding Visualizer - A*, Greedy BFS, Dijkstra");
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); // Закрытие окна не завершает программу
        frame.setLayout(new BorderLayout());

        // Создаем визуализатор карты
        SwingMapVisualizer visualizer = new SwingMapVisualizer();

        // Создаем панель управления
        JPanel controlPanel = createControlPanel(visualizer);

        // Создаем панель статистики
        JPanel statsPanel = createStatsPanel(visualizer);

        // Создаем панель информации
        JPanel infoPanel = createInfoPanel();

        frame.add(controlPanel, BorderLayout.NORTH);
        frame.add(visualizer, BorderLayout.CENTER);
        frame.add(statsPanel, BorderLayout.EAST);
        frame.add(infoPanel, BorderLayout.SOUTH);

        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);

        System.out.println("Графическое окно открыто. Можете взаимодействовать с визуализацией.");
    }

    private static JPanel createControlPanel(SwingMapVisualizer visualizer) {
        JPanel panel = new JPanel();
        panel.setBackground(new Color(52, 73, 94));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        // Заголовок
        JLabel title = new JLabel("PATHFINDING VISUALIZER");
        title.setFont(new Font("Arial", Font.BOLD, 18));
        title.setForeground(Color.WHITE);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 8;
        panel.add(title, gbc);

        // Разделитель
        JSeparator separator = new JSeparator();
        separator.setForeground(Color.GRAY);
        gbc.gridy = 1;
        panel.add(separator, gbc);

        // Выбор карты
        JLabel mapLabel = new JLabel("Карта:");
        mapLabel.setForeground(Color.WHITE);
        mapLabel.setFont(new Font("Arial", Font.BOLD, 12));
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 1;
        panel.add(mapLabel, gbc);

        JComboBox<String> mapSelector = new JComboBox<>(new String[]{
                "Легкая (Карта 1)",
                "Средняя (Карта 2)",
                "Сложная (Карта 3)"
        });
        mapSelector.setBackground(Color.WHITE);
        mapSelector.addActionListener(e -> {
            int index = mapSelector.getSelectedIndex() + 1;
            visualizer.loadMap(index);
        });
        gbc.gridx = 1;
        panel.add(mapSelector, gbc);

        // Выбор алгоритма
        JLabel algoLabel = new JLabel("Алгоритм:");
        algoLabel.setForeground(Color.WHITE);
        algoLabel.setFont(new Font("Arial", Font.BOLD, 12));
        gbc.gridx = 2;
        panel.add(algoLabel, gbc);

        JComboBox<String> algoSelector = new JComboBox<>(new String[]{
                "A* (A-Star)",
                "Greedy Best-First Search",
                "Алгоритм Дейкстры"
        });
        algoSelector.setBackground(Color.WHITE);
        gbc.gridx = 3;
        panel.add(algoSelector, gbc);

        // Кнопка запуска
        JButton runBtn = createStyledButton("ЗАПУСТИТЬ", new Color(46, 204, 113));
        runBtn.setForeground(Color.BLACK);

        runBtn.addActionListener(e -> {
            String algo = (String) algoSelector.getSelectedItem();
            switch (algo) {
                case "A* (A-Star)":
                    visualizer.runAStar();
                    break;
                case "Greedy Best-First Search":
                    visualizer.runGreedy();
                    break;
                case "Алгоритм Дейкстры":
                    visualizer.runDijkstra();
                    break;
            }
        });
        gbc.gridx = 4;
        panel.add(runBtn, gbc);

        // Кнопка анимации
        JButton animateBtn = createStyledButton("АНИМИРОВАТЬ", new Color(155, 89, 182));
        animateBtn.addActionListener(e -> visualizer.animatePath());
        gbc.gridx = 5;
        panel.add(animateBtn, gbc);
        animateBtn.setForeground(Color.BLACK);

        // Кнопка сброса
        JButton resetBtn = createStyledButton("СБРОСИТЬ", new Color(149, 165, 166));
        resetBtn.addActionListener(e -> visualizer.reset());
        gbc.gridx = 6;
        panel.add(resetBtn, gbc);
        resetBtn.setForeground(Color.BLACK);

        // Кнопка сравнения
        JButton compareBtn = createStyledButton("СРАВНИТЬ", new Color(230, 126, 34));
        compareBtn.addActionListener(e -> visualizer.showComparison());
        gbc.gridx = 7;
        panel.add(compareBtn, gbc);
        compareBtn.setForeground(Color.BLACK);

        return panel;
    }

    private static JPanel createStatsPanel(SwingMapVisualizer visualizer) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setPreferredSize(new Dimension(320, 0));
        panel.setBackground(new Color(44, 62, 80));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Заголовок
        JLabel title = new JLabel("СТАТИСТИКА");
        title.setFont(new Font("Arial", Font.BOLD, 16));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(title);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));

        // Карточки со статистикой
        JLabel pathLengthLabel = createStatCard("Длина пути", "0 шагов");
        JLabel pathCostLabel = createStatCard("Стоимость пути", "0");
        JLabel timeLabel = createStatCard("Время выполнения", "0 мс");
        JLabel visitedLabel = createStatCard("Посещённые узлы", "0");
        JLabel generatedLabel = createStatCard("Сгенерированные узлы", "0");

        visualizer.setPathLengthLabel(pathLengthLabel);
        visualizer.setPathCostLabel(pathCostLabel);
        visualizer.setTimeLabel(timeLabel);
        visualizer.setVisitedLabel(visitedLabel);
        visualizer.setGeneratedLabel(generatedLabel);

        panel.add(pathLengthLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 8)));
        panel.add(pathCostLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 8)));
        panel.add(timeLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 8)));
        panel.add(visitedLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 8)));
        panel.add(generatedLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));

        // Координаты пути
        JLabel coordsTitle = new JLabel("КООРДИНАТЫ ПУТИ");
        coordsTitle.setFont(new Font("Arial", Font.BOLD, 12));
        coordsTitle.setForeground(Color.WHITE);
        coordsTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(coordsTitle);
        panel.add(Box.createRigidArea(new Dimension(0, 5)));

        JTextArea pathCoordsArea = new JTextArea(5, 25);
        pathCoordsArea.setEditable(false);
        pathCoordsArea.setBackground(new Color(52, 73, 94));
        pathCoordsArea.setForeground(Color.WHITE);
        pathCoordsArea.setFont(new Font("Monospaced", Font.PLAIN, 11));
        pathCoordsArea.setBorder(BorderFactory.createLineBorder(new Color(100, 100, 100)));
        JScrollPane coordsScroll = new JScrollPane(pathCoordsArea);
        coordsScroll.setPreferredSize(new Dimension(290, 100));
        visualizer.setPathCoordsArea(pathCoordsArea);
        panel.add(coordsScroll);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));

        // История запусков
        JLabel historyTitle = new JLabel("ИСТОРИЯ ЗАПУСКОВ");
        historyTitle.setFont(new Font("Arial", Font.BOLD, 12));
        historyTitle.setForeground(Color.WHITE);
        historyTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(historyTitle);
        panel.add(Box.createRigidArea(new Dimension(0, 5)));

        JTextArea statsArea = new JTextArea(10, 25);
        statsArea.setEditable(false);
        statsArea.setBackground(new Color(52, 73, 94));
        statsArea.setForeground(Color.WHITE);
        statsArea.setFont(new Font("Monospaced", Font.PLAIN, 11));
        statsArea.setBorder(BorderFactory.createLineBorder(new Color(100, 100, 100)));
        JScrollPane statsScroll = new JScrollPane(statsArea);
        statsScroll.setPreferredSize(new Dimension(290, 150));
        visualizer.setStatsArea(statsArea);
        panel.add(statsScroll);

        // Кнопки редактирования
        panel.add(Box.createRigidArea(new Dimension(0, 15)));

        JButton setStartBtn = createSmallButton("Установить старт", new Color(46, 204, 113));
        setStartBtn.addActionListener(e -> visualizer.setStartMode(true));
        setStartBtn.setForeground(Color.BLACK);


        JButton setGoalBtn = createSmallButton("Установить цель", new Color(241, 196, 15));
        setGoalBtn.addActionListener(e -> visualizer.setGoalMode(true));
        setGoalBtn.setForeground(Color.BLACK);

        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setOpaque(false);
        buttonPanel.add(setStartBtn);
        buttonPanel.add(setGoalBtn);
        panel.add(buttonPanel);

        return panel;
    }

    private static JPanel createInfoPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(new Color(52, 73, 94));
        panel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        JLabel infoLabel = new JLabel("Подсказка: Используйте кнопки 'Установить старт/цель' и кликайте на карту для изменения позиций");
        infoLabel.setFont(new Font("Arial", Font.PLAIN, 11));
        infoLabel.setForeground(Color.GRAY);
        panel.add(infoLabel);

        return panel;
    }

    private static JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                button.setBackground(bgColor.brighter());
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                button.setBackground(bgColor);
            }
        });

        return button;
    }

    private static JButton createSmallButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 10));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    private static JLabel createStatCard(String label, String value) {
        JLabel card = new JLabel(label + ": " + value);
        card.setBackground(new Color(52, 73, 94));
        card.setForeground(Color.WHITE);
        card.setFont(new Font("Arial", Font.PLAIN, 12));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(100, 100, 100)),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        card.setOpaque(true);
        return card;
    }
}