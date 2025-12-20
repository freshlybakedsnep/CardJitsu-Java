To run the project, compile the packages and run the Launcher at src/GUI/

**Changelog:**
#12/5/2025:
- uploaded code to repository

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


#12/7/2025:
- Added font files and refactored code to accomodate fonts.
- Can now go back to Title Screen with a button.
- Added a functional Settings pane.
  - Can now toggle which Power Cards are present in gameplay.
  - Can now control the probability of each individual Power Card variant (and overall likelihood of getting a Power Card).
  - Opening the settings pane will "end" any running round.
- Updated Title Screen visuals:
  - Added a new custom logo.
  - Added buttons for other functions:
    - New Game: starts a new game (resets if a game was in progress prior)
    - Continue Game: resumes a game that was in progress prior (a rather bad implementation of a save state lol).
    - How to Play: shows a panel of rules for the game (not functioning as of now).
    - Settings: shows the Settings pane

#12/8/2025:
- Added a working How to Play tab. No graphics yet, just some haikus (from original game and some of mine) in a book/page mechanism.  
- Refactored code to allow exporting as .jar executable file.
  - it works with Launcher as main class.
- still no TDD cuz yuh.
- (vs. Computer) is definitely scrapped due to some lacking preliminaries.

#12/12/2025:
- redesigned the game's layout and made it more readable.
- UI elements have been updated to make it feel more interactive and pleasing to look at.
- not really much, just more UI changes.

#12/17/2025:
- optimized code to allow faster loading times by cacheing new resized images and loading already resized images.
- a functioning TDD code... finally xD.
- fixed a bug that caused the previous round's power card icon to display to a new round when a normal card was used.
- added more clicks when continuing a game (hiding the current player's deck when returning to menu and requiring to click the start button again)
- renamed "How to Play" to "Tutorial"
  - also added a few updated visuals on it.
- also fixed how some panes are displayed (previous panes are always the same size, updated panes are now sized depending on the pane's contents)
- crying cuz im too lazy to finish the tutorial graphics.

#12/19/2025:
- finished the Tutorial pane
- actually fixed the bug lol, and cleaned a few bits of code all around
- can now be considered finished... yea you cant rename the player's name... scrapped feature unless otherwise.

#12/20/2025:
- added comments and grouped certain classes into modules.
- TDD now separated as its own module.
- Output will can be considered finished.
