package multitask2;

import java.util.List;

import com.github.forax.zen.Application;
import com.github.forax.zen.ApplicationContext;

import multitask2.controller.Controller;
import multitask2.model.games.Avoid;
import multitask2.model.games.Balance;
import multitask2.model.games.Collect;
import multitask2.model.games.Fly;
import multitask2.model.games.Jump;
import multitask2.playstore.MiniGame;
import multitask2.scene.StartMenu;
import multitask2.view.GeneralView;
import multitask2.view.games.AvoidView;
import multitask2.view.games.BalanceView;
import multitask2.view.games.CollectView;
import multitask2.view.games.JumpView;

/**
 * Point d'entrée de l'application de mini-jeux multitâches.
 *
 * <p>
 * Cette classe crée l'interface graphique, le modèle partagé par les mini-jeux
 * et le contrôleur qui orchestre les mises à jour et le rendu. Elle enregistre
 * les mini-jeux avec leur vue respective.
 * </p>
 */
public final class Main {

  /**
   * Constructeur privé afin d'empêcher l'instanciation de cette classe
   * utilitaire.
   */
  private Main() {
    super();
  }

  /**
   * Lance la boucle de l'application graphique.
   *
   * @param args arguments de la ligne de commande ; ils ne sont pas utilisés
   *             actuellement
   */
  public static void main(String[] args) {
    Application.run(GeneralView.BACKGROUND, Main::game);
  }

  /**
   * Construit les composants de la partie et exécute le contrôleur jusqu'à la fin
   * du jeu. <br>
   * Le contexte graphique est libéré même si l'exécution du contrôleur se termine
   * à la suite d'une exception.
   *
   * @param context contexte graphique fourni par la bibliothèque Zen
   */
  private static void game(ApplicationContext context) {
    var view = new GeneralView(context);
    var controller = new Controller(new StartMenu(playstore(),context.getScreenInfo().width(), context.getScreenInfo().height()), view, context);
    try {
    	controller.run();
    } finally {
    	context.dispose();
    }
  }

  /**
   * Enregistre un mini-jeu dans le modèle et associe à cette instance sa vue
   * graphique.
   *
   * @param <G>     type concret du mini-jeu
   * @param model   modèle auquel ajouter le mini-jeu
   * @param viewers registre dans lequel enregistrer sa vue
   * @param game    instance du mini-jeu à enregistrer
   * @param time    temps, en secondes depuis le début de la partie, auquel
   *                activer le mini-jeu
   * @param factory fonction construisant une vue à partir de l'instance du
   *                mini-jeu
   */
  
  private static List<MiniGame> playstore(){
	  return List.of(
			  MiniGame.of(Balance::new, BalanceView::new,0),
			  MiniGame.of(Avoid::new,  AvoidView::new, 5),
	  		  MiniGame.of(Collect::new, CollectView::new, 0),
			  MiniGame.of(Jump::new, JumpView::new, 10));
  }
}




