package br.com.zenon;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class TransactionIngestor {

  public List<Transaction> loadList(String fileName) {
    Path path = Path.of(fileName);

    try {
      List<String> lines = Files.readAllLines(path);
      return lines
          .stream()
          .skip(1)
          .limit(100_000)
          .map(this::parseTransaction)
          .filter(Optional::isPresent)
          .map(Optional::get)
          .toList();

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

      if (lineSplit[2] == null || lineSplit[2].trim().isEmpty()) throw new IllegalArgumentException("O valor de amount não pode ser vazio.");
      BigDecimal amount = new BigDecimal(lineSplit[2]);

      boolean isFraud = "1".equals((lineSplit[9]));
      boolean isFlaggedFraud = "1".equals(lineSplit[10]);

      if (lineSplit[4] == null || lineSplit[4].trim().isEmpty()) throw new IllegalArgumentException("O valor de oldBalance do originCustomer, não pode ser vazio.");
      if (lineSplit[5] == null || lineSplit[5].trim().isEmpty()) throw new IllegalArgumentException("O valor de newBalance do originCustomer, não pode ser vazio.");
      Customer originCustomer = new Customer(lineSplit[3], new BigDecimal(lineSplit[4]), new BigDecimal(lineSplit[5]));

      if (lineSplit[7] == null || lineSplit[7].trim().isEmpty()) throw new IllegalArgumentException("O valor de oldBalance do destinationCustomer, não pode ser vazio.");
      if (lineSplit[8] == null || lineSplit[8].trim().isEmpty()) throw new IllegalArgumentException("O valor de newBalance do destinationCustomer, não pode ser vazio.");
      Customer destinationCustomer = new Customer(lineSplit[6], new BigDecimal(lineSplit[7]), new BigDecimal(lineSplit[8]));

      return Optional.of(new Transaction(step, type, amount, originCustomer, destinationCustomer, isFraud, isFlaggedFraud));
    } catch (Exception e) {
      System.err.println("Erro ao fazer parse: " + line + " | " + e);
      return Optional.empty();
    }
  }
}
