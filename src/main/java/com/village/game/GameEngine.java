package com.village.game;

import com.village.npc.Npc;
import com.village.npc.NpcBrain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class GameEngine {
    public static final int TALK_RANGE = 2;

    private final World world;
    private final Player player;
    private final List<Npc> npcs;
    private final NpcBrain brain;
    private final List<Message> log = new ArrayList<>();

    public GameEngine(World world, Player player, List<Npc> npcs, NpcBrain brain) {
        this.world = world;
        this.player = player;
        this.npcs = new ArrayList<>(npcs);
        this.brain = brain;
    }

    public boolean movePlayer(int dx, int dy) {
        int nx = player.getX() + dx;
        int ny = player.getY() + dy;
        if (!world.isWalkable(nx, ny)) {
            return false;
        }
        for (Npc n : npcs) {
            if (n.getX() == nx && n.getY() == ny) {
                return false;
            }
        }
        player.setX(nx);
        player.setY(ny);
        return true;
    }

    public Npc nearestNpc() {
        Npc best = null;
        int bestDist = Integer.MAX_VALUE;
        for (Npc n : npcs) {
            int d = Math.abs(n.getX() - player.getX()) + Math.abs(n.getY() - player.getY());
            if (d < bestDist) {
                bestDist = d;
                best = n;
            }
        }
        return bestDist <= TALK_RANGE ? best : null;
    }

    public Message talk(String text) {
        String clean = text == null ? "" : text.trim();
        Npc n = nearestNpc();
        if (n == null) {
            Message m = new Message("Système",
                    "Personne à portée. Approche-toi d'un PNJ (portée : " + TALK_RANGE + " cases).");
            log.add(m);
            return m;
        }
        Message playerMsg = new Message(player.getName(), clean);
        n.addMessage(playerMsg);
        log.add(playerMsg);
        String replyText = brain.reply(n, n.getHistory(), clean);
        Message npcMsg = new Message(n.getName(), replyText);
        n.addMessage(npcMsg);
        log.add(npcMsg);
        return npcMsg;
    }

    public World getWorld() {
        return world;
    }

    public Player getPlayer() {
        return player;
    }

    public List<Npc> getNpcs() {
        return Collections.unmodifiableList(npcs);
    }

    public NpcBrain getBrain() {
        return brain;
    }

    public List<Message> getLog() {
        return Collections.unmodifiableList(log);
    }
}
