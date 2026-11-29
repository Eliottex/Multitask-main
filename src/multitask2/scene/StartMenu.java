package multitask2.scene;

import java.util.List;
import java.util.Objects;
import multitask2.playstore.MiniGame;
import multitask2.controller.Input;
import com.github.forax.zen.KeyboardEvent.Key;

public record StartMenu(List<MiniGame> minigames) implements Scene {
	
	public StartMenu {
		minigames= List.copyOf(minigames);
	}
	
	@Override
	public Scene update(double dt, Input input) {
		Objects.requireNonNull(input);
		if(input.isKeyJustPressed(Key.P)) {
			return new Play(minigames);
		}
		if(input.isKeyJustPressed(Key.ESCAPE)) {
			return new Quit();
		}
		return this;
	}

}
