package controller;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;

import javafx.scene.layout.Pane;
import javafx.stage.Stage;

public class ControllerInicial implements Initializable {

  @FXML
  private ImageView backgroundPrincipal;

  @FXML
  private ImageView botaoIniciar;

  @FXML
  private TextField campoDeTextoIP;

  @FXML
  private TextField campoDeTextoIntervalo;

  @FXML
  private AnchorPane panePrincipal;

  private static ControllerInicial controllerInicial;

  private long intervaloEntreRequisicoes;
  private String ipServidor;

  private ControllerInicial() {

  }

  public static ControllerInicial getControllerInicial() {
    if (controllerInicial == null) {
      controllerInicial = new ControllerInicial();
    }
    return controllerInicial;
  }

  @Override
  public void initialize(URL arg0, ResourceBundle rb) {
    botaoIniciar.setOnMouseEntered(e -> botaoIniciar.setStyle(
        "-fx-effect: dropshadow(three-pass-box, rgba(0, 0, 0, 0.2), 10, 0, 0, 2); " +
            "-fx-cursor: hand;"));
    aplicarEstilosPersonalizados();

  }

  public long getIntervaloEntreRequisicoes() {
    return intervaloEntreRequisicoes;
  }

  public String getIpServidor() {
    return ipServidor;
  }

  public boolean verificarCamposDeTexto() {
    String intervalo = campoDeTextoIntervalo.getText().trim();
    String ip = campoDeTextoIP.getText().trim();

    if (intervalo.isEmpty()) {
      System.out.println("Por favor, insira o intervalo.");
      return false;
    }

    if (ip.isEmpty()) {
      System.out.println("Por favor, insira o IP do servidor.");
      return false;
    }

    ipServidor = ip;
    try {
      intervaloEntreRequisicoes = Long.parseLong(intervalo);
    } catch (Exception e) {
      System.out.println("Valor invalido");
      return false;
    }

    return true;
  }

  private void aplicarEstilosPersonalizados() {
    String textFieldStyle = "-fx-background-color: rgba(255, 255, 255, 0.3);" +
        "-fx-background-radius: 10px;" +
        "-fx-border-radius: 10px;" +
        "-fx-padding: 10px;" +
        "-fx-font-size: 14px;";

    campoDeTextoIP.setStyle(textFieldStyle);
    campoDeTextoIntervalo.setStyle(textFieldStyle);

    adicionarEfeitosHover(campoDeTextoIP);
    adicionarEfeitosHover(campoDeTextoIntervalo);
  }

  private void adicionarEfeitosHover(TextField textField) {
    String baseStyle = textField.getStyle();
    textField.setOnMouseEntered(e -> textField.setStyle(
        baseStyle +
            "-fx-background-color: rgba(255, 255, 255, 0.5);"));

    textField.setOnMouseExited(e -> textField.setStyle(baseStyle));
  }

  @FXML
  void trocarParaTelaPrincipal(MouseEvent event) {
    if (!verificarCamposDeTexto()) {
      return;
    }

    try {
      Stage stage = (Stage) botaoIniciar.getScene().getWindow();
      Scene scene = new Scene(createContentTelaPrincipal());
      scene.setFill(null);
      stage.setScene(scene);
    } catch (Exception e) {
      System.out.println("Erro ao carregar a proxima tela: " + e.getMessage());
    }
  }

  private Parent createContentTelaPrincipal() throws Exception {
    FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/view_principal_udp.fxml"));
    loader.setController(ControllerPrincipal.getControllerPrincipal());
    Pane root = loader.load();
    return root;
  }

}
