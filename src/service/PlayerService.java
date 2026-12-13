package service;

import java.util.ArrayList;
import model.Player;

public class PlayerService {
    public static final int MAX_TEAM_PLAYERS = 11;

    private ArrayList<Player> players = new ArrayList<>();

    public Player searchPlayer(int jersey) {
        for (Player p : players) {
            if (p.getJersey() == jersey) return p;
        }
        return null;
    }

    public void addPlayer(Player p) {
        if (searchPlayer(p.getJersey()) != null) {
            throw new IllegalArgumentException("Jersey already exists!");
        }
        players.add(p);
    }

    public int getSelectedCount() {
        int count = 0;
        for (Player p : players) {
            if (p.isSelected()) {
                count++;
            }
        }
        return count;
    }

    public void selectPlayer(int jersey) {
        Player p = searchPlayer(jersey);

        if (p == null) {
            throw new IllegalArgumentException("Player not found!");
        }
        if (!p.canPlay()) {
            throw new IllegalArgumentException(
                "Selection denied: recovery clearance required.");
        }
        if (p.isSelected()) {
            throw new IllegalArgumentException("Player is already in the team!");
        }
        if (getSelectedCount() >= MAX_TEAM_PLAYERS) {
            throw new IllegalArgumentException(
                "Selection denied: Maximum 11 players allowed!");
        }

        p.selectForTeam();
    }

    public void deletePlayer(Player p) { players.remove(p); }

    public ArrayList<Player> getAllPlayers() {
        return new ArrayList<>(players);
    }
}