package multitask2.playstore;

import java.util.Objects;
import multitask2.model.Game;
import multitask2.view.games.GameView;


public record GameAndView(Game game, GameView view) {

	public GameAndView {
		Objects.requireNonNull(game);
		Objects.requireNonNull(view);
	}
}
