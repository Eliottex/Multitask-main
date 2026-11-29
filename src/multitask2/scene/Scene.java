package multitask2.scene;

import multitask2.controller.Input;

public sealed interface Scene permits StartMenu, Play, GameOver, Quit {

	Scene update(double dt, Input input);
}
