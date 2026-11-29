package com.village.npc;

import com.village.game.Message;

import java.util.List;

public interface NpcBrain {
    String reply(Npc npc, List<Message> history, String playerMessage);
}
