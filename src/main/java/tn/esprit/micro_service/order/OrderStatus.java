package tn.esprit.micro_service.order;

public enum OrderStatus {
    PENDING, ACCEPTED, COMPLETED, CANCELLED;

    boolean canBecome(OrderStatus next) {
        return switch (this) {
            case PENDING -> next == ACCEPTED || next == CANCELLED;
            case ACCEPTED -> next == COMPLETED || next == CANCELLED;
            case COMPLETED, CANCELLED -> false;
        };
    }
}
