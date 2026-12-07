D&D Dungeon Crawler Game
## Team Information
### Team Members
- Carter Boyce
- Yulu (Emily) Ye
- Valerie Huang
- Darius Fleischmann
---
## Project Description
### Domain

Games & Entertainment

It's an adventure game application based on the Dungeons & Dragons (D&D) game where players build a character, explore a dungeon room by room, fight monsters in simulated turn-based combat, loot items, and see how deep they can get. Progress in the game is saved to players' accounts and a leaderboard ranking all the players.

---
## User Stories
### User Story 1
Create a character: As a player, I want to choose a race and class and create my starting stats, so I can build my own hero.
### User Story 2
Explore: As a player, I want to move between rooms, read descriptions, and pick up items into an inventory, so I can find loot.
### User Story 3
Combat: As a player, I want to fight monsters turn by turn using dice rolls, weapons, and other items in the inventory, so I can survive and progress.
### User Story 4
Save and Complete: As a player, I want to save and load my game and see a leaderboard of deepest floors, so I can come back and compete.

Add login as a shared use case based on the course's login example.

---
## Use Cases
### Use Case 1
• Name: Create a character with a race class, and starting stats.

• Primary actor: Player

• Preconditions: The player is logged in

• Trigger: The player chooses to create a new game after logging in 

• Success outcome: A new character with a defined race, class, and stats is created. The game is ready to start.

• app.CreateCharacterMain success scenario:
```text
1. Player chooses to start a new game
2. System displays the available races and classes for a character
3. Player selects race and class
4. Player chooses to create the character
5. System calculates starting stats based on the character's race and class. 
6. System presents the created character's race, class, and stats.
```

• Extensions:
```text
n/a
```

### Use Case 2
• Name: Explore the Dungeon room by room

• Primary actor: Player

• Preconditions: The player has a character that is standing in a dungeon room and is not in an encounter with monster. The room has one or several items in it that has magical power and is useful in either fighting dragon or improving the character's traits.

• Trigger: The player chooses a direction to move towards a room or an item.

• app.CreateCharacterMain success scenario:

    1.  Player chooses a direction to move.
    
    2.  System finds the room connected in that direction.
    
    3.  System moves the character into that room.
    
    4.  System presents the room's description, its items and its exits.
    
    5.  Player move and chooses to pick up an item.
    
    6.  System shows the description of the item, player choose to save it to their inventory or to drop it.
    
    7.  If the player chooses to save it, system adds the item to player's inventory and removes it from the room.
    
    8.  System presents the updated inventory.
    
    9.  If the player chooses to drop it, nothing happens.
    
• Extensions:

    ◦ 2a. There is no exit in that direction: System shows a message and the character stays in the current room.
    
    ◦ 4a. The room contains a monster: System starts the Combat use case (Use Case 3) and this use case ends.
    
    ◦ 7a. The inventory is full: System tells the player and the item stays in the room. The player can also choose to drop one of the items in their inventory to have this item.
    
• Success outcome: The character is in the chosen room, and any item picked up is in the inventory and no longer in the room.

### Use Case 3
• Name: Fight an Enemy

• Primary actor: Player

• Preconditions:

    -The player has logged in and created a character
    -The character is currently in a dungeon room containing a monster
    -The character and monster both have their healths greater than zero 

• Trigger: The player encounters a monster and chooses to engage in combat.

• Success outcome: The monster is defeated, its defeat is recorded, and the player can continue exploring the dungeon. The character's remaining health and any changes to their inventory are preserved.

• app.CreateCharacterMain success scenario:
```text
  1. The player enters a room with a monster

  2. The system displays the monster's description, health, and combat information.

  3. The system determines which character or monster takes the first turn based on relevant stats of either.

  4. If player is first, the system indicates that it is the player's turn (otherwise refer to relevant steps from 8.).

  5. The player chooses an action, such as attacking with a weapon or using an item from their inventory.

  6. The system calculates the outcome of the player's action using the appropriate dice rolls and character or item stats.

  7. The system updates the monster's health and displays the result of the player's action.

  8. If the monster is still alive, the system begins the monster's turn).

  9. The system determines the outcome of the monster's attack and updates the character's health.

  10. The system displays the result of the monster's action.

  11. The system repeats steps 4–10 until either the monster or the character is defeated.

  12. The system informs the player that the monster has been defeated and allows the player to continue exploring.
```
• Extensions:
```text
  5a: The player chooses to use an item:
      1. The system displays the available items from the player's current inventory.
      2. The player selects an item from the list.
      3. The system applies the item's effect.
      4. The system updates the character's current inventory and relevant attributes.
      5. Combat continues

  6a: The player's attack misses:
      1. The system informs the player that the attack was unsuccessful.
      2. The monster's health remains unchanged and combat continues.

  8a: The monster's attack misses:
      1. The system informs the player that the attack was unsuccessful.
      2. The character's health remains unchanged and combat continues.

  11a: The character's health reaches <=0:
      1. The system informs the player that their character has been defeated.
      2. The system ends the combat encounter.
      3. The system records the character's final progress as a numerical score.
      4. The use case ends.
```
### Use Case 4
• Name: Save and load the game, and view the leaderboard.

