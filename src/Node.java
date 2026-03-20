import java.util.*;

//——————————————————————————————————————————————————————————————————
// Класс, представляющий узел (клетку) на карте
//——————————————————————————————————————————————————————————————————
public class Node implements Comparable<Node> {
    private int x, y;           // Координаты узла
    private Node parent;        // Указатель на родителя для восстановления пути
    private int g;              // Стоимость пути от старта (точная функция)
    private int h;              // Эвристическая оценка до цели
    private int action;         // Действие, с помощью которого пришли

    public Node(int x, int y) {
        this.x = x;
        this.y = y;
        this.parent = null;
        this.g = 0;
        this.h = 0;
        this.action = 4; // центр (действие 4 - остаться на месте)
    }

    public Node(int x, int y, Node parent, int g, int h, int action) {
        this.x = x;
        this.y = y;
        this.parent = parent;
        this.g = g;
        this.h = h;
        this.action = action;
    }

    public int getX() { return x; }
    public int getY() { return y; }
    public Node getParent() { return parent; }
    public int getG() { return g; }
    public int getH() { return h; }
    public int getAction() { return action; }

    public void setG(int g) { this.g = g; }
    public void setH(int h) { this.h = h; }
    public void setParent(Node parent) { this.parent = parent; }

    // Для A*: f = g + h
    public int getF() { return g + h; }

    // Для Greedy: используется только h
    public int getHeuristic() { return h; }

    @Override
    public int compareTo(Node other) {
        return Integer.compare(this.getF(), other.getF());
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Node node = (Node) obj;
        return x == node.x && y == node.y;
    }

    @Override
    public int hashCode() {
        return Objects.hash(x, y);
    }
}