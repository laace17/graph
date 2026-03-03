package akane.graphproject;

import akane.graphproject.controllers.MainController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

import java.util.Objects;

public class MainApplication extends Application {

    public static void main(String[] args) {
        System.out.println("Launching Application");
        launch(args);
    }

    @Override
    public void init() throws Exception {
        System.out.println("Application inits");
        super.init();
    }

    @Override
    public void start(Stage stage) throws Exception {

        System.out.println("Application starts");

        System.out.println("main-view.fxml: " + getClass().getResource("/akane/graphproject/views/main-view.fxml"));
        System.out.println("styles.css: " + getClass().getResource("/akane/graphproject/css/styles.css"));
        System.out.println("icon.png: " + getClass().getResource("/akane/graphproject/images/icon.png"));


        FXMLLoader loader = new FXMLLoader(getClass().getResource("/akane/graphproject/views/main-view.fxml"));
        Parent root = loader.load();
        Scene scene = new Scene(root);

        scene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/akane/graphproject/css/styles.css")).toExternalForm());

        stage.setScene(scene);
        stage.setTitle("Graph");
        Image icon = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/akane/graphproject/images/icon.png")));
        stage.getIcons().add(icon);
        stage.setWidth(1600);
        stage.setHeight(900);
        stage.centerOnScreen();
        stage.toFront();
        stage.setMaximized(true);
        stage.show();

        MainController controller = loader.getController();
        controller.setStage(stage);
        controller.setScene(scene);
    }

    @Override
    public void stop() throws Exception {
        System.out.println("Application stops");
        super.stop();
    }
}