package model;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import controller.ControllerPrincipal;

public class Relogio extends Thread {

  public LocalDateTime tempoAtual = LocalDateTime.of(1, 1, 1, 0, 0);
  private static Relogio instancia;
  private final long DIFERENCA_FUSO_EM_MS = 3600000 * 3;

  private Relogio() {

  }

  public static synchronized Relogio getInstancia() {
    if (instancia == null) {
      instancia = new Relogio();
    }
    return instancia;
  }

  public void run() {
    while (true) {
      tempoAtual = tempoAtual.plusSeconds(1);
      ControllerPrincipal.getControllerPrincipal().exibirHorarioNosPonteiros(tempoAtual);
      ControllerPrincipal.getControllerPrincipal().exibirData(tempoAtual);
      try {
        Thread.sleep(1000);
      } catch (Exception e) {
        e.printStackTrace();
      }
    }
  }

  public synchronized LocalDateTime getTempoAtual() {
    return tempoAtual;
  }

  public synchronized long getTimestampEmMs() {
    long tempoEmMs = tempoAtual.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
    return tempoEmMs;
  }

  public synchronized void atualizarTempo(long offsetRelogio) {
    long msAtual = offsetRelogio + getTimestampEmMs();
    tempoAtual = LocalDateTime.ofInstant(
        Instant.ofEpochMilli(msAtual),
        ZoneId.systemDefault());

    System.out.println(tempoAtual.getDayOfMonth() + "/" + tempoAtual.getMonth() + "/" + tempoAtual.getYear() + " "
        + tempoAtual.getHour() + ":" + tempoAtual.getMinute() + ":"
        + tempoAtual.getSecond());
  }

  public synchronized long calcularOffsetRelogio(long t1, long t2, long t3, long t4) {
    long offsetRelogio = ((t2 - t1) + (t3 - t4)) / 2;
    return offsetRelogio;
  }
}
