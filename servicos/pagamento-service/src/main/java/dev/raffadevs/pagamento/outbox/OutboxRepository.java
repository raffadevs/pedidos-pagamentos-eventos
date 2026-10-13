package dev.raffadevs.pagamento.outbox;

import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface OutboxRepository extends JpaRepository<OutboxEvento, UUID> {

    List<OutboxEvento> findByPublicadoEmIsNullOrderByCriadoEmAsc(Limit limit);
}
