package multitask2.view.games;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.util.Objects;
import java.awt.Font;
import multitask2.model.games.Collect.Zone;
import multitask2.model.games.Collect;

public class CollectView implements GameView{
	/** État du mini-jeu d'esquive lu pour produire le dessin. */
  private final Collect collecter;

  /**
   * Crée une vue associée au mini-jeu fourni.
   *
   * @param avoider mini-jeu dont l'état doit être représenté
   * @throws NullPointerException si {@code avoider} est {@code null}
   */
  public CollectView(Collect collecter) {
    Objects.requireNonNull(collecter);
    this.collecter = collecter;
    super();
  }

  /**
   * Dessine le bord droit de l'aire de jeu, la position du joueur et tous les
   * missiles présents. Les coordonnées du modèle sont mises à l'échelle pour
   * tenir dans le rectangle fourni.
   *
   * @param graphics contexte graphique à utiliser
   * @param area     zone disponible pour le dessin
   * @throws NullPointerException si {@code graphics}, le jeu associé ou
   *                              {@code area} est nul
   */
  @Override
  public void render(Graphics2D graphics, Rectangle area) {
    GameView.checkInput(graphics, collecter, area);

    var scaleX = area.width / Collect.WIDTH;
    var scaleY = area.height / Collect.HEIGHT;
    var playerWidth = (int) (Collect.SIZE * scaleX);
    var playerHeight = (int) (Collect.SIZE * scaleY);
    var zoneWidth = (int) (Collect.ZONE_SIZE * scaleX);
    var zoneHeight = (int) (Collect.ZONE_SIZE * scaleY);
    
    for (var zone : collecter.zones()) {
      var zoneX = area.x + (int) (zone.x() * scaleX) - zoneWidth / 2;
      var zoneY = area.y + (int) (zone.y() * scaleY) - zoneHeight / 2;

      graphics.setColor(Color.RED);
      graphics.fillRect(zoneX, zoneY, zoneWidth, zoneHeight);
      
      graphics.setColor(Color.WHITE);
      graphics.setFont(graphics.getFont().deriveFont(Font.BOLD, 14f));

      var countdown = String.valueOf((int) Math.ceil(zone.remainingTime()));

      var textWidth = graphics.getFontMetrics().stringWidth(countdown);
      var textHeight = graphics.getFontMetrics().getAscent();

      graphics.drawString(
          countdown,
          zoneX + (zoneWidth - textWidth) / 2,
          zoneY + (zoneHeight + textHeight) / 2
      );
    }    
    
    var x = area.x + (int) (collecter.x() * scaleX) - playerWidth / 2;
    var y = area.y + (int) (collecter.y() * scaleY) - playerHeight / 2;
    
    graphics.setColor(new Color(51, 128, 32));
    graphics.fillRect(x, y, playerWidth, playerHeight);
    

    
    

     
  }
}
