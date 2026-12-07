package ma.enset.transferservice.domain;

import ma.enset.transferservice.exception.InvalidTransferStateTransitionException;

public enum TransferStatus {
    PENDING,
    EXECUTED,
    REJECTED,
    CANCELED;

    /**
     * Vérifie si la transition vers {@code target} est autorisée.
     * Seules les transitions depuis PENDING vers EXECUTED, REJECTED ou CANCELED sont autorisées.
     */
    public void validateTransitionTo(TransferStatus target) {
        if (this != PENDING || target == null || target == PENDING) {
            throw new InvalidTransferStateTransitionException(
                    "Transition d'état interdite : " + this + " -> " + target
            );
        }
    }
}
