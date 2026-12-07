package ma.enset.transferservice.security;

import jakarta.servlet.http.HttpServletRequest;

public final class ClientIdentity {
    public static final String ATTRIBUTE = ClientIdentity.class.getName();
    private ClientIdentity() { }
    public static String id(HttpServletRequest request) {
        String value = (String) request.getAttribute(ATTRIBUTE);
        if (value == null || value.isBlank()) throw new IllegalStateException("Identité authentifiée absente.");
        return value;
    }
    public static String role(HttpServletRequest request) { return (String) request.getAttribute(ATTRIBUTE + ".role"); }
}
