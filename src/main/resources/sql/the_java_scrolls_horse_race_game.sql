CREATE DATABASE if NOT EXISTS the_java_scrolls_horse_race_game;

USE the_java_scrolls_horse_race_game;

CREATE TABLE if NOT EXISTS Game (
   game_id INT AUTO_INCREMENT PRIMARY KEY,
   is_race_active BOOLEAN NOT NULL,
   current_turn INT NOT NULL,
   last_drawn_card VARCHAR(20),
   pot INT NOT NULL
);

CREATE TABLE if NOT EXISTS GameBoard (
   game_id INT,
   horse_index INT NOT NULL,
   position INT NOT NULL,
   PRIMARY KEY (game_id, horse_index),
   FOREIGN KEY (game_id) REFERENCES Game(game_id) ON DELETE CASCADE ON UPDATE CASCADE
);

CREATE TABLE if NOT EXISTS DrawnCards (
   game_id INT,
   card_code VARCHAR(20) NOT NULL,
   PRIMARY KEY (game_id, card_code),
   FOREIGN KEY (game_id) REFERENCES Game(game_id) ON DELETE CASCADE ON UPDATE CASCADE
);

CREATE TABLE if NOT EXISTS Player (
	game_id INT,
	player_position INT NOT NULL,
	player_name VARCHAR(15) NOT NULL,
	amount_bet INT,
	card_code_bet VARCHAR(20),
	bankroll INT NOT NULL,
	is_human BOOLEAN NOT NULL,
	active BOOLEAN NOT NULL,
	PRIMARY KEY (player_position, game_id),
	FOREIGN KEY (game_id) REFERENCES Game(game_id) ON DELETE CASCADE ON UPDATE CASCADE
);