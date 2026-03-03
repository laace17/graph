package akane.graphproject.controllers;

import javafx.animation.FadeTransition;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.RowConstraints;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MainController extends BaseGraphController {

    @FXML
    private final List<Button> taskButtons = new ArrayList<>();
    public Text info;
    @FXML
    private GridPane buttonsList;
    private Stage mainStage;
    private Scene mainScene;

    public MainController() {
        super();
    }

    @FXML
    private void initialize() {
        for (int i = 0; i <= 8; i++) {
            taskButtons.add(getButton(i));
            int finalI = i;
            taskButtons.get(i).setOnAction(event -> {
                buttonAnimated((Node) event.getSource());
                openTaskSceneWithAnimation(finalI);
            });
        }
        info.setText("Команда Black Hawks:\nTeam leader: Курбатов Кирилл\nDevelopers: Голыгин Илья, Осипов Михаил.");

        updateGrid();
    }

    @NotNull
    private Button getButton(int i) {
        Button button;
        if (i == 1) {
            button = new Button("Задача 1, 3");
        } else if (i == 2) {
            button = new Button("Задача 2, 4");
        } else if (i == 3) {
            button = new Button("Задача 5, 6");
        } else if (i == 4) {
            button = new Button("Задача 7");
        } else if (i == 5) {
            button = new Button("Задача 8");
        } else if (i == 6) {
            button = new Button("Задача 9");
        } else if (i == 7) {
            button = new Button("Задача 10, 11");
        } else if (i == 8) {
            button = new Button("Задача 12");
        } else {
            button = new Button("Задача " + i);
        }

        button.getStyleClass().add("button-task");
        button.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        button.setMinSize(95, 40);

        button.widthProperty().addListener((_, _, _) -> updateFontSize(button));
        button.heightProperty().addListener((_, _, _) -> updateFontSize(button));

        return button;
    }

    private void updateFontSize(Button button) {
        double width = button.getWidth();
        double height = button.getHeight();
        double fontSize = Math.min(width, height) / 8 < 16 ? 16 : Math.min(width, height) / 8;
        button.setStyle("-fx-font-size: " + fontSize + "px;");
    }

    private void updateGrid() {
        buttonsList.getChildren().clear();
        buttonsList.getColumnConstraints().clear();
        buttonsList.getRowConstraints().clear();

        int columns = 3;
        int rows = (int) Math.ceil((float) taskButtons.size() / columns);

        ColumnConstraints cc = new ColumnConstraints();
        cc.setPercentWidth(100.0 / columns);
        buttonsList.getColumnConstraints().setAll(Collections.nCopies(columns, cc));

        RowConstraints rc = new RowConstraints();
        rc.setPercentHeight(100.0 / rows);
        buttonsList.getRowConstraints().setAll(Collections.nCopies(rows, rc));

        for (int index = 0; index < taskButtons.size(); index++) {
            int col = index % columns, row = index / columns;
            buttonsList.add(taskButtons.get(index), col, row);
        }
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

    public void setStage(Stage stage) {
        this.mainStage = stage;
    }

    public Scene getScene() {
        return this.mainScene;
    }

    public void setScene(Scene scene) {
        this.mainScene = scene;
    }
}
