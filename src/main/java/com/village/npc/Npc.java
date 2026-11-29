package com.village.npc;

import com.village.game.Message;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Npc {
    private final String name;
    private final String personality;
    private final char glyph;
    private final int color;
    private final String jobLine;
    private final List<String> moods;
    private final List<Message> history = new ArrayList<>();
    private int x;
    private int y;

    public Npc(String name, String personality, char glyph, int color, int x, int y,
               String jobLine, List<String> moods) {
        this.name = name;
        this.personality = personality;
        this.glyph = glyph;
        this.color = color;
        this.x = x;
        this.y = y;
        this.jobLine = jobLine;
        this.moods = List.copyOf(moods);
    }

    public String getName() {
        return name;
    }

    public String getPersonality() {
        return personality;
    }

    public char getGlyph() {
        return glyph;
    }

    public int getColor() {
        return color;
    }

    public String getJobLine() {
        return jobLine;
    }

    public List<String> getMoods() {
        return Collections.unmodifiableList(moods);
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public void addMessage(Message m) {
        history.add(m);
    }

    public List<Message> getHistory() {
        return Collections.unmodifiableList(history);
    }
}
