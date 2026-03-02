package model;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;

import controller.ControllerInicial;

public class ClienteUDP extends Thread {
  private String ipServidor = ControllerInicial.getControllerInicial().getIpServidor();
  private long intervalo = ControllerInicial.getControllerInicial().getIntervaloEntreRequisicoes();

  public void run() {
    try (DatagramSocket socket = new DatagramSocket(6787)) {

      new Thread(() -> {
        while (true) {
          receberMensagem(socket);
        }
      }).start();

      while (true) {
        InetAddress enderecoIPServidor = InetAddress.getByName(ipServidor);
        byte[] saida = new byte[1024];

        long ms = Relogio.getInstancia().getTimestampEmMs();
        long s = (ms / 1000) % 60;
        long m = (ms / 60000) % 60;
        long h = ((ms / 3600000) % 24) - 3;
        System.out.println("Tempo de envio Cliente: " + String.format("%d:%02d:%02d", h, m, s));

        APDU requisicao = new APDU("requisicao", Relogio.getInstancia().getTimestampEmMs(), 0, 0, 0);

        String mensagemEnviada = new String(requisicao.codificar());
        saida = mensagemEnviada.getBytes();
        DatagramPacket pacoteEnviado = new DatagramPacket(saida, saida.length,
            enderecoIPServidor, 6789);
        socket.send(pacoteEnviado);

        try {
          Thread.sleep(intervalo);
        } catch (Exception e) {

        }
      }
    } catch (Exception e) {
      e.printStackTrace();
    }
  }

  private void receberMensagem(DatagramSocket socket) {
    try {
      byte[] dadosEntrada = new byte[1024];

      DatagramPacket pacoteRecebido = new DatagramPacket(dadosEntrada, dadosEntrada.length);
      try {
        socket.receive(pacoteRecebido);
      } catch (IOException e) {
        e.printStackTrace();
      }

      String mensagemRecebida = new String(pacoteRecebido.getData(), 0, pacoteRecebido.getLength());
      processarMensagem(mensagemRecebida);
    } catch (Exception e) {
      e.printStackTrace();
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

    System.out.println("Tempo de envio Servidor: " + String.format("%d:%02d:%02d", h, m, s));
    long t4 = Relogio.getInstancia().getTimestampEmMs();

    ms = t4;
    s = (ms / 1000) % 60;
    m = (ms / 60000) % 60;
    h = ((ms / 3600000) % 24) - 3;
    System.out.println("Tempo de recebimento Cliente: " + String.format("%d:%02d:%02d", h, m, s));

    long offsetRelogio = Relogio.getInstancia().calcularOffsetRelogio(t1, t2, t3, t4);
    Relogio.getInstancia().atualizarTempo(offsetRelogio);

  }
}
