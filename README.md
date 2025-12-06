To run the project, compile the packages and run the Launcher at src/GUI/

#**Project Updates:**
There's a lot to explain, so here's a TLDR of what's been finished so far and plans until D-Day.


**Core Implementation**
The base game has been finished and is running with the intended functionalities.
-	Card class as the master blueprint for all Card objects.
-	PowerCard interface implemented by PowerCard variants.
    - Additionally, two classes (hasTarget and NumberChange) are created to contain PowerCards that share similar behaviors, with child classes for the variant itself.
-	CardPool class responsible for creating the prototypes (Builder + Factory) and cloning them to be used for gameplay.
-	Player class stores relevant information for gameplay (hand, score, etc.)
    - Nested Classes for tracking scores on each elemental type (ScoreTracker) and GUI element of it (ScoreCard).
-	EventHandler class is responsible for the gameplay and logic.
    - basically the Logic class but adapted with GUI capabilities in mind (waits until button press).


**GUI Implementations**
-	Launcher is simply a separate file solely for launching the game window.
-	MainWindow is an unfinished implementation of a Main Menu Screen (currently only has Play button to proceed to GameplayWindow)
    - has a functioning CLOSE button.
    - set to be unresizeable to not affect the fixed dimensions set up prior.
-	GameplayWindow simply sections for overlaying GUI elements displayed on screen.
-	PlayerField as a container that sections and initializes related GUI elements belonging to each player.
-	InteractiveCard as a functioning GUI element that can be interacted with.
-	Can now hover over PowerCard graphics to show hints about what it does.


**To be implemented:**
- Toggle which PowerCard variants are active
- Customizeable probability for each PowerCard variant to appear.
- Field for userinput to change the player's name prior to starting the game.
- How to play screen detailing rules and information about the game.
- TDD... yes. haha. kept pushing it off until i forgot to do it.


**Uncertain Implementations:**
- the planned A.I./Algorithm (vs. Computer) might be scrapped due to time constraints and lack of experience and knowledge to implement it.
- a system that handles Pausing an ongoing game, return to Main Menu, and Continuing from unfinished game or Starting a new game. (Save States)
