package tn.esprit.micro_service.member;

public enum SubscriptionType {
    MONTHLY(1), QUARTERLY(3), HALF_YEARLY(6), ANNUAL(12);

    final int months;

    SubscriptionType(int months) {
        this.months = months;
    }
}
