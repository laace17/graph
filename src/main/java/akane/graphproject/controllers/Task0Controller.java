package akane.graphproject.controllers;

import akane.graphproject.GraphL;
import com.brunomnsilva.smartgraph.graph.Graph;
import com.brunomnsilva.smartgraph.graphview.SmartGraphPanel;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;

import java.util.List;
import java.util.stream.Collectors;

public class Task0Controller extends BaseGraphController {

    @FXML
    public RadioButton adjacencyMatrixButton;
    @FXML
    public RadioButton incidenceMatrixButton;
    @FXML
    public RadioButton adjacencyListButton;

    @FXML
    public TextField inputField;        // для пользовательского ввода
    @FXML
    public TextArea matrixField;        // показывает матрицу
    @FXML
    public TextArea analysisField;      // вывод свойств графа
    @FXML
    public Text info;
    @FXML
    public VBox graphContainer;

    public GraphL graphL;
    public SmartGraphPanel<String, String> graphView;
    public int[][] matrix;

    @FXML
    public void initialize() {
        info.setText("0. Ввод графа (матр.смежности/инцидентности/списков) → визуализация → вывод степени вершин, числа компонент связности, эйлеровости и двудольности.");
        setNavBar(0);

        ToggleGroup group = new ToggleGroup();
        adjacencyMatrixButton.setToggleGroup(group);
        incidenceMatrixButton.setToggleGroup(group);
        adjacencyListButton.setToggleGroup(group);
        adjacencyMatrixButton.setSelected(true);
    }

    @FXML
    public void showGraph(ActionEvent event) {
        buttonAnimated((Node) event.getSource());

        if (!inputField.getText().trim().isEmpty()) {
            matrix = parseMatrix(inputField.getText());
        } else {
            double density = 0.3;
            if (adjacencyMatrixButton.isSelected()) matrix = generateRandomAdjMatrix(density);
            else if (incidenceMatrixButton.isSelected()) matrix = generateRandomIncMatrix(density);
            else matrix = generateRandomAdjListMatrix(density);
        }

        matrixField.setText(toPrettyString(matrix));
        Graph<String, String> graph = createGraph(matrix);
        graphL = new GraphL(graph);

        graphContainer.getChildren().clear();
        graphView = new SmartGraphPanel<>(graph);
        graphView.setAutomaticLayout(false);
        graphContainer.getChildren().add(graphView);
        graphView.setMinHeight(300);

        List<String> degrees = graphL.degreeOfVertex();
        int components = graphL.countConnectedComponents();
        String eulerian = graphL.checkEulerian();
        String bipartite = graphL.isBipartite();

        String result = degrees.stream().collect(Collectors.joining("\n"))
                + "\n\nЧисло компонент связности: " + components
                + "\nЭйлеровость: " + eulerian
                + "\nДвудольность: " + bipartite;

        analysisField.setText(result);

        Platform.runLater(() -> {
            graphView.init();
            graphView.update();
        });
    }

    private String toPrettyString(int[][] m) {
        StringBuilder sb = new StringBuilder();
        for (int[] row : m) {
            sb.append("[")
                    .append(
                            java.util.Arrays.stream(row)
                                    .mapToObj(Integer::toString)
                                    .collect(Collectors.joining(", "))
                    )
                    .append("]\n");
        }
        return sb.toString();
    }
}