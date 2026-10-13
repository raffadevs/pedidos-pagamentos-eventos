package dev.raffadevs.pagamento.cobranca;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface CobrancaRepository extends JpaRepository<Cobranca, Long> {

    Optional<Cobranca> findByPedidoId(Long pedidoId);

    List<Cobranca> findByStatusAndExpiraEmBefore(StatusCobranca status, Instant momento);
}
