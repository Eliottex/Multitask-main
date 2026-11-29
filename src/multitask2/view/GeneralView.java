package multitask2.view;
import multitask2.controller.Input;
import multitask2.model.Game;
import multitask2.scene.StartMenuButtons;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.util.Objects;

import com.github.forax.zen.ApplicationContext;

import multitask2.model.Model;
import multitask2.model.Slot;
import multitask2.model.games.Avoid;
import multitask2.model.games.Balance;
import multitask2.model.games.Collect;
import multitask2.model.games.Jump;
import multitask2.scene.GameOver;
import multitask2.scene.Play;
import multitask2.scene.Quit;
import multitask2.scene.Scene;
import multitask2.scene.StartMenu;

/**
 * Vue générale de la partie : dessine l'arrière-plan, le temps écoulé et une
 * grille contenant les vues de chaque mini-jeu.
 */
public final class GeneralView implements View {

  /** Couleur de fond de la fenêtre. */
  public static final Color BACKGROUND = new Color(24, 26, 32);
  /** Hauteur réservée à la zone supérieure de l'interface, en pixels. */
  private static final int HUD_HEIGHT = 50;
  /** Espacement utilisé entre les zones dessinées, en pixels. */
  private static final int PADDING = 10;
  /** Marge autour de la grille et de la zone d'informations, en pixels. */
  private static final int MARGIN = 70;

  /**
   * Contexte graphique qui fournit la taille d'écran et réalise le rendu des
   * images.
   */
  private final ApplicationContext context;

  /** Largeur de l'écran relevée à la construction, en pixels. */
  private final int width;
  /** Hauteur de l'écran relevée à la construction, en pixels. */
  private final int height;
  /** booléen représentant si l'aide pour les controles est active ou non. */
  private boolean showControls = false;
  
  /**
   * Crée la vue et mémorise les dimensions de l'écran courant.
   *
   * @param context contexte graphique utilisé pour le rendu
   * @param viewers registre permettant de retrouver la vue de chaque mini-jeu
   * @throws NullPointerException si {@code context} ou {@code viewers} est
   *                              {@code null}
   */
  public GeneralView(ApplicationContext context) {
    this.context = Objects.requireNonNull(context);
    var screen = context.getScreenInfo();
    width = screen.width();
    height = screen.height();
    super();
  }

  /**
   * Demande au contexte graphique de dessiner une image représentant l'état
   * actuel du modèle.
   *
   * @param model modèle contenant le temps de partie et les mini-jeux à afficher
   * @throws NullPointerException si {@code model} est {@code null}
   */
  public void render(Scene scene) {
    Objects.requireNonNull(scene);
    context.renderFrame(graphics -> {
    	graphics.setColor(BACKGROUND);
    	graphics.fillRect(0, 0, width, height);
    	switch (scene) {
    		case StartMenu s -> drawStart(graphics,s);
	    	case Play p -> drawPlay(graphics,p);
	    	case GameOver g -> drawGameOver(graphics,g);
	    	case Quit q -> {}
    	}
    });
  }
  
  /**
   * Dessine un bouton.
   *
   * @param graphics surface graphique de l'image en cours
   * @param button instance de Rectangle encadrant le bouton
   * @param buttonType instance d'enum définissant de quel bouton il s'agit
   * @param focusedButton instance d'enum définissant quel bouton est focus
   * @param text un String avec le text du bouton
   */
  private void drawButton(Graphics2D graphics, Rectangle button,
	      StartMenu.Button buttonType, StartMenu.Button focusedButton,
	      String text) {
	
	if (buttonType == focusedButton) {
	graphics.setColor(Color.YELLOW);
	} else {
	graphics.setColor(Color.WHITE);
	}
	
	graphics.fillRoundRect(button.x, button.y, button.width, button.height, 15, 15);
	
	graphics.setColor(Color.BLACK);
	centerText(graphics, text, button);
	}
  
