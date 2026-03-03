package akane.graphproject.controllers;

import com.brunomnsilva.smartgraph.graph.Graph;
import com.brunomnsilva.smartgraph.graph.GraphEdgeList;
import com.brunomnsilva.smartgraph.graph.Vertex;
import com.brunomnsilva.smartgraph.graphview.SmartGraphPanel;
import com.brunomnsilva.smartgraph.graphview.SmartStylableNode;
import javafx.animation.*;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Random;

public abstract class BaseGraphController {

    public SmartGraphPanel<String, String> graphView;
    @FXML
    public RadioButton adjacencyMatrixButton;
    @FXML
    public RadioButton incidenceMatrixButton;
    @FXML
    public RadioButton adjacencyListButton;
    protected Graph<String, String> graph;
    @FXML
    protected VBox infoBox;
    @FXML
    protected ListView<Button> nav;
    @FXML
    private TextField inputField;
    private Stage mainStage;
    private Scene mainScene;
    private boolean isAnimatingButton = false;
    private boolean isAutoLayoutEnabled = false;
    private Animation currentAnimation;

    public static Graph<String, String> createGraph(int[][] matrix) {
        Graph<String, String> graph = new GraphEdgeList<>();
        int n = matrix.length;
        for (int i = 0; i < n; i++) {
            graph.insertVertex("V" + (i + 1));
        }
        // Если матрица неориентированная (симметричная), добавляем ребра только при j>i
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                int w = matrix[i][j];
                if (w != 0 && w != -1) {
                    // В случае неориентированного графа добавляем только одну сторону
                    if (matrix[j][i] == w && j < i) continue;
                    graph.insertEdge("V" + (i + 1), "V" + (j + 1), "E" + (i + 1) + "_" + (j + 1) + " (" + w + ")"
                    );
                }
            }
        }
        return graph;
    }

    public void setMainStage(Stage stage) {
        this.mainStage = stage;
    }

    public void setMainScene(Scene scene) {
        this.mainScene = scene;
    }

    protected void setNavBar(int taskNumber) {
        nav.getItems().clear();
        for (int i = 0; i <= 8; i++) {
            final int finalI = i;
            Button button = new Button();
            button.getStyleClass().add("button-nav");
            if (finalI == taskNumber) button.getStyleClass().add("selected");
            if (finalI == 1) {
                button.setText("Задача 1, 3");
            } else if (finalI == 2) {
                button.setText("Задача 2, 4");
            } else if (finalI == 3) {
                button.setText("Задача 5, 6");
            } else if (finalI == 4) {
                button.setText("Задача 7");
            } else if (finalI == 5) {
                button.setText("Задача 8");
            } else if (finalI == 6) {
                button.setText("Задача 9");
            } else if (finalI == 7) {
                button.setText("Задача 10, 11");
            } else if (finalI == 8) {
                button.setText("Задача 12");
            } else {
                button.setText("Задача " + i);
            }
            button.setOnAction(event -> {
                buttonAnimated((Node) event.getSource());
                openTaskSceneWithAnimation(finalI);
            });
            nav.getItems().add(button);
        }
        nav.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
        nav.getSelectionModel().clearSelection();
        nav.getSelectionModel().select(taskNumber);
        nav.getSelectionModel().selectedItemProperty().addListener((_, _, newValue) -> {
            if (newValue != nav.getItems().get(taskNumber)) {
                nav.getSelectionModel().clearSelection();
                nav.getSelectionModel().select(taskNumber);
            }
        });
    }

    private void openTaskSceneWithAnimation(int taskId) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/akane/graphproject/views/task" + taskId + "-view.fxml"));
            Parent taskRoot = loader.load();

            BaseGraphController controller = loader.getController();
            controller.setMainStage(mainStage);
            controller.setMainScene(mainScene);
            setMainStage(mainStage);
            setMainScene(mainScene);

            FadeTransition fadeOut = getFadeTransition(taskId, taskRoot);
            fadeOut.play();
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }
    }

    public <T> void copyResult(T result, ActionEvent event) {
        buttonAnimated((Node) event.getSource());
        if (result instanceof TextArea resultArea) {
            String text = resultArea.getText();

            Clipboard clipboard = Clipboard.getSystemClipboard();
            ClipboardContent content = new ClipboardContent();
            content.putString(text);
            clipboard.setContent(content);

        }
        if (result instanceof TextField resultField) {
            String text = resultField.getText();

            Clipboard clipboard = Clipboard.getSystemClipboard();
            ClipboardContent content = new ClipboardContent();
            content.putString(text);
            clipboard.setContent(content);

        }
    }

    public void goToMainMenu(ActionEvent event) {
        buttonAnimated((Node) event.getSource());
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/akane/graphproject/views/main-view.fxml"));
            Parent root = loader.load();

            FadeTransition fadeOut = getFadeTransition(mainScene, root);
            fadeOut.play();
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }
    }

    @NotNull
    public FadeTransition getFadeTransition(Scene scene, Parent root) {
        FadeTransition fadeOut = new FadeTransition(Duration.seconds(0.3), mainStage.getScene().getRoot());

        fadeOut.setFromValue(1.0);
        fadeOut.setToValue(0.0);

        fadeOut.setOnFinished(_ -> {
            scene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/akane/graphproject/css/styles.css")).toExternalForm());
            mainStage.setScene(scene);
            mainStage.setTitle("Булевы функции");
            root.setOpacity(0);

            FadeTransition fadeIn = new FadeTransition(Duration.seconds(0.3), mainStage.getScene().getRoot());

            fadeIn.setFromValue(0.0);
            fadeIn.setToValue(1.0);

            fadeIn.play();
        });

        return fadeOut;
    }

    public FadeTransition getFadeTransition(int taskId, Parent taskRoot) {
        Scene taskScene = new Scene(taskRoot);
        taskScene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/akane/graphproject/css/styles.css")).toExternalForm());

        FadeTransition fadeOut = new FadeTransition(Duration.seconds(0.3), mainStage.getScene().getRoot());
        fadeOut.setFromValue(1.0);
        fadeOut.setToValue(0.0);

        fadeOut.setOnFinished(_ -> {
            mainStage.setScene(taskScene);
            mainStage.setTitle("Задача " + taskId);
            taskRoot.setOpacity(0);

            FadeTransition fadeIn = new FadeTransition(Duration.seconds(0.3), taskRoot);
            fadeIn.setFromValue(0.0);
            fadeIn.setToValue(1.0);
            fadeIn.play();
        });

        return fadeOut;
    }

    protected <T> void fadeIn(T el) {
        if (el instanceof VBox box) {
            box.setVisible(true);
            FadeTransition fadeIn = new FadeTransition(Duration.seconds(0.3), box);
            fadeIn.setFromValue(0);
            fadeIn.setToValue(1);
            fadeIn.play();
        }
    }

    protected <T> void fadeOut(T el) {
        if (el instanceof VBox box) {
            FadeTransition fadeOut = new FadeTransition(Duration.seconds(0.3), box);
            fadeOut.setFromValue(1);
            fadeOut.setToValue(0);
            fadeOut.setOnFinished(_ -> box.setVisible(false));
            fadeOut.play();
        }
    }

    public void buttonAnimated(Node node) {
        if (isAnimatingButton) return;
        isAnimatingButton = true;

        ScaleTransition scaleTransition = new ScaleTransition(Duration.seconds(0.15), node);
        scaleTransition.setByX(0.07);
        scaleTransition.setByY(0.07);
        scaleTransition.setCycleCount(2);
        scaleTransition.setAutoReverse(true);
        scaleTransition.setOnFinished(_ -> isAnimatingButton = false);
        scaleTransition.play();
    }

    @FXML
    protected void showInfo(ActionEvent event) {
        buttonAnimated((Node) event.getSource());
        fadeIn(infoBox);
    }

    @FXML
    protected void hideInfo(ActionEvent event) {
        buttonAnimated((Node) event.getSource());
        fadeOut(infoBox);
    }

    public <T> void showTextWithAnimation(T text) {
        if (text instanceof TextArea textArea) {
            FadeTransition fadeIn = new FadeTransition(Duration.seconds(0.8), textArea);
            fadeIn.setFromValue(0.0);
            fadeIn.setToValue(1.0);
            fadeIn.play();
        }
        if (text instanceof TextField textField) {
            FadeTransition fadeIn = new FadeTransition(Duration.seconds(0.8), textField);
            fadeIn.setFromValue(0.0);
            fadeIn.setToValue(1.0);
            fadeIn.play();
        }
    }

    /*


















     */

    /**
     * Генерирует случайный связный неориентированный взвешенный граф (веса 1..9) с n вершинами и плотностью рёбер.
     * density = 0.0 → только остовное дерево, т.е. минимум рёбер (связный, но без лишних рёбер).
     * density = 1.0 → максимальное количество рёбер: все возможные между всеми парами (полный граф).
     * density = 0.5 → примерно половина возможных дополнительных рёбер будет добавлена.
     */
    protected int[][] generateRandomAdjMatrix(double density) {
        Random rnd = new Random();
        int n = rnd.nextInt(20) + 1;
        int[][] mat = new int[n][n];

        for (int i = 1; i < n; i++) {
            int j = rnd.nextInt(i);
            int w = rnd.nextInt(9) + 1;
            mat[i][j] = mat[j][i] = w;
        }

        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                if (mat[i][j] == 0 && rnd.nextDouble() < density) {
                    int w = rnd.nextInt(9) + 1;
                    mat[i][j] = mat[j][i] = w;
                }
            }
        }

        return mat;
    }

    /**
     * Генерирует случайную матрицу инцидентности для связного неориентированного взвешенного графа
     */
    protected int[][] generateRandomIncMatrix(double density) {
        int[][] adj = generateRandomAdjMatrix(density);
        int n = adj.length;

        List<int[]> edges = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                if (adj[i][j] > 0) {
                    int[] edge = new int[n];
                    edge[i] = adj[i][j];
                    edge[j] = adj[i][j];
                    edges.add(edge);
                }
            }
        }

        int[][] inc = new int[n][edges.size()];
        for (int j = 0; j < edges.size(); j++) {
            for (int i = 0; i < n; i++) {
                inc[i][j] = edges.get(j)[i];
            }
        }

        return inc;
    }

    /**
     * Генерирует случайный список смежности для связного неориентированного взвешенного графа
     */
    protected int[][] generateRandomAdjListMatrix(double density) {
        int[][] adj = generateRandomAdjMatrix(density);
        int n = adj.length;

        List<int[]> rows = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            List<Integer> neighbors = new ArrayList<>();
            for (int j = 0; j < n; j++) {
                if (adj[i][j] > 0) {
                    neighbors.add(j);         // индекс соседа
                    neighbors.add(adj[i][j]); // вес ребра
                }
            }
            // Преобразуем список в массив
            int[] row = neighbors.stream().mapToInt(Integer::intValue).toArray();
            rows.add(row);
        }

        // Преобразуем список строк в int[][]
        return rows.toArray(new int[0][]);
    }


    /**
     * Подсвечивает в graphView путь DFS, заданный списком 1‑based индексов вершин.
     */
    public void visualizePath(List<Integer> path) {
        if (graphView == null || path == null || path.isEmpty()) return;

        // Останавливаем текущую анимацию, если она ещё идёт
        if (currentAnimation != null && currentAnimation.getStatus() == Animation.Status.RUNNING) {
            currentAnimation.stop();
        }

        // Сброс стиля всех вершин
        for (Vertex<String> vertex : graph.vertices()) {
            String vertexId = vertex.element();
            SmartStylableNode uiVertex = graphView.getStylableVertex(vertexId);
            if (uiVertex != null) {
                uiVertex.setStyleClass("vertex");
            }
        }

        // Собираем последовательность пауз в один SequentialTransition
        SequentialTransition seq = new SequentialTransition();
        final int delayMillis = 700;

        for (int idx : path) {
            PauseTransition pause = new PauseTransition(Duration.millis(delayMillis));
            pause.setOnFinished(evt -> {
                String vertexId = "V" + (idx);
                SmartStylableNode uiVertex = graphView.getStylableVertex(vertexId);
                if (uiVertex != null) {
                    uiVertex.setStyleClass("myVertex");
                }
            });
            seq.getChildren().add(pause);
        }

        // Сохраняем и запускаем
        currentAnimation = seq;
        seq.play();
    }

    public int[][] parseMatrix(String input) {
        if (adjacencyMatrixButton.isSelected()) {
            return parseAdjacencyMatrix(input);
        } else if (incidenceMatrixButton.isSelected()) {
            return parseIncidenceMatrix(input);
        } else if (adjacencyListButton.isSelected()) {
            return parseAdjacencyList(input);
        } else {
            throw new IllegalStateException("Не выбран тип графа");
        }
    }

    public boolean validateInput(String input) {
        if (adjacencyMatrixButton.isSelected()) {
            return validateAdjacencyMatrix(input);
        } else if (incidenceMatrixButton.isSelected()) {
            return validateIncidenceMatrix(input);
        } else if (adjacencyListButton.isSelected()) {
            return validateAdjacencyList(input);
        }
        return false;
    }

    private boolean validateAdjacencyMatrix(String input) {
        String[] rows = input.trim().split("\\s*;\\s*");
        int size = rows.length;
        for (String row : rows) {
            String[] elements = row.trim().split("\\s+");
            if (elements.length != size) return false;
            for (String el : elements) {
                if (!el.matches("\\d+")) return false; // только неотрицательные веса
            }
        }
        return true;
    }

    private boolean validateIncidenceMatrix(String input) {
        String[] rows = input.trim().split("\\s*;\\s*");
        if (rows.length == 0) return false;

        int expectedCols = -1;
        for (String row : rows) {
            String[] elements = row.trim().split("\\s+");
            if (expectedCols == -1) {
                expectedCols = elements.length;
            } else if (elements.length != expectedCols) {
                return false;
            }
            for (String el : elements) {
                if (!el.matches("-?\\d+")) return false; // допускаем веса и -1
            }
        }
        return true;
    }

    private boolean validateAdjacencyList(String input) {
        String[] lines = input.trim().split("\\s*;\\s*");
        for (String line : lines) {
            if (!line.contains(":")) return false;
            String[] parts = line.split(":", 2);
            if (!parts[0].trim().matches("\\d+")) return false;

            String[] neighbors = parts[1].split(",");
            for (String neighbor : neighbors) {
                neighbor = neighbor.trim();
                if (!neighbor.isEmpty() && !neighbor.matches("\\d+(\\(\\d+\\))?")) {
                    return false;
                }
            }
        }
        return true;
    }

    private int[][] parseAdjacencyMatrix(String input) {
        String[] rows = input.trim().split("\\s*;\\s*");
        int n = rows.length;
        int[][] matrix = new int[n][n];
        for (int i = 0; i < n; i++) {
            String[] elements = rows[i].trim().split("\\s+");
            for (int j = 0; j < n; j++) {
                matrix[i][j] = Integer.parseInt(elements[j]);
            }
        }
        return matrix;
    }

    private int[][] parseIncidenceMatrix(String input) {
        String[] rows = input.trim().split("\\s*;\\s*");
        int vertexCount = rows.length;
        int edgeCount = rows[0].trim().split("\\s+").length;
        int[][] matrix = new int[vertexCount][edgeCount];
        for (int i = 0; i < vertexCount; i++) {
            String[] elements = rows[i].trim().split("\\s+");
            for (int j = 0; j < edgeCount; j++) {
                matrix[i][j] = Integer.parseInt(elements[j]);
            }
        }
        return matrix;
    }

    private int[][] parseAdjacencyList(String input) {
        String[] lines = input.trim().split("\\s*;\\s*");
        int n = lines.length;
        int[][] matrix = new int[n][n];

        for (String line : lines) {
            String[] parts = line.split(":");
            int from = Integer.parseInt(parts[0].trim());
            if (parts.length < 2 || parts[1].trim().isEmpty()) continue;

            String[] neighbors = parts[1].split(",");
            for (String neighbor : neighbors) {
                neighbor = neighbor.trim();
                if (neighbor.isEmpty()) continue;

                if (neighbor.matches("\\d+")) {
                    int to = Integer.parseInt(neighbor);
                    matrix[from][to] = 1; // если вес не указан — считаем за 1
                } else if (neighbor.matches("\\d+\\(\\d+\\)")) {
                    int to = Integer.parseInt(neighbor.replaceAll("\\(.*\\)", ""));
                    int weight = Integer.parseInt(neighbor.replaceAll(".*\\((\\d+)\\)", "$1"));
                    matrix[from][to] = weight;
                }
            }
        }
        return matrix;
    }

