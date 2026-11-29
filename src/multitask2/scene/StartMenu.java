package multitask2.scene;

import java.util.List;
import java.util.Objects;
import multitask2.playstore.MiniGame;
import multitask2.controller.Input;
import com.github.forax.zen.KeyboardEvent.Key;

public record StartMenu(List<MiniGame> minigames, int width, int height,Button focusedButton) implements Scene {
	
	public enum Button {
    PLAY,
    QUIT
	}
	
	public StartMenu(List<MiniGame> minigames, int width, int height) {
	    this(minigames, width, height, Button.PLAY);
	}
	
	public StartMenu {
		minigames= List.copyOf(minigames);
	}
	
	@Override
	public Scene update(double dt, Input input) {
		Objects.requireNonNull(input);
		
		var newFocus = focusedButton;
		
		if (input.isKeyJustPressed(Key.LEFT)) {
      newFocus = Button.PLAY;
		}
		if (input.isKeyJustPressed(Key.RIGHT)) {
      newFocus = Button.QUIT;
		}
		if(input.isKeyJustPressed(Key.SPACE) && newFocus == Button.PLAY) {
			return new Play(minigames);
		}
		if(input.isKeyJustPressed(Key.SPACE) && newFocus == Button.QUIT) {
			return new Quit();
		}
		if(input.isKeyJustPressed(Key.ESCAPE)) {
			return new Quit();
		}
		if (input.isMouseClickedIn(StartMenuButtons.play(width, height))) {
      return new Play(minigames);
	  }
	  if (input.isMouseClickedIn(StartMenuButtons.quit(width, height))) {
      return new Quit();
	  }
	  return new StartMenu(minigames, width, height, newFocus);
	}

}
