package ma.enset.transferservice.projection;

import lombok.RequiredArgsConstructor;
import ma.enset.transferservice.dto.TransferResponse;
import ma.enset.transferservice.event.TransferCanceledEvent;
import ma.enset.transferservice.event.TransferCreatedEvent;
import ma.enset.transferservice.event.TransferExecutedEvent;
import ma.enset.transferservice.event.TransferRejectedEvent;
import ma.enset.transferservice.exception.TransferNotFoundException;
import ma.enset.transferservice.query.FindAllTransfersQuery;
import ma.enset.transferservice.query.FindTransferQuery;
import ma.enset.transferservice.query.FindTransfersByBeneficiaryQuery;
import ma.enset.transferservice.query.FindTransfersByStatusQuery;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class TransferProjection {

    private final TransferRepository repository;

    @EventHandler
    public void on(TransferCreatedEvent event) {
        TransferEntity entity = new TransferEntity(
                event.getId(),
                event.getBeneficiaryId(),
                event.getRibSource(),
                event.getMontant(),
                event.getDescription(),
                event.getDate(),
                event.getType(),
                event.getEtat(),
                event.getClientId()
        );
        repository.save(entity);
    }

    @EventHandler
    public void on(TransferExecutedEvent event) {
        repository.findById(event.getId()).ifPresent(entity -> {
            entity.setEtat(event.getEtat());
            repository.save(entity);
        });
    }

    @EventHandler
    public void on(TransferRejectedEvent event) {
        repository.findById(event.getId()).ifPresent(entity -> {
            entity.setEtat(event.getEtat());
            repository.save(entity);
        });
    }

    @EventHandler
    public void on(TransferCanceledEvent event) {
        repository.findById(event.getId()).ifPresent(entity -> {
            entity.setEtat(event.getEtat());
            repository.save(entity);
        });
    }

    @QueryHandler
    public TransferResponse handle(FindTransferQuery query) {
        TransferEntity entity = isAdmin(query.getRole()) || query.getClientId() == null
                ? repository.findById(query.getId()).orElseThrow(() -> new TransferNotFoundException(query.getId()))
                : repository.findByIdAndClientId(query.getId(), query.getClientId()).orElseThrow(() -> new TransferNotFoundException(query.getId()));
        return toResponse(entity);
    }

    @QueryHandler
    public List<TransferResponse> handle(FindAllTransfersQuery query) {
        return ((isAdmin(query.getRole()) || query.getClientId() == null) ? repository.findAll() : repository.findByClientId(query.getClientId())).stream()
                .map(TransferProjection::toResponse)
                .toList();
    }

    @QueryHandler
    public List<TransferResponse> handle(FindTransfersByStatusQuery query) {
        return ((isAdmin(query.getRole()) || query.getClientId() == null) ? repository.findByEtat(query.getStatus()) : repository.findByEtatAndClientId(query.getStatus(), query.getClientId())).stream()
                .map(TransferProjection::toResponse)
                .toList();
    }

    @QueryHandler
    public List<TransferResponse> handle(FindTransfersByBeneficiaryQuery query) {
        return ((isAdmin(query.getRole()) || query.getClientId() == null) ? repository.findByBeneficiaryId(query.getBeneficiaryId()) : repository.findByBeneficiaryIdAndClientId(query.getBeneficiaryId(), query.getClientId())).stream()
                .map(TransferProjection::toResponse)
                .toList();
    }

    private static TransferResponse toResponse(TransferEntity entity) {
        return new TransferResponse(
                entity.getId(),
                entity.getBeneficiaryId(),
                entity.getRibSource(),
                entity.getMontant(),
                entity.getDescription(),
                entity.getDate(),
                entity.getType(),
                entity.getEtat(),
                entity.getClientId()
        );
    }

    private static boolean isAdmin(String role) { return "ADMIN".equalsIgnoreCase(role); }
}
