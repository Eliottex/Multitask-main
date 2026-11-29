package multitask2.model.games;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import com.github.forax.zen.KeyboardEvent.Key;

import multitask2.controller.Input;
import multitask2.model.Game;

public final class Jump implements Game {

	public static final double WIDTH = 100; 
	public static final double PLAYER_X = 20; 
	public static final double PLAYER_SIZE = 4;
	private static final double GRAVITY = 200;
	private static final double JUMP_SPEED = 60;
	private static final double BASE_SPEED = 30;
	private static final double MAX_SPEED = 90;
	private static final double BASE_INTERVAL = 1.8;
	private static final double MIN_HOLE = 6;
	private static final double MAX_HOLE = 10;
	
	public record Hole(double x, double width) {
		public Hole {
			if(width <= 0 ) {
				throw new IllegalArgumentException("width <= 0");
			}
		}
		private Hole moveLeft(double dx) {
			return new Hole(x -dx, width);
		}
		
		private boolean contains(double px) {
			return px > x && px < x + width;
		}
	}
	
	private double height;
	private double verticalSpeed;
	private final List<Hole> holes;
	private double spawnTimer;
	private final Random random;
	
	//prepare une partie vide
	public Jump() {
		holes = new ArrayList<>();
		spawnTimer = 1.5;
		random= new Random();
		super();
	}
	
	//update l'ecran tant que la partie est en cours (isFalling())
	@Override
	public boolean update(double dt, Input input, double difficulty) {
		Game.checkInput(dt, input, difficulty);
		jumpIfRequested(input);
		applyGravity(dt);
		scroll(dt, difficulty);
		spawnHoles(dt,difficulty);
		return !isFalling();
	}
	
	//verifie si maj est enfoncée et si oui et si le joueuer est au sol on lui donne une vitesse verticale pour sauter 
	private void jumpIfRequested(Input input) {
		if(height==0 && input.isKeyDown(Key.SHIFT)) {
			verticalSpeed = JUMP_SPEED;
		}
	}
	
	//physique du saut 
	private void applyGravity(double dt) {
		verticalSpeed -= GRAVITY * dt;
		height= Math.max(0,  height+ verticalSpeed*dt);
		if(height==0) {
			verticalSpeed=0;
		}
	}
	
	//fait anavancer le monde 
	private void scroll(double dt, double difficulty) {
		var dx = speed(difficulty) * dt;
		holes.replaceAll(h-> h.moveLeft(dx));
		holes.removeIf(h-> h.x + h.width< 0);
	}
	
	
	//cree un trou a droite de l'ecran avec une largeur tirée au hasard 
	private void spawnHoles(double dt,double difficulty) {
		spawnTimer -= dt;
		if(spawnTimer <= 0) {
			var width = MIN_HOLE + random.nextDouble() * (MAX_HOLE - MIN_HOLE);
			holes.add(new Hole(WIDTH, width));
			spawnTimer = Math.max(0.9, BASE_INTERVAL - difficulty * 0.1) + random.nextDouble() * 0.5;
		}
	}
	
	//verifie si le joueuer a perdu ou pas
	private boolean isFalling() {
		return height == 0 && holes.stream().anyMatch(h -> h.contains(PLAYER_X));
	}
	
	//vitesse de defilement 
	private static double speed(double difficulty) {
		return Math.min(MAX_SPEED, BASE_SPEED + difficulty * 4);
	}
	
	public double height() {
		return height;
	}
	
	public List<Hole> holes(){
		return Collections.unmodifiableList(holes);
		}
	
	

}





