//    public int[][] getMatrix(String input) throws Exception {
//        input = input.replaceAll("\\s", "");
//        double size = Math.sqrt(input.length());
//        int[][] matrix = new int[(int) size][(int) size];
//        if (size % 1 == 0 && size > 0) {
//            int idx = 0;
//            for (int i = 0; i < Math.sqrt(input.length()); i++) {
//                for (int j = 0; j < Math.sqrt(input.length()); j++) {
//                    matrix[i][j] = input.charAt(idx++) - '0';
//                }
//            }
//            return matrix;
//        } else {
//            throw new Exception("WRONG SIZE OF MATRIX");
//        }
//    }

    @FXML
    public void graphViewSwitch(ActionEvent event) {
        buttonAnimated((Node) event.getSource());
        if (isAutoLayoutEnabled) {
            isAutoLayoutEnabled = false;
            graphView.setAutomaticLayout(false);
        } else {
            isAutoLayoutEnabled = true;
            graphView.setAutomaticLayout(true);
        }
    }

//
//    protected void initializeGraphVisualization(VBox container) {
//        container.getChildren().clear();
//        Graph<String, String> smartGraph = GraphAdapter.convertToSmartGraph(originalGraph);
//        graphView = new SmartGraphPanel<>(smartGraph, new SmartCircularSortedPlacementStrategy());
//
//        configureGraphView();
//        container.getChildren().add(graphView);
//        graphView.init();
//        graphView.update();
//    }
//
//    private void configureGraphView() {
//        graphView.setAutomaticLayout(true);
//        graphView.setVertexDoubleClickAction(vertex -> {
//            System.out.println("Выбрана вершина: " + vertex.getUnderlyingVertex().element());
//        });
//
//        graphView.setEdgeDoubleClickAction(edge -> {
//            System.out.println("Выбрано ребро: " + edge.getUnderlyingEdge().element());
//        });
//    }
//
//    protected void highlightElements(List<Integer> vertices, List<int[]> edges, String cssClass) {
//        // Подсветка вершин
//        if (vertices != null) {
//            vertices.forEach(v -> {
//                graphView.getStylableVertex("V" + v)
//                        .setStyleClass(cssClass);
//            });
//        }
//
//        // Подсветка рёбер
//        if (edges != null) {
//            edges.forEach(e -> {
//                String edgeId = "E" + e[0] + "-" + e[1] + "(" + originalGraph.getMatrix()[e[0] - 1][e[1] - 1] + ")";
//                graphView.getStylableEdge(edgeId)
//                        .setStyleClass(cssClass);
//            });
//        }
//
//        graphView.update();
//    }
//
//    protected void displayResults(TextArea outputArea, String... results) {
//        outputArea.clear();
//        Arrays.stream(results).forEach(result -> outputArea.appendText(result + "\n"));
//    }
}