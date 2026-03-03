package akane.graphproject.controllers;

import akane.graphproject.GraphL;
import com.brunomnsilva.smartgraph.graph.Graph;
import com.brunomnsilva.smartgraph.graphview.SmartGraphPanel;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;

import java.util.List;

public class Task1Controller extends BaseGraphController {

    @FXML
    public TextField inputField;
    @FXML
    public Text info;
    @FXML
    private VBox graphContainer;
//    private SmartGraphPanel<String, String> graphView;

    @FXML
    public void initialize() {
        info.setText("1. Система предлагает пользователю задать граф матрицей смежности (или матрицей инцидентности или списками смежности) и затем показывает пользователю обход графа по алгоритму обхода в глубину.\n\n3. Система предлагает пользователю задать граф матрицей смежности (или матрицей инцидентности или списками смежности) и затем показывает пользователю обход графа по алгоритму обхода в ширину.");
        setNavBar(1);

        ToggleGroup group = new ToggleGroup();
        adjacencyMatrixButton.setToggleGroup(group);
        incidenceMatrixButton.setToggleGroup(group);
        adjacencyListButton.setToggleGroup(group);
        adjacencyMatrixButton.setSelected(true);
    }

    public void showGraph(ActionEvent event) {
        buttonAnimated((Node) event.getSource());

        String input = inputField.getText();
        if (validateInput(input)) {
            int[][] matrix = parseMatrix(input);
            Graph<String, String> graph = createGraph(matrix);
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
    }

    @FXML
    public void calculateDFS(ActionEvent event) {
        buttonAnimated((Node) event.getSource());

        String input = inputField.getText();
        if (!validateInput(input)) return;

        int[][] matrix = parseMatrix(input);
        graph = createGraph(matrix);
        GraphL g = new GraphL(graph);
        List<Integer> dfsPath = g.dfs(0);

        visualizePath(dfsPath);
    }

    @FXML
    public void calculateBFS(ActionEvent event) {
        buttonAnimated((Node) event.getSource());

        String input = inputField.getText();
        if (!validateInput(input)) return;

        int[][] matrix = parseMatrix(input);
        graph = createGraph(matrix);
        GraphL g = new GraphL(graph);
        List<Integer> bfsPath = g.bfs(0);

        visualizePath(bfsPath);
    }
}