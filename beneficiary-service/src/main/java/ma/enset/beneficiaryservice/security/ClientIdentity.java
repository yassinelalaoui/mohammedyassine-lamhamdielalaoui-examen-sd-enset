package ma.enset.beneficiaryservice.security;

import jakarta.servlet.http.HttpServletRequest;

public final class ClientIdentity {
    public static final String ATTRIBUTE = ClientIdentity.class.getName();

    private ClientIdentity() { }

    public static String from(HttpServletRequest request) {
        String id = (String) request.getAttribute(ATTRIBUTE);
        if (id == null || id.isBlank()) {
            throw new IllegalStateException("Identité authentifiée absente.");
        }
        return id;
    }
}
