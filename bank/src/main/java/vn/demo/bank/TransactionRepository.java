package vn.demo.bank;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TransactionRepository extends JpaRepository<MoneyTransaction, Long> {
    List<MoneyTransaction> findByFromAccountOrToAccountOrderByCreatedAtDesc(String from, String to);
}
