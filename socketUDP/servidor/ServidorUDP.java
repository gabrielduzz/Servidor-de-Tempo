import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ServidorUDP extends Thread {

  private final int PORTA = 6789;
  private DatagramSocket socket;
  private static final DateTimeFormatter FORMATADOR_DATA_LOG = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

  public void run() {
    System.out.println(formatarMensagemLog("SERVIDOR", "Iniciando o servidor UDP na porta " + PORTA));
    try {

      socket = new DatagramSocket(PORTA);
      System.out.println(formatarMensagemLog("SERVIDOR", "Servidor UDP escutando na porta " + PORTA));
      byte[] dadosEntrada = new byte[1024];

      while (true) {
        DatagramPacket pacoteRecebido = new DatagramPacket(dadosEntrada, dadosEntrada.length);

        socket.receive(pacoteRecebido);

        String requisicaoRecebida = new String(pacoteRecebido.getData(), 0, pacoteRecebido.getLength());

        InetAddress ipCliente = pacoteRecebido.getAddress();

        new Thread(() -> processarRequisicao(requisicaoRecebida, ipCliente)).start();
      }
    } catch (Exception e) {
      System.out.println(formatarMensagemLog("ERRO", "Erro no servidor: " + e.getMessage()));
      e.printStackTrace();
    }
  }

  public void processarRequisicao(String requisicaoRecebida, InetAddress ipCliente) {
    long timestampRecebimento = System.currentTimeMillis();

    System.out.println(formatarMensagemLog("REQUISICAO",
        "Cliente: " + ipCliente +
            " | Requisicao recebida: " + requisicaoRecebida));

    long ms = timestampRecebimento;
    long s = (ms / 1000) % 60;
    long m = (ms / 60000) % 60;
    long h = ((ms / 3600000) % 24) - 3;
    System.out.println(formatarMensagemLog("TIMESTAMP",
        String.format("Tempo de recebimento: %02d:%02d:%02d", h, m, s)));

    APDU requisicao = APDU.decodificar(requisicaoRecebida);

    long timestampEnvioServidor = System.currentTimeMillis();

    ms = timestampEnvioServidor;
    s = (ms / 1000) % 60;
    m = (ms / 60000) % 60;
    h = ((ms / 3600000) % 24) - 3;
    System.out.println(formatarMensagemLog("TIMESTAMP",
        String.format("Tempo de envio: %02d:%02d:%02d", h, m, s)));

    APDU resposta = new APDU("resposta", requisicao.getTimestampEnvioCliente(), timestampRecebimento,
        timestampEnvioServidor, 0);

    enviarResposta(ipCliente, resposta);

  }

  private void enviarResposta(InetAddress ipCliente, APDU resposta) {
    try {
      byte[] saida = new byte[1024];
      String mensagemEnviada = resposta.codificar();
      saida = mensagemEnviada.getBytes();
      DatagramPacket pacoteEnviado = new DatagramPacket(saida, saida.length, ipCliente, 6787);
      socket.send(pacoteEnviado);
      System.out.println(formatarMensagemLog("RESPOSTA",
          "Cliente: " + ipCliente +
              " | Resposta enviada: " + mensagemEnviada));

    } catch (IOException e) {
      e.printStackTrace();
    }
  }

  private static String formatarMensagemLog(String tipo, String mensagem) {
    return String.format("[%s] [%s] %s",
        LocalDateTime.now().format(FORMATADOR_DATA_LOG),
        tipo,
        mensagem);
  }
}
