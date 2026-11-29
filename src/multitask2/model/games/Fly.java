package multitask2.model.games;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import com.github.forax.zen.KeyboardEvent.Key;

import multitask2.controller.Input;
import multitask2.model.Game;

public final class Fly implements Game {
	
	public static final double WIDTH = 100;
	public static final double HEIGHT = 20;
	public static final double PLAYER_SIZE = 2;
	public static final double PLAYER_X = 20;
	public static final double COLUMN_WIDTH = 4;
	private static final double VERTICAL_SPEED = 15;
	private static final double MAX_LENGTH = 8;
	private static final double BASE_INTERVAL = 1.8;
	private static final double MIN_LENGTH = 2;
	private static final double BASE_SPEED = 30;
	private static final double MAX_SPEED = 90;
	
	
	public enum Direction {
		UP,
		DOWN;
		
	}
	
	public record Column(double x, double length, Direction direction) {
		
		public Column {
			if (length <= 0) {
				throw new IllegalArgumentException("length <=0");
			}
		}
		private Column move(double dx) {
			return new Column(x-dx, length, direction);
		}
		
		private boolean hits(double playerY) {
			var overlapX = x < PLAYER_X + PLAYER_SIZE / 2 && PLAYER_X - PLAYER_SIZE / 2 < x+ COLUMN_WIDTH;
			var overlapY = direction == Direction.UP ? playerY < length : playerY + PLAYER_SIZE > HEIGHT - length;
		    return overlapX && overlapY;
		}
	}
	
	private double pos_y;
	private final List<Column> columns;
	private double spawnTimer;
	private final Random random; 
	
	
	public Fly() {
		
		pos_y = HEIGHT / 2;
		columns = new ArrayList<>();
		spawnTimer = 1;
		random = new Random();
		super();
	}
	
	@Override
	public boolean update(double dt, Input input, double difficulty) {
		Game.checkInput(dt, input, difficulty);
		movePlayer(dt, input);
		scroll(dt, difficulty);
		spawnColumns(dt,difficulty);
		return columns.stream().noneMatch(c->c.hits(pos_y));
	}
	
	private void spawnColumns(double dt,double difficulty) {
		spawnTimer -= dt;
		if(spawnTimer <= 0) {
			var length = MIN_LENGTH + random.nextDouble() * (MAX_LENGTH - MIN_LENGTH);
			var direction = random.nextBoolean() ? Direction.UP : Direction.DOWN;
			columns.add(new Column(WIDTH, length,direction));
			spawnTimer = Math.max(0.9, BASE_INTERVAL - difficulty * 0.1) + random.nextDouble() * 0.5;
		}
	}
	
	private void movePlayer(double dt, Input input) {
		var dir= input.isKeyDown(Key.SPACE) ? 1 : -1;
		pos_y = Math.max(0, Math.min(HEIGHT - PLAYER_SIZE, pos_y + dir * VERTICAL_SPEED * dt));
	}
	
	private void scroll(double dt, double difficulty) {
		var dx = speed(difficulty) * dt;
		columns.replaceAll(c-> c.move(dx));
		columns.removeIf(c-> c.x + COLUMN_WIDTH < 0);
	}
	
	private static double speed(double difficulty) {
		return Math.min(MAX_SPEED, BASE_SPEED + difficulty * 4);
	}
	
	public double playerY() {
		return pos_y;
	}
	
	public List<Column> columns(){
		return Collections.unmodifiableList(columns);
	}

}




















