package akane.graphproject.controllers;

import akane.graphproject.GraphL;
import com.brunomnsilva.smartgraph.graphview.SmartGraphPanel;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;

import java.util.Arrays;
import java.util.List;

public class Task2Controller extends BaseGraphController {

    @FXML
    public TextField inputField;
    @FXML
    public Text info;
    @FXML
    public TextArea matrixField;
    int[][] matrix;
    @FXML
    private VBox graphContainer;
//    private SmartGraphPanel<String, String> graphView;

    @FXML
    public void initialize() {
        info.setText("2. Система предлагает пользователю граф, заданный матрицей смежности (или матрицей инцидентности или списками смежности). Пользователь вводит обход графа по алгоритму обхода в глубину. Система проверяет правильность.\n\n4. Система предлагает пользователю граф, заданный матрицей смежности (или матрицей инцидентности или списками смежности). Пользователь вводит обход графа по алгоритму обхода в ширину. Система проверяет правильность.");
        setNavBar(2);

        ToggleGroup group = new ToggleGroup();
        adjacencyMatrixButton.setToggleGroup(group);
        incidenceMatrixButton.setToggleGroup(group);
        adjacencyListButton.setToggleGroup(group);
        adjacencyMatrixButton.setSelected(true);
    }

    public void showGraph(ActionEvent event) {
        buttonAnimated((Node) event.getSource());
        inputField.setStyle(".text-field-big");

        if (adjacencyMatrixButton.isSelected()) matrix = generateRandomAdjMatrix(0.3);
        else if (incidenceMatrixButton.isSelected()) matrix = generateRandomIncMatrix(0.3);
        else if (adjacencyListButton.isSelected()) matrix = generateRandomAdjListMatrix(0.3);
        else matrix = generateRandomAdjListMatrix(0.3);

        graph = createGraph(matrix);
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
    public void checkDFS(ActionEvent event) {
        buttonAnimated((Node) event.getSource());
        inputField.setStyle(".text-field-big");

        try {
            String input = inputField.getText().trim();
            GraphL g = new GraphL(graph);
            List<Integer> dfsPath = g.dfs(1);
            String s = dfsPath.toString();
            s = s.replaceAll(",", "").trim();
            s = s.replaceAll("\\[", "").trim();
            s = s.replaceAll("]", "").trim();
            if (input.equals(s)) {
                inputField.setStyle("-fx-control-inner-background: green;");
                visualizePath(dfsPath);
            } else inputField.setStyle("-fx-control-inner-background: red;");
        } catch (Exception e) {
            inputField.setStyle("-fx-control-inner-background: red;");
        }
    }

    @FXML
    public void checkBFS(ActionEvent event) {
        buttonAnimated((Node) event.getSource());
        inputField.setStyle(".text-field-big");

        try {
            String input = inputField.getText().trim();
            GraphL g = new GraphL(graph);
            List<Integer> bfsPath = g.bfs(1);
            String s = bfsPath.toString();
            s = s.replaceAll(",", "").trim();
            s = s.replaceAll("\\[", "").trim();
            s = s.replaceAll("]", "").trim();
            if (input.equals(s)) {
                inputField.setStyle("-fx-control-inner-background: green;");
                visualizePath(bfsPath);
            } else inputField.setStyle("-fx-control-inner-background: red;");
        } catch (Exception e) {
            inputField.setStyle("-fx-control-inner-background: red;");
        }
    }

    @FXML
    public void checkAnswer(ActionEvent event) {
        buttonAnimated((Node) event.getSource());
        inputField.setStyle(".text-field-big");

        GraphL g = new GraphL(graph);
        String dfsPath = g.dfs(1).toString();
        String bfsPath = g.bfs(1).toString();
        dfsPath = dfsPath.replaceAll(",", "").trim();
        dfsPath = dfsPath.replaceAll("\\[", "").trim();
        dfsPath = dfsPath.replaceAll("]", "").trim();
        bfsPath = bfsPath.replaceAll(",", "").trim();
        bfsPath = bfsPath.replaceAll("\\[", "").trim();
        bfsPath = bfsPath.replaceAll("]", "").trim();
        inputField.setText("DFS: " + dfsPath + ", BFS: " + bfsPath);
    }
}