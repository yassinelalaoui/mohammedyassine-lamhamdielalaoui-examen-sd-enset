package ma.enset.beneficiaryservice.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import ma.enset.beneficiaryservice.command.CreateBeneficiaryCommand;
import ma.enset.beneficiaryservice.dto.BeneficiaryResponse;
import ma.enset.beneficiaryservice.dto.CreateBeneficiaryRequest;
import ma.enset.beneficiaryservice.query.FindAllBeneficiariesQuery;
import ma.enset.beneficiaryservice.query.FindBeneficiaryQuery;
import ma.enset.beneficiaryservice.security.ClientIdentity;
import jakarta.servlet.http.HttpServletRequest;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/beneficiaries")
@RequiredArgsConstructor
public class BeneficiaryController {

    private final CommandGateway commandGateway;
    private final QueryGateway queryGateway;

    @PostMapping
    public ResponseEntity<BeneficiaryResponse> createBeneficiary(@Valid @RequestBody CreateBeneficiaryRequest request, HttpServletRequest servletRequest) {
        String clientId = ClientIdentity.from(servletRequest);
        String id = UUID.randomUUID().toString();
        String normalizedPrenom = request.getPrenom() == null ? "" : request.getPrenom().trim();
        String normalizedRib = request.getRib().replaceAll("\\s+", "");

        CreateBeneficiaryCommand command = new CreateBeneficiaryCommand(
                id,
                request.getNom().trim(),
                normalizedPrenom,
                normalizedRib,
                request.getTypePersonne(),
                clientId
        );

        String createdId = commandGateway.sendAndWait(command);

        BeneficiaryResponse response = new BeneficiaryResponse(
                createdId,
                command.getNom(),
                command.getPrenom(),
                command.getRib(),
                command.getTypePersonne(),
                clientId
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<BeneficiaryResponse>> getAllBeneficiaries(HttpServletRequest servletRequest) {
        List<BeneficiaryResponse> beneficiaries = queryGateway.query(
                new FindAllBeneficiariesQuery(ClientIdentity.from(servletRequest)),
                ResponseTypes.multipleInstancesOf(BeneficiaryResponse.class)
        ).join();
        return ResponseEntity.ok(beneficiaries);
    }

    @GetMapping("/{id}")
    public ResponseEntity<BeneficiaryResponse> getBeneficiaryById(@PathVariable String id, HttpServletRequest servletRequest) {
        BeneficiaryResponse beneficiary = queryGateway.query(
                new FindBeneficiaryQuery(id, ClientIdentity.from(servletRequest)),
                ResponseTypes.instanceOf(BeneficiaryResponse.class)
        ).join();
        return ResponseEntity.ok(beneficiary);
    }
}