  /**
   * Dessine le menu d'accueil.
   *
   * @param graphics surface graphique de l'image en cours
   * @param startmenu    StartMenu contenant l'état à dessiner
   */
  private void drawStart(Graphics2D graphics, StartMenu startmenu) {
    graphics.setColor(Color.WHITE);
    graphics.setFont(graphics.getFont().deriveFont(Font.BOLD, 32f));

    centerText(graphics, "MULTITASK", new Rectangle(0, 0, width, height / 2));

    var buttonPlay = StartMenuButtons.play(width, height);
   
    graphics.setFont(graphics.getFont().deriveFont(Font.BOLD, 24f));
    drawButton(graphics, StartMenuButtons.play(width, height),
        StartMenu.Button.PLAY, startmenu.focusedButton(), "JOUER");

    drawButton(graphics, StartMenuButtons.quit(width, height),
        StartMenu.Button.QUIT, startmenu.focusedButton(), "QUITTER");
}

  
  /**
   * Dessine le fond, l'affichage du temps puis la grille des mini-jeux. Les
   * cellules sont réparties sur un nombre de colonnes et de lignes visant une
   * grille approximativement carrée.
   *
   * @param graphics surface graphique de l'image en cours
   * @param model    modèle contenant l'état à dessiner
   */
  private void drawPlay(Graphics2D graphics, Play play) {
    graphics.setColor(BACKGROUND);
    drawScore(graphics, play.model());
    drawControlsButton(graphics);
    var slots = play.model().slots();
    var time = play.model().time();

    // On ne conserve que les jeux dont l'heure d'apparition est atteinte.
    var visibleSlots = slots.stream()
        .filter(slot -> time >= slot.activationTime())
        .toList();

    var n = visibleSlots.size();

    if (n == 0) {
        return;
    }

    var cols = (int) Math.ceil(Math.sqrt(n));
    var rows = (int) Math.ceil((double) n / cols);

    var areaWidth = width - 2 * MARGIN - PADDING;
    var areaHeight = height - HUD_HEIGHT - 2 * MARGIN - PADDING;

    var cellWidth = areaWidth / cols;
    var cellHeight = areaHeight / rows;

    for (var i = 0; i < n; i++) {
        var col = i % cols;
        var row = i / cols;

        var x = MARGIN + col * cellWidth;
        var y = HUD_HEIGHT + MARGIN + row * cellHeight;

        var bounds = new Rectangle(
            x, y,
            cellWidth - PADDING,
            cellHeight - PADDING
        );

        drawSlot(graphics, visibleSlots.get(i), play, bounds);
    }
}

  /**
   * Dessine le temps entier écoulé depuis le début de la partie dans la zone
   * supérieure.
   *
   * @param graphics surface graphique de l'image en cours
   * @param model    modèle fournissant le temps écoulé
   */
  private void drawScore(Graphics2D graphics, Model model) {
    graphics.setColor(Color.WHITE);
    graphics.setFont(graphics.getFont().deriveFont(Font.BOLD, 18f));
    String text = String.format("Temps : " + model.time() + " s");
    graphics.drawString(text, PADDING + MARGIN, 30 + MARGIN);
  }
  
  /** renvoie le rectangle représentant le bouton d'aide. */
  private Rectangle controlsButtonBounds() {
    return new Rectangle(width - 220, 82, 130, 35);
  }
  
  /**
   * Dessine le bouton d'aide.
   *
   * @param graphics surface graphique de l'image en cours
   */
  private void drawControlsButton(Graphics2D graphics) {
    var button = controlsButtonBounds();

    graphics.setColor(Color.WHITE);
    graphics.fillRoundRect(
        button.x, button.y, button.width, button.height, 10, 10
    );

    graphics.setColor(Color.BLACK);
    graphics.setFont(graphics.getFont().deriveFont(Font.BOLD, 14f));
    centerText(graphics, "CONTROLS", button);
  }
  
  /**
   * Vérifie si le bouton d'aide est cliqué.
   */
  @Override
  public void handleInput(Input input) {
      if (input.isMouseClickedIn(controlsButtonBounds())) {
          showControls = !showControls;
      }
  }
  
  /**
   * Dessine une touche sous forme de lettre dans un carré.
   *
   * @param graphics surface graphique de l'image en cours
   * @param key String contenant la touche à dessiner
   * @param x abscisse du carré
   * @param y ordonnée du carré
   */
  private void drawKey(Graphics2D graphics, String key, int x, int y) {
  	int width = key.length() > 1 ? 55 : 30;
    var button = new Rectangle(x, y, width, 30);

    graphics.setColor(Color.WHITE);
    graphics.fillRoundRect(button.x, button.y, button.width, button.height, 5, 5);

    graphics.setColor(Color.BLACK);
    graphics.setStroke(new BasicStroke(1));
    graphics.drawRoundRect(button.x, button.y, button.width, button.height, 5, 5);

    graphics.setFont(graphics.getFont().deriveFont(Font.BOLD, 14f));
    centerText(graphics, key, button);
  }
  
