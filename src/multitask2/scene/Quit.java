package multitask2.scene;

import java.util.Objects;
import multitask2.controller.Input;


public record Quit() implements Scene{

	@Override
	public Scene update(double dt, Input input) {
		Objects.requireNonNull(input);
		return this;
	}
}
