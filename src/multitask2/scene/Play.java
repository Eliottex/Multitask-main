package multitask2.scene;

import java.util.List;
import java.util.Objects;
import multitask2.playstore.MiniGame;
import multitask2.controller.Input;
import multitask2.model.Model;
import multitask2.view.Viewers;

public final class Play implements Scene {

	private final List<MiniGame> minigames;
	private final Model model;
	private final Viewers viewers;
	
	public Play(List<MiniGame> minigames) {
		this.minigames = List.copyOf(minigames);
		model = new Model();
		viewers = new Viewers();
		super();
		fill();
	}
	
	private void fill() {
		for (var minigame : minigames) {
			var created = minigame.factory().get();
			model.addGame(created.game(), minigame.activationTime());
			viewers.addGame(created.game(), created.view());
		}
		
	}
	
	@Override
	public Scene update(double dt, Input input) {
		Objects.requireNonNull(input);
		if(model.update(dt, input)) {
			return this;
		}
		return new GameOver(model.time(),minigames);
	}
	
	public Model model() {
		return model;
	}
	
	
	public Viewers viewers() {
		return viewers;
	}
	
	
}
