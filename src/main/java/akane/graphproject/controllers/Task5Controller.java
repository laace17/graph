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

public class Task5Controller extends BaseGraphController {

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
        info.setText("8. Реализация алгоритма нахождения кратчайших путей от заданной вершины до остальных вершин графа.");
        setNavBar(5);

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
    public void buildPaths(ActionEvent event) {
        buttonAnimated((Node) event.getSource());

        if (graphL == null) {
            info.setText("Сначала визуализируйте граф.");
            return;
        }

        String text = inputField.getText().trim();
        if (!text.matches("\\d+")) {
            info.setText("Введите номер стартовой вершины (число).");
            return;
        }

        int start = Integer.parseInt(text) - 1;
        if (start < 0 || start >= matrix.length) {
            info.setText("Номер вершины должен быть от 1 до " + matrix.length);
            return;
        }

        List<String> paths = graphL.dijkstraPaths(start);
        matrixField.clear();
        paths.forEach(line -> matrixField.appendText(line + "\n"));

        List<Integer> order = graphL.dijkstraOrder(start);
        visualizePath(order);
    }

}