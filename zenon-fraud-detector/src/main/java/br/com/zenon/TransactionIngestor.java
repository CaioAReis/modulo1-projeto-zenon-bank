package br.com.zenon;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class TransactionIngestor {

  public List<Transaction> loadList(String fileName) {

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

        String[] lineSplited = line.split(",");

        int step = Integer.parseInt(lineSplited[0]);
        TransactionType type = TransactionType.valueOf(lineSplited[1]);
        BigDecimal amount = new BigDecimal(lineSplited[2]);

        boolean isFraud = Integer.parseInt(lineSplited[9]) == 1;
        boolean isFlaggedFraud = Integer.parseInt(lineSplited[10]) == 1;

        Customer originCustomer = new Customer(lineSplited[3], new BigDecimal(lineSplited[4]), new BigDecimal(lineSplited[4]));
        Customer destinationCustomer = new Customer(lineSplited[6], new BigDecimal(lineSplited[7]), new BigDecimal(lineSplited[8]));

        Transaction newTransaction = new Transaction(step, type, amount, originCustomer, destinationCustomer, isFraud, isFlaggedFraud);

        list.add(newTransaction);

        count++;
      }

    } catch (IOException e) {
      throw new RuntimeException(e);
    }

    return list;
  }
}
