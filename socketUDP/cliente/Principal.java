import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import controller.ControllerInicial;
import controller.ControllerPrincipal;

public class Principal extends Application {

  private Pane createContent() throws Exception {
    FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/view_inicial_udp.fxml"));
    loader.setController(ControllerInicial.getControllerInicial());
    Pane root = loader.load();
    return root;
  }

  @Override
  public void start(Stage primaryStage) throws Exception {
    Scene scene = new Scene(createContent());

    primaryStage.initStyle(StageStyle.UNDECORATED);
    primaryStage.setScene(scene);
    primaryStage.setResizable(false);
    primaryStage.show();
  }

  public static void main(String[] args) {
    launch(args);
  }
}
