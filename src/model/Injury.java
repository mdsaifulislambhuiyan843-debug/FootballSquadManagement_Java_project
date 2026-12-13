package model;

import java.time.LocalDate;

public class Injury {

    private final LocalDate recoveryDate;

    public Injury(int days) {

        if (days <= 0) {
            throw new IllegalArgumentException(
                "Recovery days must be positive!"
            );
        }

        recoveryDate = LocalDate.now().plusDays(days);
    }

    public LocalDate getRecoveryDate() {
        return recoveryDate;
    }

    public boolean isRecoveryPeriodOver() {
        return !LocalDate.now().isBefore(recoveryDate);
    }
}