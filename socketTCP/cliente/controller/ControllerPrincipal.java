package controller;

import java.net.URL;
import java.time.LocalDateTime;
import java.util.ResourceBundle;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.OverrunStyle;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.transform.Rotate;
import model.ClienteTCP;
import model.Relogio;

public class ControllerPrincipal implements Initializable {

  @FXML
  private ImageView backgroundPrincipal;

  @FXML
  private AnchorPane panePrincipal;

  @FXML
  private ImageView ponteiroHoras;

  @FXML
  private ImageView ponteiroMinutos;

  @FXML
  private ImageView ponteiroSegundos;

  @FXML
  private Label textoAno;

  @FXML
  private Label textoDia;

  @FXML
  private Label textoDiaDaSemana;

  @FXML
  private Label textoMes;

  private static ControllerPrincipal controllerPrincipal;
  private final int CENTRO_DE_ROTACAO = 418;
  private final int TAMANHO_APP = 720;
  private Rotate rotacaoHora;
  private Rotate rotacaoMinuto;
  private Rotate rotacaoSegundo;
  private ClienteTCP clienteTCP;

  private ControllerPrincipal() {

  }

  public static ControllerPrincipal getControllerPrincipal() {
    if (controllerPrincipal == null) {
      controllerPrincipal = new ControllerPrincipal();
    }
    return controllerPrincipal;
  }

  @Override
  public void initialize(URL arg0, ResourceBundle rb) {
    rotacaoHora = new Rotate(0, TAMANHO_APP / 2 - ponteiroHoras.getLayoutX(),
        CENTRO_DE_ROTACAO - ponteiroHoras.getLayoutY());
    ponteiroHoras.getTransforms().add(rotacaoHora);
    rotacaoMinuto = new Rotate(0, TAMANHO_APP / 2 - ponteiroMinutos.getLayoutX(),
        CENTRO_DE_ROTACAO - ponteiroMinutos.getLayoutY());
    ponteiroMinutos.getTransforms().add(rotacaoMinuto);
    rotacaoSegundo = new Rotate(0, TAMANHO_APP / 2 - ponteiroSegundos.getLayoutX(),
        CENTRO_DE_ROTACAO - ponteiroSegundos.getLayoutY());
    ponteiroSegundos.getTransforms().add(rotacaoSegundo);

    carregarEAplicarFonte();

    clienteTCP = new ClienteTCP();
    clienteTCP.setDaemon(true);
    clienteTCP.start();

    Relogio.getInstancia().start();

    panePrincipal.getChildren().removeAll(textoDia, textoMes, textoAno);

    HBox dataContainer = new HBox(5);
    dataContainer.setAlignment(Pos.CENTER);

    dataContainer.getChildren().addAll(textoDia, textoMes, textoAno);

    textoDia.setPrefWidth(30);
    textoMes.setPrefWidth(40);
    textoAno.setPrefWidth(50);

    textoDia.setAlignment(Pos.CENTER);
    textoMes.setAlignment(Pos.CENTER);
    textoAno.setAlignment(Pos.CENTER);

    double centerX = TAMANHO_APP / 2 - dataContainer.getPrefWidth() / 2;
    dataContainer.setLayoutX(centerX);
    dataContainer.setLayoutY(textoDia.getLayoutY());

    panePrincipal.getChildren().add(dataContainer);

    AnchorPane.setLeftAnchor(dataContainer, (TAMANHO_APP - 120) / 2.0);

    textoDiaDaSemana.setPrefWidth(300);
    textoDiaDaSemana.setAlignment(Pos.CENTER);
    textoDiaDaSemana.setTextOverrun(OverrunStyle.CLIP);

    double centerDiaSemanaX = TAMANHO_APP / 2 - 150;
    textoDiaDaSemana.setLayoutX(centerDiaSemanaX);
  }

  private void carregarEAplicarFonte() {
    try {
      String fontPathRegular = getClass().getResource("/fonts/Quattrocento-Regular.ttf").toExternalForm();
      String fontPathBold = getClass().getResource("/fonts/Quattrocento-Bold.ttf").toExternalForm();

      textoDia.setStyle("-fx-font-family: 'Quattrocento'; -fx-font-size: 18px;");
      textoMes.setStyle("-fx-font-family: 'Quattrocento'; -fx-font-size: 18px;");
      textoAno.setStyle("-fx-font-family: 'Quattrocento'; -fx-font-size: 18px;");
      textoDiaDaSemana.setStyle("-fx-font-family: 'Quattrocento'; -fx-font-weight: bold; -fx-font-size: 48px;");

      javafx.scene.text.Font.loadFont(fontPathRegular, 18);
      javafx.scene.text.Font.loadFont(fontPathBold, 48);
    } catch (Exception e) {
      System.err.println("Erro ao carregar a fonte: " + e.getMessage());
    }
  }

  public void exibirHorarioNosPonteiros(LocalDateTime tempoAtual) {
    Platform.runLater(() -> {
      int hora = tempoAtual.getHour();
      int minuto = tempoAtual.getMinute();
      int segundo = tempoAtual.getSecond();

      rotacaoHora.setAngle(30 * hora + 0.5 * minuto);
      rotacaoMinuto.setAngle(6 * minuto + 0.1 * segundo);
      rotacaoSegundo.setAngle(6 * segundo);

      if (hora >= 18 || hora < 6) {
        backgroundPrincipal.setImage(new Image("/img/night cropped.jpg"));
      } else {
        backgroundPrincipal.setImage(new Image("/img/morning cropped.jpg"));
      }
    });
  }

  public void exibirData(LocalDateTime tempoAtual) {
    Platform.runLater(() -> {
      textoDia.setText(String.format("%02d", tempoAtual.getDayOfMonth()));
      textoMes.setText(tempoAtual.getMonth().toString().substring(0, 3));
      textoAno.setText(Integer.toString(tempoAtual.getYear()));
      textoDiaDaSemana.setText(tempoAtual.getDayOfWeek().toString());
    });
  }
}