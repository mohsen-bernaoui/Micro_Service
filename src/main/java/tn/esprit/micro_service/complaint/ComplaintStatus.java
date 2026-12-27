package tn.esprit.micro_service.complaint;

/** In order: a complaint only ever moves down this list. */
public enum ComplaintStatus {
    OPEN, IN_PROGRESS, CLOSED
}
