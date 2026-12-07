package ma.enset.transferservice.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import ma.enset.transferservice.command.CancelTransferCommand;
import ma.enset.transferservice.command.CreateTransferCommand;
import ma.enset.transferservice.command.ExecuteTransferCommand;
import ma.enset.transferservice.command.RejectTransferCommand;
import ma.enset.transferservice.domain.TransferStatus;
import ma.enset.transferservice.dto.CreateTransferRequest;
import ma.enset.transferservice.dto.RejectTransferRequest;
import ma.enset.transferservice.dto.TransferResponse;
import ma.enset.transferservice.query.FindAllTransfersQuery;
import ma.enset.transferservice.query.FindTransferQuery;
import ma.enset.transferservice.query.FindTransfersByBeneficiaryQuery;
import ma.enset.transferservice.query.FindTransfersByStatusQuery;
import ma.enset.transferservice.security.ClientIdentity;
import jakarta.servlet.http.HttpServletRequest;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/transfers")
@RequiredArgsConstructor
public class TransferController {

    private final CommandGateway commandGateway;
    private final QueryGateway queryGateway;

    @PostMapping
    public ResponseEntity<TransferResponse> createTransfer(@Valid @RequestBody CreateTransferRequest request, HttpServletRequest servletRequest) {
        String clientId = ClientIdentity.id(servletRequest);
        String role = ClientIdentity.role(servletRequest);
        String id = UUID.randomUUID().toString();
        LocalDateTime now = LocalDateTime.now();
        String normalizedRibSource = request.getRibSource().replaceAll("\\s+", "");
        String normalizedDescription = request.getDescription() == null ? "" : request.getDescription().trim();

        CreateTransferCommand command = new CreateTransferCommand(
                id,
                request.getBeneficiaryId().trim(),
                normalizedRibSource,
                request.getMontant(),
                normalizedDescription,
                now,
                request.getType(),
                clientId
        );

        String createdId = commandGateway.sendAndWait(command);

        TransferResponse response = new TransferResponse(
                createdId,
                command.getBeneficiaryId(),
                command.getRibSource(),
                command.getMontant(),
                command.getDescription(),
                command.getDate(),
                command.getType(),
                TransferStatus.PENDING,
                clientId
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<TransferResponse>> getAllTransfers(HttpServletRequest servletRequest) {
        List<TransferResponse> transfers = queryGateway.query(
                new FindAllTransfersQuery(ClientIdentity.id(servletRequest), ClientIdentity.role(servletRequest)),
                ResponseTypes.multipleInstancesOf(TransferResponse.class)
        ).join();
        return ResponseEntity.ok(transfers);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TransferResponse> getTransferById(@PathVariable String id, HttpServletRequest servletRequest) {
        TransferResponse transfer = queryGateway.query(
                new FindTransferQuery(id, ClientIdentity.id(servletRequest), ClientIdentity.role(servletRequest)),
                ResponseTypes.instanceOf(TransferResponse.class)
        ).join();
        return ResponseEntity.ok(transfer);
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<TransferResponse>> getTransfersByStatus(@PathVariable TransferStatus status, HttpServletRequest servletRequest) {
        List<TransferResponse> transfers = queryGateway.query(
                new FindTransfersByStatusQuery(status, ClientIdentity.id(servletRequest), ClientIdentity.role(servletRequest)),
                ResponseTypes.multipleInstancesOf(TransferResponse.class)
        ).join();
        return ResponseEntity.ok(transfers);
    }

    @GetMapping("/beneficiary/{beneficiaryId}")
    public ResponseEntity<List<TransferResponse>> getTransfersByBeneficiary(@PathVariable String beneficiaryId, HttpServletRequest servletRequest) {
        List<TransferResponse> transfers = queryGateway.query(
                new FindTransfersByBeneficiaryQuery(beneficiaryId, ClientIdentity.id(servletRequest), ClientIdentity.role(servletRequest)),
                ResponseTypes.multipleInstancesOf(TransferResponse.class)
        ).join();
        return ResponseEntity.ok(transfers);
    }

    @PatchMapping("/{id}/execute")
    public ResponseEntity<Map<String, String>> executeTransfer(@PathVariable String id, HttpServletRequest servletRequest) {
        commandGateway.sendAndWait(new ExecuteTransferCommand(id, ClientIdentity.id(servletRequest), ClientIdentity.role(servletRequest)));
        return ResponseEntity.ok(Map.of("id", id, "etat", TransferStatus.EXECUTED.name()));
    }

    @PatchMapping("/{id}/reject")
    public ResponseEntity<Map<String, String>> rejectTransfer(
            @PathVariable String id,
            @RequestBody(required = false) RejectTransferRequest request,
            HttpServletRequest servletRequest
    ) {
        String reason = request != null && request.getReason() != null ? request.getReason() : "";
        commandGateway.sendAndWait(new RejectTransferCommand(id, reason, ClientIdentity.id(servletRequest), ClientIdentity.role(servletRequest)));
        return ResponseEntity.ok(Map.of("id", id, "etat", TransferStatus.REJECTED.name()));
    }

    @PatchMapping("/{id}/cancel")
    public ResponseEntity<Map<String, String>> cancelTransfer(@PathVariable String id, HttpServletRequest servletRequest) {
        commandGateway.sendAndWait(new CancelTransferCommand(id, ClientIdentity.id(servletRequest), ClientIdentity.role(servletRequest)));
        return ResponseEntity.ok(Map.of("id", id, "etat", TransferStatus.CANCELED.name()));
    }
}
