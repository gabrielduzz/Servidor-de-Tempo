import java.net.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.io.*;

public class ServidorTCP extends Thread {
  private final int PORTA = 6788;
  private static final DateTimeFormatter FORMATADOR_DATA_LOG = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

  public void run() {
    System.out.println(formatarMensagemLog("SERVIDOR", "Iniciando o servidor TCP na porta " + PORTA));
    try {
      ServerSocket servidor = new ServerSocket(PORTA);
      System.out.println(formatarMensagemLog("SERVIDOR", "Servidor TCP escutando na porta " + PORTA));

      while (true) {
        Socket conexao = servidor.accept();
        ObjectOutputStream saida = new ObjectOutputStream(conexao.getOutputStream());
        saida.flush();
        ObjectInputStream entrada = new ObjectInputStream(conexao.getInputStream());

        String ipCliente = conexao.getInetAddress().getHostAddress();
        System.out.println(formatarMensagemLog("CONEXAO", "Cliente conectado: " + ipCliente));

        new Thread(() -> processarCliente(conexao, entrada, saida, ipCliente)).start();
      }
    } catch (Exception e) {
      System.out.println(formatarMensagemLog("ERRO", "Erro no servidor: " + e.getMessage()));
      e.printStackTrace();
    }
  }

  private void processarCliente(Socket conexao, ObjectInputStream entrada, ObjectOutputStream saida, String ipCliente) {
    try {
      while (!conexao.isClosed()) {
        gerenciarCliente(ipCliente, entrada, saida);
      }
    } catch (Exception e) {
      gerenciarDesconexao(ipCliente, e);
    } finally {
      fecharConexao(conexao, entrada, saida);
    }
  }

  private void gerenciarDesconexao(String ipCliente, Exception e) {
    if (e instanceof SocketException && "Connection reset".equals(e.getMessage())) {
      System.out.println(formatarMensagemLog("DESCONEXAO", "Cliente desconectado inesperadamente: " + ipCliente));
    } else if (e instanceof EOFException) {
      System.out.println(formatarMensagemLog("DESCONEXAO", "Cliente fechou a conexao: " + ipCliente));
    } else {
      System.out.println(formatarMensagemLog("ERRO", "Erro com cliente " + ipCliente + ": " + e.getMessage()));
      e.printStackTrace();
    }
  }

  private void fecharConexao(Socket conexao, ObjectInputStream entrada, ObjectOutputStream saida) {
    try {
      if (entrada != null)
        entrada.close();
      if (saida != null)
        saida.close();
      if (conexao != null && !conexao.isClosed())
        conexao.close();
    } catch (IOException e) {
      System.out.println(formatarMensagemLog("ERRO", "Erro ao fechar conexao: " + e.getMessage()));
    }
  }

  public void gerenciarCliente(String ipCliente, ObjectInputStream entrada, ObjectOutputStream saida) throws Exception {
    String requisicaoRecebida = (String) entrada.readObject();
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

    APDU resposta = new APDU("resposta", requisicao.getTimestampEnvioCliente(),
        timestampRecebimento, timestampEnvioServidor, 0);

    enviarResposta(ipCliente, resposta, saida);
  }

  private void enviarResposta(String ipCliente, APDU resposta, ObjectOutputStream saida) throws IOException {
    String textoResposta = resposta.codificar();
    saida.writeObject(textoResposta);

    System.out.println(formatarMensagemLog("RESPOSTA",
        "Cliente: " + ipCliente +
            " | Resposta enviada: " + textoResposta));
  }

  private static String formatarMensagemLog(String tipo, String mensagem) {
    return String.format("[%s] [%s] %s",
        LocalDateTime.now().format(FORMATADOR_DATA_LOG),
        tipo,
        mensagem);
  }
}