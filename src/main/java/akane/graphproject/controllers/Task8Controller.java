package akane.graphproject.controllers;

import akane.graphproject.GraphL;
import com.brunomnsilva.smartgraph.graphview.SmartGraphPanel;
import com.brunomnsilva.smartgraph.graphview.SmartStylableNode;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Shape;
import javafx.scene.text.Text;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class Task8Controller extends BaseGraphController {

    @FXML
    public TextField inputField;
    @FXML
    public Text info;
    @FXML
    public TextArea matrixField;
    int[][] matrix;
    GraphL graphL;
    @FXML
    private VBox graphContainer;
//    private SmartGraphPanel<String, String> graphView;

    @FXML
    public void initialize() {
        info.setText("12. Выбрать и реализовать алгоритм раскраски графа.");
        setNavBar(8);

        ToggleGroup group = new ToggleGroup();
        adjacencyMatrixButton.setToggleGroup(group);
        incidenceMatrixButton.setToggleGroup(group);
        adjacencyListButton.setToggleGroup(group);
        adjacencyMatrixButton.setSelected(true);
    }

    public void showGraph(ActionEvent event) {
        buttonAnimated((Node) event.getSource());

        double density = 0.3; // плотность рёбер, изменяйте для более связных графов

        if (adjacencyMatrixButton.isSelected()) matrix = generateRandomAdjMatrix(density);
        else if (incidenceMatrixButton.isSelected()) matrix = generateRandomIncMatrix(density);
        else if (adjacencyListButton.isSelected()) matrix = generateRandomAdjListMatrix(density);
        else matrix = generateRandomAdjListMatrix(density);

        System.out.println("Матрица смежности:");
        for (int[] row : matrix) {
            System.out.println(Arrays.toString(row));
        }

        graph = createGraph(matrix);
        graphL = new GraphL(graph);
        matrixField.setText(Arrays.deepToString(matrix));
        graphContainer.getChildren().clear();
        graphView = new SmartGraphPanel<>(graph);
        graphView.setAutomaticLayout(false);
        graphContainer.getChildren().add(graphView);
        graphView.setMinHeight(300);
        Platform.runLater(() -> {
            graphView.init();
            graphView.update();
        });
    }

    @FXML
    public void paint(ActionEvent event) {
        buttonAnimated((Node) event.getSource());

        if (matrix == null || graphView == null) {
            info.setText("Сначала визуализируйте граф.");
            return;
        }

        int n = matrix.length;
        int[] color = new int[n];
        Arrays.fill(color, -1);

        int[] degree = new int[n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) if (matrix[i][j] != 0) degree[i]++;
        }

        int[] satDeg = new int[n];
        @SuppressWarnings("unchecked")
        Set<Integer>[] neighborColors = new Set[n];
        for (int i = 0; i < n; i++) neighborColors[i] = new HashSet<>();

        // Начинаем с вершины с максимальной степенью
        int u0 = 0;
        for (int i = 1; i < n; i++) if (degree[i] > degree[u0]) u0 = i;
        color[u0] = 0;
        for (int v = 0; v < n; v++) {
            if (matrix[u0][v] != 0) {
                neighborColors[v].add(0);
                satDeg[v] = neighborColors[v].size();
            }
        }

        for (int k = 1; k < n; k++) {
            int u = -1;
            for (int i = 0; i < n; i++) {
                if (color[i] == -1) {
                    if (u == -1
                            || satDeg[i] > satDeg[u]
                            || (satDeg[i] == satDeg[u] && degree[i] > degree[u])) {
                        u = i;
                    }
                }
            }

            boolean[] used = new boolean[n];
            for (int v = 0; v < n; v++) {
                if (matrix[u][v] != 0 && color[v] != -1) {
                    used[color[v]] = true;
                }
            }

            int cr = 0;
            while (cr < n && used[cr]) cr++;
            color[u] = cr;

            for (int v = 0; v < n; v++) {
                if (matrix[u][v] != 0 && color[v] == -1) {
                    neighborColors[v].add(cr);
                    satDeg[v] = neighborColors[v].size();
                }
            }
        }

        int maxColor = Arrays.stream(color).max().orElse(0) + 1;

        System.out.println("Раскраска вершин: " + Arrays.toString(color));
        System.out.println("Количество цветов: " + maxColor);

        // Визуализация
        Platform.runLater(() -> {
            for (var vert : graph.vertices()) {
                String label = vert.element(); // ожидается "V1", "V2" и т.д.
                int idx = Integer.parseInt(label.substring(1)) - 1;
                int c = color[idx];

                // Цвет задаём по HSV, равномерно распределяя оттенки
                double hue = 360.0 * c / maxColor;
                Color fill = Color.hsb(hue, 0.8, 0.9);
                Color stroke = Color.BLACK;

                SmartStylableNode ui = graphView.getStylableVertex(label);
                if (ui == null) continue;

                Node shapeNode = findShapeNode((Node) ui);
                if (shapeNode instanceof Shape shape) {
                    shape.setFill(fill);
                    shape.setStroke(stroke);
                    shape.setStrokeWidth(1);
                }
            }
            graphView.update();
        });
    }

    /**
     * Рекурсивно ищет первый узел типа Shape в дереве потомков
     */
    private Node findShapeNode(Node node) {
        if (node instanceof Shape) return node;

        if (node instanceof Parent parent) {
            for (Node child : parent.getChildrenUnmodifiable()) {
                Node found = findShapeNode(child);
                if (found != null) return found;
            }
        }
        return null;
    }
}