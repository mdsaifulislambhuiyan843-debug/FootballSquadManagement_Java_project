package model;

import java.time.LocalDate;

public class Player extends Person {

    private final int jersey;
    private String position;
    private Injury injury;
    private boolean selected;

    public Player(int jersey, String name,
                  String position) {

        super(name);
        this.jersey = jersey;
        this.position = position;
    }

    public int getJersey() {
        return jersey;
    }

    public String getPosition() {
        return position;
    }

    public void setPosition(String position) {
        this.position = position;
    }

    public boolean isSelected() {
        return selected;
    }

    public LocalDate getRecoveryDate() {

        return injury == null ? null
                             : injury.getRecoveryDate();
    }

    public void reportInjury(int days) {

        if (injury != null) {
            throw new IllegalArgumentException(
                "Player already has an active injury!"
            );
        }

        injury = new Injury(days);
        selected = false;
    }

    public boolean canPlay() {
        return injury == null;
    }

    public boolean recover() {

        if (injury != null &&
            injury.isRecoveryPeriodOver()) {

            injury = null;
            return true;
        }

        return false;
    }

    public void selectForTeam() {

        if (!canPlay()) {

            throw new IllegalArgumentException(
                "Selection denied: recovery clearance required."
            );
        }

        selected = true;
    }

    public void removeFromTeam() {
        selected = false;
    }

    public String getStatus() {

        if (injury == null) {
            return "Available";
        }

        if (injury.isRecoveryPeriodOver()) {
            return "Awaiting clearance";
        }

        return "Injured";
    }

    @Override
    public String getDetails() {

        return jersey + " - " + getName()
                      + " - " + position;
    }
}