package com.village.game;

public final class Message {
    private final String speaker;
    private final String text;

    public Message(String speaker, String text) {
        this.speaker = speaker;
        this.text = text;
    }

    public String speaker() {
        return speaker;
    }

    public String text() {
        return text;
    }

    @Override
    public String toString() {
        return speaker + " : " + text;
    }
}
