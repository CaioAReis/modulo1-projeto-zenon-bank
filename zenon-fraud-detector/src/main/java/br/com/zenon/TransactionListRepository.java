package br.com.zenon;

import java.util.List;
import java.util.Optional;

public record TransactionListRepository(List<Transaction> list) implements TransactionRepository {

  @Override
  public Optional<Transaction> findByOriginName(String name) {
    return this.list.stream().filter(t -> t.origin().name().equals(name)).findFirst();
  }
}
