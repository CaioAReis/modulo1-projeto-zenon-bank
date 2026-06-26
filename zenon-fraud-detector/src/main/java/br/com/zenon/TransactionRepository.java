package br.com.zenon;

import java.util.List;
import java.util.Optional;

public interface TransactionRepository {
  void save(Transaction transaction);
  Optional<Transaction> findByOriginName(String name);

  void saveAll(List<Transaction> transactions);
}