• Primary actor: Player

• Preconditions: The player is logged in (shared login use case). To save, the player has a character in a dungeon room and is not in combat. To load, the player has at least one saved game.

• Trigger: The player chooses "Save game", "Load game", or "Leaderboard" from the menu.

• app.CreateCharacterMain success scenario:
```text
1. Player chooses "Save game".
2. System collects the current game state (character stats, inventory, current floor, current room).
3. System stores the game state under the player's account.
4. System compares the player's deepest floor reached with their previous best and updates if it is higher.
5. System confirms the game was saved.
6. Later, the player logs in and chooses "Load game".
7. System retrieves the saved state from the player's account and restores the character, inventory, floor and room.
8. System presents the current room's description, items and exits (as in Use Case 2).
9. Player chooses "Leaderboard".
10. System presents all players ranked by deepest floor reached, highlighting the player's own rank.
```
• Extensions:
```text
1a. The player is in combat: System tells the player they can't save during an encounter, and nothing is saved.
3a. The save fails (for example, a storage error): System shows an error message, and the previous save stays unchanged.
3b. The player already has a saved game: System asks to confirm overwriting it. If the player cancels, nothing changes.
7a. No saved game exists: System tells the player and offers to start a new character (Use Case 1).
10a. No players have a recorded score yet: System shows an empty leaderboard message.
```

---
## Minimal Viable Product (MVP)
| Team Member | MVP Use Case |
|-------------|--------------|
| Valerie | Use Case 1 |
| Emily | Use Case 2 |
| Carter | Use Case 3 |
| Darius | Use Case 4 |
---
## Entities

**Direction** 

• Values: NORTH, SOUTH, EAST, WEST

**Dungeon**

• Instance variables: floorNumber, rooms, currentRoom

• Methods: moveTo(direction), isFloorFinished()

**Item**

• Instance variables: name, description, type (weapon, armor, potion), value

• Methods: getDescription(), getValue()

**Inventory**

• Instance variables: items, maxCapacity

• Methods: addItem(Item), removeItem(Item), isFull(), getItems()

**Room**

• Instance variables: description, exits (directions), item, monster (Not in use case 2 but a room can have monster)

• Methods: getExit(direction), removeItem(Item), monsterPresent()

**Monster**

• Instance variables: name, description, currentHealth, maxHealth, loot

• Methods: takeDamage(int), isAlive(), attack(Character)

**Character**

• Instance variables: TODO ADD THESE
Race, CharacterClass

• Methods: takeDamage(int), isAlive()
getRace(), getCharacterClass(), totalStats()

**Race**

• Instance variables: name, bonuses

• Methods: getName(), getBonuses(), toString()

**CharacterClass**

• Instance variables: name, stats

• Methods: getName(), getBaseStats(), toString()

**Stats**

• Instance variables: strength, dexterity, constitution, intelligence, wisdom, charisma

• Methods: getStrength(), getDexterity(), getConstitution(), getIntelligence(), getWisdom(), getCharisma(), plus(Stats), toString()

**Combat**

• Instance variables: character, monster, currentTurn, isDone

• Methods: startCombat(), executeTurn(), update(), endCombat

---
## API Usage

**API Name:** https://www.dnd5eapi.co/

**Documentation:** [Link]

**How it is used in the program:**

• Used to fetch races, classes, monsters and equipment, which form the contents of the game.

• Invoked from a Data Access Object in the outermost layer, so that the use case interactors do not depend on the API but on an interface only.

---
## Design Diagrams
### UML Class Diagram
<img width="4930" height="8000" alt="image" src="https://github.com/user-attachments/assets/55748696-5cd8-4870-9d8f-8f844130a58c" />

### Sequence Diagrams

Use case 1:
<img width="2384" height="1170" alt="image" src="https://github.com/user-attachments/assets/e82c0ba4-ba52-4add-8d24-0ba062fc6f9b" />
Use case 2: 
<img width="1130" height="1002" alt="image" src="https://github.com/user-attachments/assets/0ad05e10-93a0-4a55-a8a6-2d82aa4d2165" />
Use case 3:
<img width="2012" height="3786" alt="image" src="https://github.com/user-attachments/assets/e4fbf4b8-2571-4709-a124-92595169c247" />
Use case 4:
<img width="2654" height="3980" alt="image" src="https://github.com/user-attachments/assets/767b96f5-8a22-40c6-a4f5-6ff9f6e54975" />


---
## How to Run
1. Open the project in IntelliJ.
2. Run `src/main/java/app/GameMain.java`.
3. Sign up, log in, create a character, and start exploring.
   - Move with North / South / East / West.
   - Examine items to pick them up.
   - Attack monsters in combat.
   - Take the stairs to go deeper.
4. Click **Exit game** to save. Log in again to continue where you left off.
Progress is saved in `users.csv` and `saves.csv`.
---
## Notes
Dungeon map so far:
<img width="1198" height="1162" alt="image" src="https://github.com/user-attachments/assets/9679d0ba-b4d5-40f9-b702-9608971dd585" />


