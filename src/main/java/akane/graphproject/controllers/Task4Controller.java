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

import java.util.List;

public class Task4Controller extends BaseGraphController {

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
        info.setText("7. Выбрать и реализовать алгоритм построения минимального остовного дерева.");
        setNavBar(4);

        ToggleGroup group = new ToggleGroup();
        adjacencyMatrixButton.setToggleGroup(group);
        incidenceMatrixButton.setToggleGroup(group);
        adjacencyListButton.setToggleGroup(group);
        adjacencyMatrixButton.setSelected(true);
    }

    public void showGraph(ActionEvent event) {
        buttonAnimated((Node) event.getSource());

        if (adjacencyMatrixButton.isSelected()) matrix = generateRandomAdjMatrix(0.3);
        else if (incidenceMatrixButton.isSelected()) matrix = generateRandomIncMatrix(0.3);
        else if (adjacencyListButton.isSelected()) matrix = generateRandomAdjListMatrix(0.3);
        else matrix = generateRandomAdjListMatrix(0.3);

        graph = createGraph(matrix);
        graphL = new GraphL(graph);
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

    public void buildMST(ActionEvent event) {
        buttonAnimated((Node) event.getSource());

        List<String[]> mstEdges = graphL.primMST();

        graphContainer.getChildren().clear();

        // Создаём пустую матрицу (все нули) для создания графа без рёбер
        int size = matrix.length;
        int[][] emptyMatrix = new int[size][size]; // все нули по умолчанию

        graph = createGraph(emptyMatrix); // создаёт только вершины, без рёбер

        // Добавляем только рёбра MST вручную
        for (String[] edge : mstEdges) {
            String from = edge[0];
            String to = edge[1];
            String weight = edge[2];
            String edgeLabel = from + "-" + to + ":" + weight;
            graph.insertEdge(from, to, edgeLabel);
        }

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