package com.moonshot.lottery;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

public class Lottery {
    private List<Participant> participants;
    private boolean allowDuplicates;

    public Lottery(List<Participant> participants) {
        this.participants = new ArrayList<>(participants);
        this.allowDuplicates = false;
    }

    public List<Participant> draw(int winnersCount) {
        List<Participant> winners = new ArrayList<>();
        List<Participant> availableParticipants = new ArrayList<>(participants);

        for (int i = 0; i < winnersCount; i++) {
            if (availableParticipants.isEmpty()) {
                break;
            }
            int index = ThreadLocalRandom.current().nextInt(availableParticipants.size());
            Participant winner = availableParticipants.get(index);
            winners.add(winner);
            if (!allowDuplicates) {
                availableParticipants.remove(index);
            }
        }

        return winners;
    }
}