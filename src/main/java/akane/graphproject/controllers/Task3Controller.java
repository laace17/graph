package akane.graphproject.controllers;

import akane.graphproject.GraphL;
import com.brunomnsilva.smartgraph.graph.Graph;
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

public class Task3Controller extends BaseGraphController {

    @FXML
    public TextField inputField;
    @FXML
    public Text info;
    @FXML
    public TextArea matrixField;
    public TextField inputFieldMatrix;
    int[][] matrix;
    GraphL graphL;
    @FXML
    private VBox graphContainer;
//    private SmartGraphPanel<String, String> graphView;

    @FXML
    public void initialize() {
        info.setText("5. Система предлагает пользователю задать граф матрицей смежности (или матрицей инцидентности или списками смежности) и затем показывает пользователю число компонент связности.\n\n6. Система предлагает пользователю граф, заданный матрицей смежности (или матрицей инцидентности или списками смежности). Пользователь вводит число компонет связности. Система проверяет правильность.");
        setNavBar(3);

        ToggleGroup group = new ToggleGroup();
        adjacencyMatrixButton.setToggleGroup(group);
        incidenceMatrixButton.setToggleGroup(group);
        adjacencyListButton.setToggleGroup(group);
        adjacencyMatrixButton.setSelected(true);
    }

    public void showGraph(ActionEvent event) {
        buttonAnimated((Node) event.getSource());

        String input = inputFieldMatrix.getText();
        if (validateInput(input)) {
            matrix = parseMatrix(input);
            Graph<String, String> graph = createGraph(matrix);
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
    }

    @FXML
    public void showAnswer(ActionEvent event) {
        buttonAnimated((Node) event.getSource());
        inputField.setStyle(".text-field-big");

        inputField.setText(String.valueOf((graphL.countConnectedComponentsForUnoriented())));
        showTextWithAnimation(inputField);
    }

    @FXML
    public void checkAnswer(ActionEvent event) {
        buttonAnimated((Node) event.getSource());
        inputField.setStyle(".text-field-big");
        try {
            String input = inputField.getText().trim();
            if (graphL.countConnectedComponentsForUnoriented() == Integer.parseInt(input)) {
                inputField.setStyle("-fx-control-inner-background: green;");
            } else {
                inputField.setStyle("-fx-control-inner-background: red;");
            }
        } catch (Exception e) {

        }
        showTextWithAnimation(inputField);
    }
}