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

public class Task6Controller extends BaseGraphController {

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
        info.setText("9. Построение матрицы кратчайших путей.");
        setNavBar(6);

        ToggleGroup group = new ToggleGroup();
        adjacencyMatrixButton.setToggleGroup(group);
        incidenceMatrixButton.setToggleGroup(group);
        adjacencyListButton.setToggleGroup(group);
        adjacencyMatrixButton.setSelected(true);
    }

    public void showGraph(ActionEvent event) {
        buttonAnimated((Node) event.getSource());

        if (adjacencyMatrixButton.isSelected()) matrix = generateRandomAdjMatrix(0.3);
        else if (incidenceMatrixButton.isSelected()) matrix = generateRandomIncMatrix(0.30);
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

        // Получаем матрицу кратчайших путей
        int[][] dist = graphL.getFloydWarshallMatrix();

        // Форматируем в удобный текст
        StringBuilder sb = new StringBuilder();
        int n = dist.length;
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                if (dist[i][j] >= 1_000_000_000) {
                    sb.append("∞");
                } else {
                    sb.append(dist[i][j]);
                }
                if (j < n - 1) sb.append("\t");
            }
            sb.append("\n");
        }

        matrixField.setText(sb.toString());
    }
}