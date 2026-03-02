package model;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.net.SocketException;

import controller.ControllerInicial;

public class ClienteTCP extends Thread {
  private final int PORTA = 6788;
  private String ipServidor = ControllerInicial.getControllerInicial().getIpServidor();
  private volatile boolean conectando = false;

  public void run() {
    while (!Thread.currentThread().isInterrupted()) {
      try {
        if (!conectando) {
          conectando = true;
          conectarAoServidor();
        }
      } catch (Exception e) {
        tratarErroConexao(e);
      } finally {
        conectando = false;
      }

      try {
        Thread.sleep(ControllerInicial.getControllerInicial().getIntervaloEntreRequisicoes());
      } catch (InterruptedException ie) {
        break;
      }
    }
  }

  private void tratarErroConexao(Exception e) {
    if (!(e instanceof SocketException && "Connection reset".equals(e.getMessage()))) {
      System.out.println("Erro de conexao: " + e.getMessage());
    }
  }

  private void conectarAoServidor() {
    try (Socket socket = new Socket(ipServidor, PORTA)) {
      System.out.println("Conectado ao servidor: " + ipServidor);

      ObjectOutputStream saida = new ObjectOutputStream(socket.getOutputStream());
      saida.flush();
      ObjectInputStream entrada = new ObjectInputStream(socket.getInputStream());

      new Thread(() -> {
        try {
          while (!socket.isClosed()) {
            receberMensagem(entrada);
          }
        } catch (Exception e) {
          tratarErroRecepcao(e);
        }
      }).start();

      while (!socket.isClosed()) {
        enviarRequisicao(saida);
        Thread.sleep(ControllerInicial.getControllerInicial().getIntervaloEntreRequisicoes());
      }
    } catch (IOException | InterruptedException e) {
      tratarErroConexao(e);
    }
  }

  private void tratarErroRecepcao(Exception e) {
    if (!(e instanceof SocketException && "Connection reset".equals(e.getMessage()))) {
      e.printStackTrace();
    }
  }

  private void enviarRequisicao(ObjectOutputStream saida) {
    try {
      long ms = Relogio.getInstancia().getTimestampEmMs();
      long s = (ms / 1000) % 60;
      long m = (ms / 60000) % 60;
      long h = ((ms / 3600000) % 24) - 3;
      System.out.println("Tempo de envio Cliente: " + String.format("%02d:%02d:%02d", h, m, s));

      APDU requisicao = new APDU("requisicao", Relogio.getInstancia().getTimestampEmMs(), 0, 0, 0);

      String textoRequisicao = requisicao.codificar();
      saida.writeObject(textoRequisicao);
      saida.flush();
    } catch (IOException e) {
      tratarErroConexao(e);
    }
  }

  private void receberMensagem(ObjectInputStream entrada) {
    try {
      String mensagemRecebida = (String) entrada.readObject();
      processarMensagem(mensagemRecebida);
    } catch (IOException | ClassNotFoundException e) {
      tratarErroRecepcao(e);
    }
  }

  public void processarMensagem(String mensagemRecebida) {
    APDU resposta = APDU.decodificar(mensagemRecebida);

    long t1 = resposta.getTimestampEnvioCliente();
    long t2 = resposta.getTimestampRecebimentoServidor();

    long ms = t2;
    long s = (ms / 1000) % 60;
    long m = (ms / 60000) % 60;
    long h = ((ms / 3600000) % 24) - 3;

    System.out.println("Tempo de recebimento Servidor: " + String.format("%d:%02d:%02d", h, m, s));

    long t3 = resposta.getTimestampEnvioServidor();

    ms = t3;
    s = (ms / 1000) % 60;
    m = (ms / 60000) % 60;
    h = ((ms / 3600000) % 24) - 3;
    System.out.println("Tempo de envio Servidor: " + String.format("%02d:%02d:%02d", h, m, s));

    long t4 = Relogio.getInstancia().getTimestampEmMs();
    ms = t4;
    s = (ms / 1000) % 60;
    m = (ms / 60000) % 60;
    h = ((ms / 3600000) % 24) - 3;
    System.out.println("Tempo de recebimento Cliente: " + String.format("%02d:%02d:%02d", h, m, s));

    long offsetRelogio = Relogio.getInstancia().calcularOffsetRelogio(t1, t2, t3, t4);
    Relogio.getInstancia().atualizarTempo(offsetRelogio);
  }
}