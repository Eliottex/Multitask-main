package multitask2.view.games;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.util.Objects;

import multitask2.model.games.Jump;

public final class JumpView implements GameView {
	
	private static final Color GROUND = new Color(120, 120, 140);
	private static final Color HOLE = new Color(40, 42, 54);
	private static final Color PLAYER = new Color(90, 200, 220);
	private static final double GROUND_LEVEL = 0.75;
	
	private final Jump jump;
	

	public JumpView(Jump jump) {
		this.jump = Objects.requireNonNull(jump);
		super();
	}
	
	@Override
	public void render(Graphics2D graphics, Rectangle area) {
		GameView.checkInput(graphics, jump, area);
		var scale = area.width / Jump.WIDTH;
		var groundY = area.y + (int)(area.height * GROUND_LEVEL);
		graphics.setColor(GROUND);
		graphics.fillRect(area.x, groundY, area.width, area.y + area.height - groundY);
		drawHoles(graphics,area,groundY,scale);
		drawPlayer(graphics, area, groundY, scale);
	}
	
	private void drawHoles(Graphics2D graphics, Rectangle area, int groundY, double scale) {
		graphics.setColor(HOLE);
		for(var hole : jump.holes()) {
			var left = Math.max(0, hole.x());
			var right = Math.min(Jump.WIDTH,  hole.x()+ hole.width());
			if(right > left) {
				graphics.fillRect(area.x + (int)(left * scale), groundY, (int)((right - left) * scale), area.y + area.height - groundY);
			}
		}
	}
	
	private void drawPlayer(Graphics2D graphics, Rectangle area, int groundY, double scale) {
		var size = (int)(Jump.PLAYER_SIZE * scale);
		var x = area.x + (int)(Jump.PLAYER_X*scale) - size/2;
		var y = groundY - size - (int)(jump.height() * scale);
		graphics.setColor(PLAYER);
		graphics.fillRect(x,  y,  size,  size);
	}
}
























