package com.village;

import com.village.game.GameEngine;
import com.village.game.MapData;
import com.village.game.Message;
import com.village.game.Player;
import com.village.game.World;
import com.village.npc.LlmBrain;
import com.village.npc.LocalBrain;
import com.village.npc.Npc;
import com.village.npc.NpcBrain;
import com.village.ui.GameWindow;

import javax.swing.SwingUtilities;
import java.util.Arrays;
import java.util.List;

public class Main {

    public static void main(String[] args) {
        if (args.length > 0 && args[0].equals("--demo")) {
            demo();
            return;
        }
        GameEngine engine = createEngine();
        SwingUtilities.invokeLater(() -> new GameWindow(engine).setVisible(true));
    }

    public static NpcBrain createBrain() {
        if (LlmBrain.isConfigured()) {
            return new LlmBrain(new LocalBrain());
        }
        return new LocalBrain();
    }

    public static GameEngine createEngine() {
        World world = new World(MapData.ROWS);
        Player player = new Player("Héros", 8, 12);
        List<Npc> npcs = Arrays.asList(
                new Npc("Gromar",
                        "Tu es Gromar, le forgeron du village. Tu es bourru, tu parles fort et tu adores "
                                + "parler de ta forge et du métal. Au fond, tu as bon cœur.",
                        'G', 0xC0392B, 9, 2,
                        "Je tiens la forge près de la maison : épées, faux, ferrures, tout ce qui coupe ou tient.",
                        Arrays.asList(
                                "Hmpf. Encore un qui passe...",
                                "Le métal ne ment jamais, lui.",
                                "Ma forge est toujours chaude.",
                                "Une bonne épée, ça se forge et ça se mérite.")),
                new Npc("Mira",
                        "Tu es Mira, la sorcière du village. Tu es sage, énigmatique et tu parles volontiers "
                                + "par énigmes. Tu connais les secrets de la forêt.",
                        'M', 0x8E44AD, 6, 9,
                        "Je prépare des potions et j'observe les étoiles. La forêt me parle, tu sais.",
                        Arrays.asList(
                                "Les réponses que tu cherches sont déjà en toi...",
                                "Méfie-toi des apparences, voyageur.",
                                "Une herbe bien choisie vaut mieux qu'un long discours.",
                                "Les étoiles ont parlé cette nuit. Mais je ne dirai rien.")),
                new Npc("Tom",
                        "Tu es Tom, le garde du village. Tu es loyal, un peu rigide, et tu prends la sécurité "
                                + "de tout le monde très au sérieux.",
                        'T', 0x2980B9, 7, 6,
                        "Je garde les abords du village et je fais les rondes la nuit.",
                        Arrays.asList(
                                "Circulez, y'a rien à voir.",
                                "Le village est sûr. Surtout grâce à moi.",
                                "Tu as vu quelque chose de suspect ? Parle.",
                                "Un garde ne bavarde pas. Enfin, un peu.")),
                new Npc("Lina",
                        "Tu es Lina, la marchande du village. Tu es bavarde, commerçante et toujours de bonne "
                                + "humeur. Tu essaies de vendre quelque chose à chaque occasion.",
                        'L', 0xE67E22, 8, 1,
                        "Je vends pommes, pain et petites potions. Aujourd'hui, promo sur les pommes !",
                        Arrays.asList(
                                "Alors, on achète quelque chose ?",
                                "J'ai justement une offre spéciale pour toi !",
                                "C'est frais, c'est local, c'est Lina !",
                                "Reviens me voir, j'aurai sûrement mieux en stock."))
        );
        return new GameEngine(world, player, npcs, createBrain());
    }

    private static void demo() {
        GameEngine engine = createEngine();
        System.out.println("Cerveau actif : " + engine.getBrain().getClass().getSimpleName());
        engine.getPlayer().setX(7);
        engine.getPlayer().setY(7);
        String[] script = {
                "Salut !",
                "Qui es-tu ?",
                "Quel est ton métier ?",
                "Il y a des monstres par ici ?",
                "Es-tu une intelligence artificielle ?",
                "Raconte-moi une blague",
                "Au revoir !"
        };
        for (String line : script) {
            engine.talk(line);
        }
        engine.getPlayer().setX(8);
        engine.getPlayer().setY(12);
        engine.talk("Il y a quelqu'un ?");
        for (Message m : engine.getLog()) {
            System.out.println(m);
        }
    }
}
