package akane.graphproject.controllers;

import akane.graphproject.GraphL;
import com.brunomnsilva.smartgraph.graph.Graph;
import com.brunomnsilva.smartgraph.graphview.SmartGraphPanel;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class Task7Controller extends BaseGraphController {

    @FXML
    public TextField inputField;
    @FXML
    public Text info;
    @FXML
    public TextArea matrixField;
    public TextField inputFieldMatrix;
    public TextArea resultLabel;
    public TextField inputFieldPrufer;
    int[][] matrix;
    GraphL graphL;
    @FXML
    private VBox graphContainer;
//    private SmartGraphPanel<String, String> graphView;

    @FXML
    public void initialize() {
        info.setText("10. Реализовать алгоритм кодирования Прюфера.\n\n11. Реализовать алгоритм декодирования Прюфера.");
        setNavBar(7);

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
    public void code(ActionEvent event) {
        buttonAnimated((Node) event.getSource());
        try {
            List<Integer> code = graphL.encodePrufer();
            resultLabel.setText("Код Прюфера: " + code);
        } catch (IllegalStateException ex) {
            showAlert("Ошибка кодирования", ex.getMessage());
        }
    }

    @FXML
    public void decode(ActionEvent event) {
        buttonAnimated((Node) event.getSource());
        try {
            List<Integer> prufer = parsePruferCode(inputFieldPrufer.getText());
            int[][] decoded = graphL.decodePrufer(prufer, false);
            StringBuilder sb = new StringBuilder("Восстановленная матрица:\n");
            for (int[] row : decoded) {
                sb.append(Arrays.toString(row)).append("\n");
            }
            resultLabel.setText(sb.toString());
        } catch (IllegalArgumentException ex) {
            showAlert("Некорректный ввод", ex.getMessage());
        }
    }

    // Парсит строку вида "2,1,4,3" или "2 1 4 3" в List<Integer>
    private List<Integer> parsePruferCode(String text) {
        if (text == null || text.trim().isEmpty()) {
            throw new IllegalArgumentException("Введите код Прюфера через запятую или пробел.");
        }
        try {
            return Arrays.stream(text.trim().split("[,\\s]+"))
                    .map(Integer::parseInt)
                    .collect(Collectors.toList());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Каждый элемент должен быть целым числом.");
        }
    }

    private void showAlert(String title, String message) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setTitle(title);
        a.setHeaderText(null);
        a.setContentText(message);
        a.showAndWait();
    }
}