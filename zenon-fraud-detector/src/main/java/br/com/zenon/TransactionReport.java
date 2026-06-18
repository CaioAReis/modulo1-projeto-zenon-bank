package br.com.zenon;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Optional;
import java.util.stream.Stream;

public class TransactionReport {

  private record ReportTransaction(BigDecimal amount, boolean isFraud) {}

  public record Statistics(Long totalTransactions, long totalFrauds, BigDecimal totalAmount) {

    private static final Statistics ZERO = new Statistics(0L, 0, BigDecimal.ZERO);

    private Statistics addReportTransaction(ReportTransaction rt) {
      return new Statistics(
          totalTransactions + 1,
          totalFrauds + (rt.isFraud ? 1 : 0),
          totalAmount.add(rt.amount));
    }

    private Statistics add(Statistics other) {
      return new Statistics(
          totalTransactions + other.totalTransactions,
          totalFrauds + other.totalFrauds,
          totalAmount.add(other.totalAmount));
    }
  }

  public Statistics generateReport(String filename) {
    Path path = Paths.get(filename);

    try (Stream<String> lines = Files.lines(path)) {
      return lines
          .skip(1)
          .map(this::parseReportTransaction)
          .filter(Optional::isPresent)
          .map(Optional::get)
          .reduce(Statistics.ZERO, Statistics::addReportTransaction, Statistics::add);
    } catch (IOException e) {
      throw new RuntimeException("Erro ao ler o arquivo");
    }
  }

  private Optional<ReportTransaction> parseReportTransaction(String line) {
    try {
      String[] lineSplit = line.split(",");

      if (lineSplit[2] == null || lineSplit[2].trim().isEmpty()) throw new IllegalArgumentException("O valor de amount não pode ser vazio.");
      BigDecimal amount = new BigDecimal(lineSplit[2]);

      boolean isFraud = "1".equals((lineSplit[9]));

      return Optional.of(new ReportTransaction(amount, isFraud));
    } catch (Exception e) {
      System.err.println("Erro ao fazer parse: " + line + " | " + e);
      return Optional.empty();
    }
  }
}
