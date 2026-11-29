package multitask2.playstore;

import java.util.Objects;
import java.util.function.Function;
import java.util.function.Supplier;
import multitask2.model.Game;
import multitask2.view.games.GameView;

public record MiniGame(Supplier <GameAndView> factory, int activationTime) {

	public MiniGame{
		Objects.requireNonNull(factory);
		if(activationTime < 0) {
			throw new IllegalArgumentException("activationTime<0");
		}
	}
	
	public static <G extends Game> MiniGame of(Supplier<G> game, Function<G, GameView> view, int activationTime) {
		Objects.requireNonNull(game);
		Objects.requireNonNull(view);
		return new MiniGame(()-> { 
			var g= game.get();
			return new GameAndView(g, view.apply(g));
		}, activationTime);
	}
	
}
