package multitask2.scene;

import multitask2.controller.Input;

public sealed interface Scene permits Play, GameOver, Quit {

	Scene update(double dt, Input input);
}
