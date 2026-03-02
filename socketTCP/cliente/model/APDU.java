package model;

public class APDU {
  private String tipo;
  private long timestampEnvioCliente;
  private long timestampRecebimentoServidor;
  private long timestampEnvioServidor;
  private long timestampRecebimentoCliente;

  public APDU(String tipo, long timestampEnvioCliente, long timestampRecebimentoServidor, long timestampEnvioServidor,
      long timestampRecebimentoCliente) {
    this.tipo = tipo;
    this.timestampEnvioCliente = timestampEnvioCliente;
    this.timestampRecebimentoServidor = timestampRecebimentoServidor;
    this.timestampEnvioServidor = timestampEnvioServidor;
    this.timestampRecebimentoCliente = timestampRecebimentoCliente;
  }

  public long getTimestampEnvioCliente() {
    return timestampEnvioCliente;
  }

  public long getTimestampRecebimentoServidor() {
    return timestampRecebimentoServidor;
  }

  public long getTimestampEnvioServidor() {
    return timestampEnvioServidor;
  }

  public long getTimestampRecebimentoCliente() {
    return timestampRecebimentoCliente;
  }

  public String getTipo() {
    return tipo;
  }

  public String codificar() {
    return tipo + "*" + timestampEnvioCliente + "*" + timestampRecebimentoServidor + "*" + timestampEnvioServidor + "*"
        + timestampRecebimentoCliente;
  }

  public static APDU decodificar(String dados) {
    String[] partes = dados.split("\\*");
    String tipo = partes[0];
    long timestampEnvioCliente = Long.parseLong(partes[1]);
    long timestampRecebimentoServidor = Long.parseLong(partes[2]);
    long timestampEnvioServidor = Long.parseLong(partes[3]);
    long timestampRecebimentoCliente = Long.parseLong(partes[4]);

    return new APDU(tipo, timestampEnvioCliente, timestampRecebimentoServidor, timestampEnvioServidor,
        timestampRecebimentoCliente);
  }

}
