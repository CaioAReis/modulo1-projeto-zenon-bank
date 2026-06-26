package br.com.zenon;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;
import java.util.function.Consumer;
import java.util.stream.Stream;

public class EfficientTransactionIngestor {

  public static final int LINE_BATCH_SIZE = 2_500;

  public final Semaphore dbPermits = new Semaphore(100);

  public void readAsBatch(String filename, Consumer<List<Transaction>> batchConsumer) {
    Path path = Path.of(filename);

    try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();
         Stream<String> lines = Files.lines(path).skip(1)) {

      var iterator = lines.iterator();

      List<String> lineBatch = new ArrayList<>(LINE_BATCH_SIZE);
      while (iterator.hasNext()) {

        String line = iterator.next();
        lineBatch.add(line);

        if (lineBatch.size() >= LINE_BATCH_SIZE) {
          IO.println("Executando batch INGESTOR...");
          final List<String> currentBatch = List.copyOf(lineBatch);
          executor.submit(() -> executeBatch(currentBatch, batchConsumer));
          lineBatch.clear();
        }
      }

      if (!lineBatch.isEmpty()) {
        IO.println("Executando batch final INGESTOR...");
        final List<String> currentBatch = List.copyOf(lineBatch);
        executor.submit(() -> executeBatch(currentBatch, batchConsumer));
      }

    } catch (Exception e) {
      throw new RuntimeException(e);
    }
  }

  private void executeBatch(List<String> lineBatch, Consumer<List<Transaction>> batchConsumer) {
    List<Transaction> transactionBatch = lineBatch
        .stream()
        .map(this::parseTransaction)
        .filter(Optional::isPresent)
        .map(Optional::get)
        .toList();

    try {
      dbPermits.acquire();

      try {
        batchConsumer.accept(transactionBatch);
      } finally {
        dbPermits.release();
      }

    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }
  }

  public void readAsStream(String filename, Consumer<Transaction> consumer) {
    Path path = Path.of(filename);

    try (Stream<String> lines = Files.lines(path)) {
      lines
          .skip(1)
          .map(this::parseTransaction)
          .filter(Optional::isPresent)
          .map(Optional::get)
          .forEach(consumer);

    } catch (Exception e) {
      throw new RuntimeException(e);
    }
  }

  public List<Transaction> loadListOld(String fileName) {
    Path path = Paths.get(fileName);
    List<Transaction> list = new ArrayList<>();

    try (BufferedReader br = new BufferedReader(new FileReader(path.toFile()))) {

      int count = 1;
      while (count < 1000) {
        String line = br.readLine();

        if (count == 1) {
          count++;
          continue;
        }

        parseTransaction(line).ifPresent(list::add);

        count++;
      }

    } catch (IOException e) {
      throw new RuntimeException(e);
    }

    return list;
  }

  private Optional<Transaction> parseTransaction(String line) {
    try {
      String[] lineSplit = line.split(",");

      int step = Integer.parseInt(lineSplit[0]);
      TransactionType type = TransactionType.valueOf(lineSplit[1]);

      if (lineSplit[2] == null || lineSplit[2].trim().isEmpty())
        throw new IllegalArgumentException("O valor de amount não pode ser vazio.");
      BigDecimal amount = new BigDecimal(lineSplit[2]);

      boolean isFraud = "1".equals((lineSplit[9]));
      boolean isFlaggedFraud = "1".equals(lineSplit[10]);

      if (lineSplit[4] == null || lineSplit[4].trim().isEmpty())
        throw new IllegalArgumentException("O valor de oldBalance do originCustomer, não pode ser vazio.");
      if (lineSplit[5] == null || lineSplit[5].trim().isEmpty())
        throw new IllegalArgumentException("O valor de newBalance do originCustomer, não pode ser vazio.");
      Customer originCustomer = new Customer(lineSplit[3], new BigDecimal(lineSplit[4]), new BigDecimal(lineSplit[5]));

      if (lineSplit[7] == null || lineSplit[7].trim().isEmpty())
        throw new IllegalArgumentException("O valor de oldBalance do destinationCustomer, não pode ser vazio.");
      if (lineSplit[8] == null || lineSplit[8].trim().isEmpty())
        throw new IllegalArgumentException("O valor de newBalance do destinationCustomer, não pode ser vazio.");
      Customer destinationCustomer = new Customer(lineSplit[6], new BigDecimal(lineSplit[7]), new BigDecimal(lineSplit[8]));

      return Optional.of(new Transaction(step, type, amount, originCustomer, destinationCustomer, isFraud, isFlaggedFraud));
    } catch (Exception e) {
      System.err.println("Erro ao fazer parse: " + line + " | " + e);
      return Optional.empty();
    }
  }
}
