package multitask2.model.games;

import multitask2.controller.Input;
import multitask2.model.Game;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

import com.github.forax.zen.KeyboardEvent.Key;

/**
 * Mini-jeu de collecte : le joueur déplace un carré vert et
 * atteint des zones déterminées.
 *
 * <p>
 * La cadence d'apparition des zones augmentent avec la
 * difficulté.
 * </p>
 */
public final class Collect implements Game {

  /** Abscisse du bord droit de l'aire de jeu dans les coordonnées du modèle. */
  public static final double WIDTH = 100;
  /** Ordonnée du bord haut de l'aire de jeu dans les coordonnées du modèle. */
  public static final double HEIGHT = 100;
  /** Taille du carré deplacé. */
  public static final double SIZE = 5;
  /** Vitesse de déplacement du joueur, en unités par seconde. */
  private static final double SPEED = 20;
  /** Abscisse du joueur. */
  private double x ;
  /** Ordonnée du joueur. */
  private double y ;   
  /** Taille des carrés à collecter. */
  public static final double ZONE_SIZE = SIZE * 2;
  /** Durée de vie des zones, en secondes. */
  private static final double ZONE_DURATION = 10;
  /** Temps entre chaque apparition d'une zone, en secondes. */
  private static final double SPAWN_INTERVAL = 3;
  /** List contenant les zones non-collectées. */
  private final ArrayList<Zone> zones = new ArrayList<>();
  /** Générateur utilisé pour choisir aléatoirement la position des zones. */
  private final Random random = new Random();
  /** Timer utilisé pour gérer l'apparition des zones. */
  private double spawnTimer = SPAWN_INTERVAL;
  
  /**
   * Zone apparaissant avec un compte à rebours.
   *
   * @param x   position horizontale de la zone dans les coordonnées du modèle
   * @param y   position vericale de la zone dans les coordonnées du modèle
   * @param remainingTime temps restant au décompte
   */
  public static final class Zone {
    private final double x;
    private final double y;
    private double remainingTime = ZONE_DURATION;

    private Zone(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public double x() {
        return x;
    }

    public double y() {
        return y;
    }

    public double remainingTime() {
        return remainingTime;
    }
}
  
    /**
   * Crée le jeu avec le joueur au centre de la zone.
   */
  public Collect() {
  	x = WIDTH / 2;
    y = HEIGHT / 2;
    super();
  }

  /**
   * Traite les déplacements du joueur.
   *
   * @param dt         durée du pas de simulation, en secondes
   * @param input      état des entrées clavier
   * @param difficulty niveau de difficulté global
   * @return {@code true} si aucun missile n'a atteint le bord droit sur la rangée
   *         du joueur, {@code false} en cas de collision
   * @throws IllegalArgumentException si {@code dt} ou {@code difficulty} est
   *                                  négatif
   * @throws NullPointerException     si {@code input} est {@code null}
   */
  @Override
  public boolean update(double dt, Input input, double difficulty) {
    Game.checkInput(dt, input, difficulty);
    readInput(dt, input);
    spawnTimer -= dt;
    if (spawnTimer <= 0) {
      spawnZone();
      spawnTimer += SPAWN_INTERVAL;
    }
    
    var iterator = zones.iterator();
    
    while (iterator.hasNext()) {
      var zone = iterator.next();
      if (touchesZone(zone)) {
          iterator.remove();
          continue;
      }
      zone.remainingTime -= dt;
      if (zone.remainingTime <= 0) {
          return false;
      }
    }
    return true;
  }

  /**
   * Déplace le joueur avec ZQSD
   *
   * @param durée du pas de simulation, en secondes
   * @param input état des entrées clavier
   */
  private void readInput(double dt, Input input) {
    double dx = (input.isKeyDown(Key.D) ? 1 : 0)
  				- (input.isKeyDown(Key.Q) ? 1 : 0);
	
		double dy = (input.isKeyDown(Key.S) ? 1 : 0)
		        - (input.isKeyDown(Key.Z) ? 1 : 0);
		
		var length = Math.hypot(dx, dy);
		if (length != 0) {
		  dx /= length;
		  dy /= length;
		}
		
		x += dx * SPEED * dt;
		y += dy * SPEED * dt;
		var halfSize = SIZE / 2;
		x = Math.max(halfSize, Math.min(WIDTH - halfSize, x));
		y = Math.max(halfSize, Math.min(HEIGHT - halfSize, y));
		IO.println(
			    "Z=" + input.isKeyDown(Key.Z) +
		" Q=" + input.isKeyDown(Key.Q) +
		" S=" + input.isKeyDown(Key.S) +
		" D=" + input.isKeyDown(Key.D) + x + y
		);
	}

  /**
   * Fais apparaitre une zone
   */
  private void spawnZone() {
    var halfSize = ZONE_SIZE / 2;

    var x = random.nextDouble(halfSize, WIDTH - halfSize);
    var y = random.nextDouble(halfSize, HEIGHT - halfSize);

    zones.add(new Zone(x, y));
}
  
  /**
   * Détecte si le joueur est entré en contact avec une zone.
   *
   * @return {@code false} si le joeuur n'a pas touché la zone ; {@code true} sinon
   */
  private boolean touchesZone(Zone zone) {
    var distanceX = Math.abs(x - zone.x);
    var distanceY = Math.abs(y - zone.y);

    var collisionDistance = (SIZE + ZONE_SIZE) / 2;

    return distanceX <= collisionDistance
        && distanceY <= collisionDistance;
}
  
  
  /** @return l'abscisse du joueur */
  public double x() {
      return x;
  }

  /** @return l'ordonée du joueur */
  public double y() {
      return y;
  }
  
  /** @return la liste des zones non-collectées*/
  public List<Zone> zones() {
    return List.copyOf(zones);
  }
  
  /*
  private boolean checkBorder() {
  	if (missiles.stream().anyMatch(m ->
	    m.row == row &&
	    ((m.direction == Direction.RIGHT && m.x >= MIDDLE) || (m.direction == Direction.LEFT && m.x <= MIDDLE)))) {
	    return false;
  	}
	
	missiles.removeIf(m ->
	    (m.direction == Direction.RIGHT && m.x >= MIDDLE) || (m.direction == Direction.LEFT && m.x <= MIDDLE));
	return true;
	}*/


  
}