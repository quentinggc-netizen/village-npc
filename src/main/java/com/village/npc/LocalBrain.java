package com.village.npc;

import com.village.game.Message;

import java.util.List;
import java.util.Random;

public class LocalBrain implements NpcBrain {
    private final Random random = new Random();

    @Override
    public String reply(Npc npc, List<Message> history, String playerMessage) {
        String m = " " + (playerMessage == null ? "" : playerMessage.toLowerCase().trim()) + " ";

        if (containsAny(m, "au revoir", "adieu", "ciao", "à plus", "a plus", "bye", "bonne nuit")) {
            return pick(
                    "Au revoir, voyageur ! Que la route te soit douce.",
                    "Ciao ! Reviens quand tu veux.",
                    "Bonne route ! Et fais attention aux bois la nuit.");
        }
        if (containsAny(m, "bonjour", "salut", "hello", "coucou", "hey", "bjr")) {
            return pick(
                    "Salut ! Ravi de te voir.",
                    "Bonjour, étranger !",
                    "Oh, salut à toi !");
        }
        if (containsAny(m, "comment ça va", "comment vas-tu", "comment vas tu", "ça va", "ca va",
                "quoi de neuf", "la forme")) {
            return pick(
                    "Ça va, ça va ! Et toi, quelles nouvelles ?",
                    "Plutôt bien, merci. Le village est calme aujourd'hui.");
        }
        if (containsAny(m, "qui es-tu", "qui es tu", "tu es qui", "ton nom", "présente-toi",
                "presente toi", "tu t'appelles")) {
            return "Moi ? Je suis " + npc.getName() + " ! " + npc.getJobLine();
        }
        if (containsAny(m, "métier", "metier", "travail", "que fais-tu", "que fais tu", "job",
                "profession", "occupation")) {
            return npc.getJobLine();
        }
        if (containsAny(m, "intelligence artificielle", "robot", "machine", "es-tu humain",
                "es tu humain", "artificiel", "ordinateur", "programme", " ia ", "l'ia", "une ia")) {
            return "Ha ! Certains voyageurs me prennent pour une machine. Moi, je dirais que je suis "
                    + "un esprit du village... qui répond très, très vite.";
        }
        if (containsAny(m, "village", "où suis-je", "ou suis je", "cet endroit", "c'est quoi ici")) {
            return pick(
                    "On est au Village Paisible, un petit bourg entouré de forêt.",
                    "Ici, c'est le Village Paisible. Enfin... 'paisible', surtout le jour.");
        }
        if (containsAny(m, "monstre", "danger", "loup", "ennemi", "attaque", "sécur", "secur")) {
            return pick(
                    "La nuit, on entend des bruits dans la forêt. Garde ta torche allumée !",
                    "Rien de grave pour l'instant, mais reste sur tes gardes.");
        }
        if (containsAny(m, "météo", "meteo", "temps qu'il fait", "pluie", "soleil", "quel temps")) {
            return "Un ciel gris aujourd'hui... idéal pour rester près du feu, non ?";
        }
        if (containsAny(m, "manger", "faim", "nourriture", "soupe", "taverne", "à boire", "a boire")) {
            return "La taverne du centre fait une soupe chaude excellente, parfaite après une longue marche.";
        }
        if (containsAny(m, "trésor", "tresor", "or ", "richesse", "quête", "quete")) {
            return "Un trésor ? Tout le monde en parle, personne ne l'a trouvé... demande à Mira la sorcière.";
        }
        if (containsAny(m, "aide", "mission", "objectif", "quoi faire", "que faire", "conseil")) {
            return "Si tu cherches quoi faire, va voir Mira la sorcière : elle sait où dorment les trésors.";
        }
        if (containsAny(m, "blague", "drôle", "drole", "amus", "rire")) {
            return pick(
                    "Pourquoi les squelettes ne se battent jamais ? Parce qu'ils n'ont pas le cran !",
                    "Que dit une épée à une autre épée ? On se forge plus tard !");
        }
        if (containsAny(m, "amour", "cœur", "coeur", "mariage", "petit ami", "petite amie")) {
            return "L'amour ? On dit que Mira prépare une potion pour ça. Mais ne compte pas trop dessus.";
        }
        if (containsAny(m, "merci")) {
            return pick("Avec plaisir !", "Je t'en prie, voyageur.", "Pas de quoi !");
        }
        if (containsAny(m, "comment s'appelle", "nom du village")) {
            return "Le Village Paisible. Officiellement.";
        }
        if (m.trim().isEmpty()) {
            return "Tu marmonnes quelque chose d'inaudible...";
        }
        if (random.nextInt(3) == 0) {
            return pick(
                    "Intéressant... raconte-moi encore.",
                    "Hmm. Et sinon ?",
                    "Je vois. Continue.");
        }
        List<String> moods = npc.getMoods();
        return moods.get(random.nextInt(moods.size()));
    }

    private String pick(String... options) {
        return options[random.nextInt(options.length)];
    }

    private boolean containsAny(String text, String... keys) {
        for (String k : keys) {
            if (text.contains(k)) {
                return true;
            }
        }
        return false;
    }
}