  /**
   * Dessine les touches d'un mini-jeu sous forme de lettres dans des carrés.
   *
   * @param graphics surface graphique de l'image en cours
   * @param game le mini-jeu
   * @param bounds rectangle encadrant le mini-jeu
   */
  private void drawGameControls(Graphics2D graphics, Game game, Rectangle bounds) {
    switch (game) {
      case Collect c -> {
        drawKey(graphics, "Z", bounds.x + 10, bounds.y + 5);
        drawKey(graphics, "Q", bounds.x + 10, bounds.y + 40);
        drawKey(graphics, "S", bounds.x + 45, bounds.y + 40);
        drawKey(graphics, "D", bounds.x + 80, bounds.y + 40);
      }
      case Avoid a -> {
        drawKey(graphics, "←", bounds.x + 10, bounds.y + 5);
        drawKey(graphics, "→", bounds.x + 10, bounds.y + 40);
      }
      case Balance b -> {
        drawKey(graphics, "↑", bounds.x + 10, bounds.y + 5);
        drawKey(graphics, "↓", bounds.x + 10, bounds.y + 40);
      }
      case Jump j -> {
        drawKey(graphics, "SHIFT", bounds.x + 10, bounds.y + 5);
      }
      default -> {}
    }
}
  
  /**
   * Renvoie la couleur de fond du slot en fonction du jeu
   *
   * @param game instance de l'interface Game
   */
  private Color gameBackground(Game game) {
	    return switch (game) {
	        case Balance b -> new Color(254, 188, 188);
	        case Avoid a -> new Color(208, 213, 254);
	        case Collect c -> new Color(195, 238, 185);
	        default -> new Color(40, 42, 54);
	    };
	}
  
  /**
   * Dessine la cellule d'un mini-jeu. Un jeu inactif affiche un compte à rebours
   * ; un jeu actif affiche un contour puis délègue son contenu à la vue
   * spécialisée correspondante.
   *
   * @param graphics surface graphique de l'image en cours
   * @param slot     emplacement contenant le mini-jeu et son état d'activation
   * @param model    modèle utilisé pour calculer le compte à rebours
   * @param bounds   rectangle de la cellule à dessiner
   */
  private void drawSlot(Graphics2D graphics, Slot slot, Play play, Rectangle bounds) {
    graphics.setColor(gameBackground(slot.game()));
    graphics.fillRoundRect(bounds.x, bounds.y, bounds.width, bounds.height, 12, 12);

    if (!slot.active()) {
      var remaining = Math.max(0, slot.activationTime() - play.model().time());
      graphics.setColor(Color.GRAY);
      graphics.setFont(graphics.getFont().deriveFont(Font.PLAIN, 14f));
      centerText(graphics, "Dans " + remaining + " s...", bounds);
      return;
    }

    graphics.setColor(new Color(90, 200, 120));
    graphics.setStroke(new BasicStroke(3));
    graphics.drawRoundRect(bounds.x, bounds.y, bounds.width, bounds.height, 12, 12);

    var inner = new Rectangle(bounds.x + 10, bounds.y + 26, bounds.width - 20, bounds.height - 52);
    play.viewers().view(slot.game()).render(graphics, inner);
    if (showControls) {
      drawGameControls(graphics, slot.game(), bounds);
    }
  }

  /**
   * Dessine un texte horizontalement centré dans un rectangle, à mi-hauteur de
   * celui-ci.
   *
   * @param graphics surface graphique utilisée pour le dessin
   * @param text     texte à afficher
   * @param bounds   rectangle dans lequel centrer le texte
   */
   private static void centerText(Graphics2D graphics, String text, Rectangle bounds) {
    var fm = graphics.getFontMetrics();
    var x = bounds.x + (bounds.width - fm.stringWidth(text)) / 2;
    var y = bounds.y + (bounds.height - fm.getHeight()) / 2 + fm.getAscent();
    graphics.drawString(text, x, y);
  }

private void drawGameOver(Graphics2D graphics, GameOver over) {
	  graphics.setColor(Color.WHITE);  
	  graphics.setFont(graphics.getFont().deriveFont(Font.BOLD, 32f));
	  centerText(graphics, "Perdu :( Score : "+ over.score() + " s", new Rectangle(0,0,width,height));
	  graphics.setFont(graphics.getFont().deriveFont(Font.PLAIN,20f));
	  centerText(graphics, "Espace : rejouer    Echap : quitter", new Rectangle(0,80,width,height));
  }
}  
  
