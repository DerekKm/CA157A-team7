-- This script is used to add real media, it is optional as main schema DB table is already populated with sample entries.
-- Simply run this file and extract the cover images zip within this repository in submission files
-- Didnt include cover images in public repository due to possible copyright (but it is allowed for private use)
USE samepage;
SET @old_safe_updates = @@SQL_SAFE_UPDATES;
SET SQL_SAFE_UPDATES = 0;
START TRANSACTION;

-- Dragon Ball Z
INSERT INTO media (title, media_type, creator, series, description, release_year, cover_image_url, total_seasons, genre)
SELECT 'Dragon Ball Z', 'animated_show', 'Toei Animation', 'Dragon Ball Z', 'Goku and his allies defend Earth from increasingly powerful enemies.', '1989', '/covers/dragon-ball-z-animated-show.jpg', 9, 'Anime'
FROM DUAL WHERE NOT EXISTS (SELECT media_id FROM media WHERE title = 'Dragon Ball Z' AND media_type = 'animated_show');
UPDATE media SET cover_image_url = '/covers/dragon-ball-z-animated-show.jpg' WHERE title = 'Dragon Ball Z' AND media_type = 'animated_show';

-- Bleach
INSERT INTO media (title, media_type, creator, series, description, release_year, cover_image_url, total_seasons, genre)
SELECT 'Bleach', 'animated_show', 'Studio Pierrot', 'Bleach', 'A teenager gains Soul Reaper powers and protects the living world.', '2004', '/covers/bleach-animated-show.jpg', 16, 'Anime'
FROM DUAL WHERE NOT EXISTS (SELECT media_id FROM media WHERE title = 'Bleach' AND media_type = 'animated_show');
UPDATE media SET cover_image_url = '/covers/bleach-animated-show.jpg' WHERE title = 'Bleach' AND media_type = 'animated_show';

-- Code Geass
INSERT INTO media (title, media_type, creator, series, description, release_year, cover_image_url, total_seasons, genre)
SELECT 'Code Geass', 'animated_show', 'Sunrise', 'Code Geass', 'An exiled prince gains a mysterious power and leads a rebellion.', '2006', '/covers/code-geass-animated-show.jpg', 2, 'Anime'
FROM DUAL WHERE NOT EXISTS (SELECT media_id FROM media WHERE title = 'Code Geass' AND media_type = 'animated_show');
UPDATE media SET cover_image_url = '/covers/code-geass-animated-show.jpg' WHERE title = 'Code Geass' AND media_type = 'animated_show';

-- Frieren: Beyond Journey's End
INSERT INTO media (title, media_type, creator, series, description, release_year, cover_image_url, total_seasons, genre)
SELECT 'Frieren: Beyond Journey''s End', 'animated_show', 'Madhouse', 'Frieren: Beyond Journey''s End', 'An elven mage reflects on friendship and the passage of time.', '2023', '/covers/frieren-beyond-journey-s-end-animated-show.jpg', 1, 'Fantasy'
FROM DUAL WHERE NOT EXISTS (SELECT media_id FROM media WHERE title = 'Frieren: Beyond Journey''s End' AND media_type = 'animated_show');
UPDATE media SET cover_image_url = '/covers/frieren-beyond-journey-s-end-animated-show.jpg' WHERE title = 'Frieren: Beyond Journey''s End' AND media_type = 'animated_show';

-- Hunter x Hunter
INSERT INTO media (title, media_type, creator, series, description, release_year, cover_image_url, total_seasons, genre)
SELECT 'Hunter x Hunter', 'animated_show', 'Madhouse', 'Hunter x Hunter', 'Gon becomes a Hunter while searching for his father.', '2011', '/covers/hunter-x-hunter-animated-show.jpg', 1, 'Anime'
FROM DUAL WHERE NOT EXISTS (SELECT media_id FROM media WHERE title = 'Hunter x Hunter' AND media_type = 'animated_show');
UPDATE media SET cover_image_url = '/covers/hunter-x-hunter-animated-show.jpg' WHERE title = 'Hunter x Hunter' AND media_type = 'animated_show';

-- Gintama
INSERT INTO media (title, media_type, creator, series, description, release_year, cover_image_url, total_seasons, genre)
SELECT 'Gintama', 'animated_show', 'Sunrise', 'Gintama', 'An odd-jobs samurai navigates an alien-occupied Edo.', '2006', '/covers/gintama-animated-show.jpg', 1, 'Anime'
FROM DUAL WHERE NOT EXISTS (SELECT media_id FROM media WHERE title = 'Gintama' AND media_type = 'animated_show');
UPDATE media SET cover_image_url = '/covers/gintama-animated-show.jpg' WHERE title = 'Gintama' AND media_type = 'animated_show';

-- Neon Genesis Evangelion
INSERT INTO media (title, media_type, creator, series, description, release_year, cover_image_url, total_seasons, genre)
SELECT 'Neon Genesis Evangelion', 'animated_show', 'Gainax', 'Neon Genesis Evangelion', 'Teenagers pilot giant biomechanical machines to defend humanity.', '1995', '/covers/neon-genesis-evangelion-animated-show.jpg', 1, 'Anime'
FROM DUAL WHERE NOT EXISTS (SELECT media_id FROM media WHERE title = 'Neon Genesis Evangelion' AND media_type = 'animated_show');
UPDATE media SET cover_image_url = '/covers/neon-genesis-evangelion-animated-show.jpg' WHERE title = 'Neon Genesis Evangelion' AND media_type = 'animated_show';

-- Steins;Gate
INSERT INTO media (title, media_type, creator, series, description, release_year, cover_image_url, total_seasons, genre)
SELECT 'Steins;Gate', 'animated_show', 'White Fox', 'Steins;Gate', 'A group of friends discovers a way to alter the past.', '2011', '/covers/steins-gate-animated-show.jpg', 1, 'Science Fiction'
FROM DUAL WHERE NOT EXISTS (SELECT media_id FROM media WHERE title = 'Steins;Gate' AND media_type = 'animated_show');
UPDATE media SET cover_image_url = '/covers/steins-gate-animated-show.jpg' WHERE title = 'Steins;Gate' AND media_type = 'animated_show';

-- Cowboy Bebop
INSERT INTO media (title, media_type, creator, series, description, release_year, cover_image_url, total_seasons, genre)
SELECT 'Cowboy Bebop', 'animated_show', 'Sunrise', 'Cowboy Bebop', 'Bounty hunters travel the solar system in search of their next job.', '1998', '/covers/cowboy-bebop-animated-show.jpg', 1, 'Science Fiction'
FROM DUAL WHERE NOT EXISTS (SELECT media_id FROM media WHERE title = 'Cowboy Bebop' AND media_type = 'animated_show');
UPDATE media SET cover_image_url = '/covers/cowboy-bebop-animated-show.jpg' WHERE title = 'Cowboy Bebop' AND media_type = 'animated_show';

-- Death Note
INSERT INTO media (title, media_type, creator, series, description, release_year, cover_image_url, total_seasons, genre)
SELECT 'Death Note', 'animated_show', 'Madhouse', 'Death Note', 'A student discovers a supernatural notebook and faces a brilliant detective.', '2006', '/covers/death-note-animated-show.jpg', 1, 'Anime'
FROM DUAL WHERE NOT EXISTS (SELECT media_id FROM media WHERE title = 'Death Note' AND media_type = 'animated_show');
UPDATE media SET cover_image_url = '/covers/death-note-animated-show.jpg' WHERE title = 'Death Note' AND media_type = 'animated_show';

-- Mob Psycho 100
INSERT INTO media (title, media_type, creator, series, description, release_year, cover_image_url, total_seasons, genre)
SELECT 'Mob Psycho 100', 'animated_show', 'Bones', 'Mob Psycho 100', 'A young psychic seeks an ordinary life while learning to manage his powers.', '2016', '/covers/mob-psycho-100-animated-show.jpg', 3, 'Anime'
FROM DUAL WHERE NOT EXISTS (SELECT media_id FROM media WHERE title = 'Mob Psycho 100' AND media_type = 'animated_show');
UPDATE media SET cover_image_url = '/covers/mob-psycho-100-animated-show.jpg' WHERE title = 'Mob Psycho 100' AND media_type = 'animated_show';

-- Fullmetal Alchemist: Brotherhood
INSERT INTO media (title, media_type, creator, series, description, release_year, cover_image_url, total_seasons, genre)
SELECT 'Fullmetal Alchemist: Brotherhood', 'animated_show', 'Bones', 'Fullmetal Alchemist: Brotherhood', 'Two brothers search for a way to restore what they lost through alchemy.', '2009', '/covers/fullmetal-alchemist-brotherhood-animated-show.jpg', 1, 'Fantasy'
FROM DUAL WHERE NOT EXISTS (SELECT media_id FROM media WHERE title = 'Fullmetal Alchemist: Brotherhood' AND media_type = 'animated_show');
UPDATE media SET cover_image_url = '/covers/fullmetal-alchemist-brotherhood-animated-show.jpg' WHERE title = 'Fullmetal Alchemist: Brotherhood' AND media_type = 'animated_show';

-- Psycho-Pass
INSERT INTO media (title, media_type, creator, series, description, release_year, cover_image_url, total_seasons, genre)
SELECT 'Psycho-Pass', 'animated_show', 'Production I.G', 'Psycho-Pass', 'Investigators work in a society that measures criminal potential.', '2012', '/covers/psycho-pass-animated-show.jpg', 3, 'Science Fiction'
FROM DUAL WHERE NOT EXISTS (SELECT media_id FROM media WHERE title = 'Psycho-Pass' AND media_type = 'animated_show');
UPDATE media SET cover_image_url = '/covers/psycho-pass-animated-show.jpg' WHERE title = 'Psycho-Pass' AND media_type = 'animated_show';

-- Mobile Suit Gundam 00
INSERT INTO media (title, media_type, creator, series, description, release_year, cover_image_url, total_seasons, genre)
SELECT 'Mobile Suit Gundam 00', 'animated_show', 'Sunrise', 'Mobile Suit Gundam 00', 'Pilots of advanced mobile suits intervene in global conflicts.', '2007', '/covers/mobile-suit-gundam-00-animated-show.jpg', 2, 'Science Fiction'
FROM DUAL WHERE NOT EXISTS (SELECT media_id FROM media WHERE title = 'Mobile Suit Gundam 00' AND media_type = 'animated_show');
UPDATE media SET cover_image_url = '/covers/mobile-suit-gundam-00-animated-show.jpg' WHERE title = 'Mobile Suit Gundam 00' AND media_type = 'animated_show';

-- 86 Eighty-Six
INSERT INTO media (title, media_type, creator, series, description, release_year, cover_image_url, total_seasons, genre)
SELECT '86 Eighty-Six', 'animated_show', 'A-1 Pictures', '86 Eighty-Six', 'A military unit fights a war concealed from the wider population.', '2021', '/covers/86-eighty-six-animated-show.jpg', 1, 'Science Fiction'
FROM DUAL WHERE NOT EXISTS (SELECT media_id FROM media WHERE title = '86 Eighty-Six' AND media_type = 'animated_show');
UPDATE media SET cover_image_url = '/covers/86-eighty-six-animated-show.jpg' WHERE title = '86 Eighty-Six' AND media_type = 'animated_show';

-- Attack on Titan
INSERT INTO media (title, media_type, creator, series, description, release_year, cover_image_url, total_seasons, genre)
SELECT 'Attack on Titan', 'animated_show', 'Wit Studio / MAPPA', 'Attack on Titan', 'Humanity fights for survival behind massive walls.', '2013', '/covers/attack-on-titan-animated-show.jpg', 4, 'Anime'
FROM DUAL WHERE NOT EXISTS (SELECT media_id FROM media WHERE title = 'Attack on Titan' AND media_type = 'animated_show');
UPDATE media SET cover_image_url = '/covers/attack-on-titan-animated-show.jpg' WHERE title = 'Attack on Titan' AND media_type = 'animated_show';

-- Vinland Saga
INSERT INTO media (title, media_type, creator, series, description, release_year, cover_image_url, total_seasons, genre)
SELECT 'Vinland Saga', 'animated_show', 'Wit Studio / MAPPA', 'Vinland Saga', 'A young Viking confronts revenge and the meaning of peace.', '2019', '/covers/vinland-saga-animated-show.jpg', 2, 'Anime'
FROM DUAL WHERE NOT EXISTS (SELECT media_id FROM media WHERE title = 'Vinland Saga' AND media_type = 'animated_show');
UPDATE media SET cover_image_url = '/covers/vinland-saga-animated-show.jpg' WHERE title = 'Vinland Saga' AND media_type = 'animated_show';

-- Breaking Bad
INSERT INTO media (title, media_type, creator, series, description, release_year, cover_image_url, total_seasons, genre)
SELECT 'Breaking Bad', 'tv_show', 'Vince Gilligan', 'Breaking Bad', 'A chemistry teacher enters the criminal underworld.', '2008', '/covers/breaking-bad-tv-show.jpg', 5, 'Drama'
FROM DUAL WHERE NOT EXISTS (SELECT media_id FROM media WHERE title = 'Breaking Bad' AND media_type = 'tv_show');
UPDATE media SET cover_image_url = '/covers/breaking-bad-tv-show.jpg' WHERE title = 'Breaking Bad' AND media_type = 'tv_show';

-- Better Call Saul
INSERT INTO media (title, media_type, creator, series, description, release_year, cover_image_url, total_seasons, genre)
SELECT 'Better Call Saul', 'tv_show', 'Vince Gilligan / Peter Gould', 'Better Call Saul', 'A struggling lawyer transforms into the infamous Saul Goodman.', '2015', '/covers/better-call-saul-tv-show.jpg', 6, 'Drama'
FROM DUAL WHERE NOT EXISTS (SELECT media_id FROM media WHERE title = 'Better Call Saul' AND media_type = 'tv_show');
UPDATE media SET cover_image_url = '/covers/better-call-saul-tv-show.jpg' WHERE title = 'Better Call Saul' AND media_type = 'tv_show';

-- The Sopranos
INSERT INTO media (title, media_type, creator, series, description, release_year, cover_image_url, total_seasons, genre)
SELECT 'The Sopranos', 'tv_show', 'David Chase', 'The Sopranos', 'A mob boss balances family life and organized crime.', '1999', '/covers/the-sopranos-tv-show.jpg', 6, 'Drama'
FROM DUAL WHERE NOT EXISTS (SELECT media_id FROM media WHERE title = 'The Sopranos' AND media_type = 'tv_show');
UPDATE media SET cover_image_url = '/covers/the-sopranos-tv-show.jpg' WHERE title = 'The Sopranos' AND media_type = 'tv_show';

-- The Wire
INSERT INTO media (title, media_type, creator, series, description, release_year, cover_image_url, total_seasons, genre)
SELECT 'The Wire', 'tv_show', 'David Simon', 'The Wire', 'An ensemble drama explores the institutions of Baltimore.', '2002', '/covers/the-wire-tv-show.jpg', 5, 'Drama'
FROM DUAL WHERE NOT EXISTS (SELECT media_id FROM media WHERE title = 'The Wire' AND media_type = 'tv_show');
UPDATE media SET cover_image_url = '/covers/the-wire-tv-show.jpg' WHERE title = 'The Wire' AND media_type = 'tv_show';

-- Chernobyl
INSERT INTO media (title, media_type, creator, series, description, release_year, cover_image_url, total_seasons, genre)
SELECT 'Chernobyl', 'tv_show', 'Craig Mazin', 'Chernobyl', 'A miniseries follows the aftermath of the 1986 nuclear disaster.', '2019', '/covers/chernobyl-tv-show.jpg', 1, 'Drama'
FROM DUAL WHERE NOT EXISTS (SELECT media_id FROM media WHERE title = 'Chernobyl' AND media_type = 'tv_show');
UPDATE media SET cover_image_url = '/covers/chernobyl-tv-show.jpg' WHERE title = 'Chernobyl' AND media_type = 'tv_show';

-- Game of Thrones
INSERT INTO media (title, media_type, creator, series, description, release_year, cover_image_url, total_seasons, genre)
SELECT 'Game of Thrones', 'tv_show', 'David Benioff / D. B. Weiss', 'Game of Thrones', 'Noble houses compete for control of a fictional kingdom.', '2011', '/covers/game-of-thrones-tv-show.jpg', 8, 'Fantasy'
FROM DUAL WHERE NOT EXISTS (SELECT media_id FROM media WHERE title = 'Game of Thrones' AND media_type = 'tv_show');
UPDATE media SET cover_image_url = '/covers/game-of-thrones-tv-show.jpg' WHERE title = 'Game of Thrones' AND media_type = 'tv_show';

-- Dark
INSERT INTO media (title, media_type, creator, series, description, release_year, cover_image_url, total_seasons, genre)
SELECT 'Dark', 'tv_show', 'Baran bo Odar / Jantje Friese', 'Dark', 'A disappearance uncovers secrets spanning generations.', '2017', '/covers/dark-tv-show.jpg', 3, 'Science Fiction'
FROM DUAL WHERE NOT EXISTS (SELECT media_id FROM media WHERE title = 'Dark' AND media_type = 'tv_show');
UPDATE media SET cover_image_url = '/covers/dark-tv-show.jpg' WHERE title = 'Dark' AND media_type = 'tv_show';

-- Mr. Robot
INSERT INTO media (title, media_type, creator, series, description, release_year, cover_image_url, total_seasons, genre)
SELECT 'Mr. Robot', 'tv_show', 'Sam Esmail', 'Mr. Robot', 'A cybersecurity engineer is drawn into an underground hacking group.', '2015', '/covers/mr-robot-tv-show.jpg', 4, 'Drama'
FROM DUAL WHERE NOT EXISTS (SELECT media_id FROM media WHERE title = 'Mr. Robot' AND media_type = 'tv_show');
UPDATE media SET cover_image_url = '/covers/mr-robot-tv-show.jpg' WHERE title = 'Mr. Robot' AND media_type = 'tv_show';

-- Planet Earth
INSERT INTO media (title, media_type, creator, series, description, release_year, cover_image_url, total_seasons, genre)
SELECT 'Planet Earth', 'tv_show', 'BBC Studios', 'Planet Earth', 'A nature documentary series exploring habitats around the world.', '2006', '/covers/planet-earth-tv-show.jpg', 1, 'Documentary'
FROM DUAL WHERE NOT EXISTS (SELECT media_id FROM media WHERE title = 'Planet Earth' AND media_type = 'tv_show');
UPDATE media SET cover_image_url = '/covers/planet-earth-tv-show.jpg' WHERE title = 'Planet Earth' AND media_type = 'tv_show';

-- The Queen's Gambit
INSERT INTO media (title, media_type, creator, series, description, release_year, cover_image_url, total_seasons, genre)
SELECT 'The Queen''s Gambit', 'tv_show', 'Scott Frank', 'The Queen''s Gambit', 'A young chess prodigy pursues success while facing personal struggles.', '2020', '/covers/the-queen-s-gambit-tv-show.jpg', 1, 'Drama'
FROM DUAL WHERE NOT EXISTS (SELECT media_id FROM media WHERE title = 'The Queen''s Gambit' AND media_type = 'tv_show');
UPDATE media SET cover_image_url = '/covers/the-queen-s-gambit-tv-show.jpg' WHERE title = 'The Queen''s Gambit' AND media_type = 'tv_show';

-- The Last of Us
INSERT INTO media (title, media_type, creator, series, description, release_year, cover_image_url, total_seasons, genre)
SELECT 'The Last of Us', 'tv_show', 'Craig Mazin', 'The Last of Us', 'Two survivors travel across a dangerous post-apocalyptic world.', '2023', '/covers/the-last-of-us-tv-show.jpg', 2, 'Game-Adapted'
FROM DUAL WHERE NOT EXISTS (SELECT media_id FROM media WHERE title = 'The Last of Us' AND media_type = 'tv_show');
UPDATE media SET cover_image_url = '/covers/the-last-of-us-tv-show.jpg' WHERE title = 'The Last of Us' AND media_type = 'tv_show';

-- The Boys
INSERT INTO media (title, media_type, creator, series, description, release_year, cover_image_url, total_seasons, genre)
SELECT 'The Boys', 'tv_show', 'Eric Kripke', 'The Boys', 'A group challenges powerful and corrupt superheroes.', '2019', '/covers/the-boys-tv-show.jpg', 4, 'Superhero'
FROM DUAL WHERE NOT EXISTS (SELECT media_id FROM media WHERE title = 'The Boys' AND media_type = 'tv_show');
UPDATE media SET cover_image_url = '/covers/the-boys-tv-show.jpg' WHERE title = 'The Boys' AND media_type = 'tv_show';

-- Arcane
INSERT INTO media (title, media_type, creator, series, description, release_year, cover_image_url, total_seasons, genre)
SELECT 'Arcane', 'animated_show', 'Fortiche Production', 'Arcane', 'Two sisters are drawn into conflict between rival cities.', '2021', '/covers/arcane-animated-show.jpg', 2, 'Game-Adapted'
FROM DUAL WHERE NOT EXISTS (SELECT media_id FROM media WHERE title = 'Arcane' AND media_type = 'animated_show');
UPDATE media SET cover_image_url = '/covers/arcane-animated-show.jpg' WHERE title = 'Arcane' AND media_type = 'animated_show';

-- Avatar: The Last Airbender
INSERT INTO media (title, media_type, creator, series, description, release_year, cover_image_url, total_seasons, genre)
SELECT 'Avatar: The Last Airbender', 'animated_show', 'Michael Dante DiMartino / Bryan Konietzko', 'Avatar: The Last Airbender', 'A young Avatar learns to master the elements and restore balance.', '2005', '/covers/avatar-the-last-airbender-animated-show.jpg', 3, 'Fantasy'
FROM DUAL WHERE NOT EXISTS (SELECT media_id FROM media WHERE title = 'Avatar: The Last Airbender' AND media_type = 'animated_show');
UPDATE media SET cover_image_url = '/covers/avatar-the-last-airbender-animated-show.jpg' WHERE title = 'Avatar: The Last Airbender' AND media_type = 'animated_show';

-- Gravity Falls
INSERT INTO media (title, media_type, creator, series, description, release_year, cover_image_url, total_seasons, genre)
SELECT 'Gravity Falls', 'animated_show', 'Alex Hirsch', 'Gravity Falls', 'Twins discover supernatural mysteries in a small Oregon town.', '2012', '/covers/gravity-falls-animated-show.jpg', 2, 'Fantasy'
FROM DUAL WHERE NOT EXISTS (SELECT media_id FROM media WHERE title = 'Gravity Falls' AND media_type = 'animated_show');
UPDATE media SET cover_image_url = '/covers/gravity-falls-animated-show.jpg' WHERE title = 'Gravity Falls' AND media_type = 'animated_show';

-- Batman: The Animated Series
INSERT INTO media (title, media_type, creator, series, description, release_year, cover_image_url, total_seasons, genre)
SELECT 'Batman: The Animated Series', 'animated_show', 'Bruce Timm / Eric Radomski', 'Batman: The Animated Series', 'Batman protects Gotham City from its villains.', '1992', '/covers/batman-the-animated-series-animated-show.jpg', 2, 'Superhero'
FROM DUAL WHERE NOT EXISTS (SELECT media_id FROM media WHERE title = 'Batman: The Animated Series' AND media_type = 'animated_show');
UPDATE media SET cover_image_url = '/covers/batman-the-animated-series-animated-show.jpg' WHERE title = 'Batman: The Animated Series' AND media_type = 'animated_show';

-- Over the Garden Wall
INSERT INTO media (title, media_type, creator, series, description, release_year, cover_image_url, total_seasons, genre)
SELECT 'Over the Garden Wall', 'animated_show', 'Patrick McHale', 'Over the Garden Wall', 'Two brothers search for their way home through a mysterious forest.', '2014', '/covers/over-the-garden-wall-animated-show.jpg', 1, 'Fantasy'
FROM DUAL WHERE NOT EXISTS (SELECT media_id FROM media WHERE title = 'Over the Garden Wall' AND media_type = 'animated_show');
UPDATE media SET cover_image_url = '/covers/over-the-garden-wall-animated-show.jpg' WHERE title = 'Over the Garden Wall' AND media_type = 'animated_show';

-- Interstellar
INSERT INTO media (title, media_type, creator, series, description, release_year, cover_image_url, total_seasons, genre)
SELECT 'Interstellar', 'movie', 'Christopher Nolan', NULL, 'A team travels through a wormhole in search of a future for humanity.', '2014', '/covers/interstellar-movie.jpg', NULL, 'Science Fiction'
FROM DUAL WHERE NOT EXISTS (SELECT media_id FROM media WHERE title = 'Interstellar' AND media_type = 'movie');
UPDATE media SET cover_image_url = '/covers/interstellar-movie.jpg' WHERE title = 'Interstellar' AND media_type = 'movie';

-- Inception
INSERT INTO media (title, media_type, creator, series, description, release_year, cover_image_url, total_seasons, genre)
SELECT 'Inception', 'movie', 'Christopher Nolan', NULL, 'A skilled thief enters dreams to carry out a complex mission.', '2010', '/covers/inception-movie.jpg', NULL, 'Science Fiction'
FROM DUAL WHERE NOT EXISTS (SELECT media_id FROM media WHERE title = 'Inception' AND media_type = 'movie');
UPDATE media SET cover_image_url = '/covers/inception-movie.jpg' WHERE title = 'Inception' AND media_type = 'movie';

-- Oppenheimer
INSERT INTO media (title, media_type, creator, series, description, release_year, cover_image_url, total_seasons, genre)
SELECT 'Oppenheimer', 'movie', 'Christopher Nolan', NULL, 'A physicist faces the consequences of the Manhattan Project.', '2023', '/covers/oppenheimer-movie.jpg', NULL, 'Drama'
FROM DUAL WHERE NOT EXISTS (SELECT media_id FROM media WHERE title = 'Oppenheimer' AND media_type = 'movie');
UPDATE media SET cover_image_url = '/covers/oppenheimer-movie.jpg' WHERE title = 'Oppenheimer' AND media_type = 'movie';

-- The Dark Knight
INSERT INTO media (title, media_type, creator, series, description, release_year, cover_image_url, total_seasons, genre)
SELECT 'The Dark Knight', 'movie', 'Christopher Nolan', NULL, 'Batman faces a criminal mastermind threatening Gotham City.', '2008', '/covers/the-dark-knight-movie.jpg', NULL, 'Superhero'
FROM DUAL WHERE NOT EXISTS (SELECT media_id FROM media WHERE title = 'The Dark Knight' AND media_type = 'movie');
UPDATE media SET cover_image_url = '/covers/the-dark-knight-movie.jpg' WHERE title = 'The Dark Knight' AND media_type = 'movie';

-- Arrival
INSERT INTO media (title, media_type, creator, series, description, release_year, cover_image_url, total_seasons, genre)
SELECT 'Arrival', 'movie', 'Denis Villeneuve', NULL, 'A linguist attempts to communicate with extraterrestrial visitors.', '2016', '/covers/arrival-movie.jpg', NULL, 'Science Fiction'
FROM DUAL WHERE NOT EXISTS (SELECT media_id FROM media WHERE title = 'Arrival' AND media_type = 'movie');
UPDATE media SET cover_image_url = '/covers/arrival-movie.jpg' WHERE title = 'Arrival' AND media_type = 'movie';

-- Blade Runner 2049
INSERT INTO media (title, media_type, creator, series, description, release_year, cover_image_url, total_seasons, genre)
SELECT 'Blade Runner 2049', 'movie', 'Denis Villeneuve', NULL, 'A blade runner uncovers a secret that could transform society.', '2017', '/covers/blade-runner-2049-movie.jpg', NULL, 'Science Fiction'
FROM DUAL WHERE NOT EXISTS (SELECT media_id FROM media WHERE title = 'Blade Runner 2049' AND media_type = 'movie');
UPDATE media SET cover_image_url = '/covers/blade-runner-2049-movie.jpg' WHERE title = 'Blade Runner 2049' AND media_type = 'movie';

-- The Lord of the Rings: The Fellowship
INSERT INTO media (title, media_type, creator, series, description, release_year, cover_image_url, total_seasons, genre)
SELECT 'The Lord of the Rings: The Fellowship', 'movie', 'Peter Jackson', NULL, 'A fellowship sets out to destroy a powerful ring.', '2001', '/covers/the-lord-of-the-rings-the-fellowship-movie.jpg', NULL, 'Fantasy'
FROM DUAL WHERE NOT EXISTS (SELECT media_id FROM media WHERE title = 'The Lord of the Rings: The Fellowship' AND media_type = 'movie');
UPDATE media SET cover_image_url = '/covers/the-lord-of-the-rings-the-fellowship-movie.jpg' WHERE title = 'The Lord of the Rings: The Fellowship' AND media_type = 'movie';

-- The Shawshank Redemption
INSERT INTO media (title, media_type, creator, series, description, release_year, cover_image_url, total_seasons, genre)
SELECT 'The Shawshank Redemption', 'movie', 'Frank Darabont', NULL, 'Two prisoners develop a friendship over decades of incarceration.', '1994', '/covers/the-shawshank-redemption-movie.jpg', NULL, 'Drama'
FROM DUAL WHERE NOT EXISTS (SELECT media_id FROM media WHERE title = 'The Shawshank Redemption' AND media_type = 'movie');
UPDATE media SET cover_image_url = '/covers/the-shawshank-redemption-movie.jpg' WHERE title = 'The Shawshank Redemption' AND media_type = 'movie';

-- The Matrix
INSERT INTO media (title, media_type, creator, series, description, release_year, cover_image_url, total_seasons, genre)
SELECT 'The Matrix', 'movie', 'The Wachowskis', NULL, 'A programmer discovers the truth about his perceived reality.', '1999', '/covers/the-matrix-movie.jpg', NULL, 'Science Fiction'
FROM DUAL WHERE NOT EXISTS (SELECT media_id FROM media WHERE title = 'The Matrix' AND media_type = 'movie');
UPDATE media SET cover_image_url = '/covers/the-matrix-movie.jpg' WHERE title = 'The Matrix' AND media_type = 'movie';

-- Spirited Away
INSERT INTO media (title, media_type, creator, series, description, release_year, cover_image_url, total_seasons, genre)
SELECT 'Spirited Away', 'movie', 'Studio Ghibli', NULL, 'A young girl enters a mysterious world of spirits.', '2001', '/covers/spirited-away-movie.jpg', NULL, 'Anime'
FROM DUAL WHERE NOT EXISTS (SELECT media_id FROM media WHERE title = 'Spirited Away' AND media_type = 'movie');
UPDATE media SET cover_image_url = '/covers/spirited-away-movie.jpg' WHERE title = 'Spirited Away' AND media_type = 'movie';

-- The Shining
INSERT INTO media (title, media_type, creator, series, description, release_year, cover_image_url, total_seasons, genre)
SELECT 'The Shining', 'movie', 'Stanley Kubrick', NULL, 'A family encounters terrifying events at an isolated hotel.', '1980', '/covers/the-shining-movie.jpg', NULL, 'Horror'
FROM DUAL WHERE NOT EXISTS (SELECT media_id FROM media WHERE title = 'The Shining' AND media_type = 'movie');
UPDATE media SET cover_image_url = '/covers/the-shining-movie.jpg' WHERE title = 'The Shining' AND media_type = 'movie';

-- Princess Mononoke
INSERT INTO media (title, media_type, creator, series, description, release_year, cover_image_url, total_seasons, genre)
SELECT 'Princess Mononoke', 'movie', 'Hayao Miyazaki', NULL, 'A young warrior encounters a conflict between industry and nature.', '1997', '/covers/princess-mononoke-movie.jpg', NULL, 'Fantasy'
FROM DUAL WHERE NOT EXISTS (SELECT media_id FROM media WHERE title = 'Princess Mononoke' AND media_type = 'movie');
UPDATE media SET cover_image_url = '/covers/princess-mononoke-movie.jpg' WHERE title = 'Princess Mononoke' AND media_type = 'movie';

-- Your Name
INSERT INTO media (title, media_type, creator, series, description, release_year, cover_image_url, total_seasons, genre)
SELECT 'Your Name', 'movie', 'Makoto Shinkai', NULL, 'Two teenagers discover an extraordinary connection across distance.', '2016', '/covers/your-name-movie.jpg', NULL, 'Anime'
FROM DUAL WHERE NOT EXISTS (SELECT media_id FROM media WHERE title = 'Your Name' AND media_type = 'movie');
UPDATE media SET cover_image_url = '/covers/your-name-movie.jpg' WHERE title = 'Your Name' AND media_type = 'movie';

-- Parasite
INSERT INTO media (title, media_type, creator, series, description, release_year, cover_image_url, total_seasons, genre)
SELECT 'Parasite', 'movie', 'Bong Joon-ho', NULL, 'Two families become entangled through class and opportunity.', '2019', '/covers/parasite-movie.jpg', NULL, 'Drama'
FROM DUAL WHERE NOT EXISTS (SELECT media_id FROM media WHERE title = 'Parasite' AND media_type = 'movie');
UPDATE media SET cover_image_url = '/covers/parasite-movie.jpg' WHERE title = 'Parasite' AND media_type = 'movie';

-- 12 Angry Men
INSERT INTO media (title, media_type, creator, series, description, release_year, cover_image_url, total_seasons, genre)
SELECT '12 Angry Men', 'movie', 'Sidney Lumet', NULL, 'Jurors debate a murder case and challenge each other''s assumptions.', '1957', '/covers/12-angry-men-movie.jpg', NULL, 'Classic'
FROM DUAL WHERE NOT EXISTS (SELECT media_id FROM media WHERE title = '12 Angry Men' AND media_type = 'movie');
UPDATE media SET cover_image_url = '/covers/12-angry-men-movie.jpg' WHERE title = '12 Angry Men' AND media_type = 'movie';

-- Dune
INSERT INTO media (title, media_type, creator, series, description, release_year, cover_image_url, total_seasons, genre)
SELECT 'Dune', 'book', 'Frank Herbert', NULL, 'A political and ecological science fiction novel set on Arrakis.', '1965', '/covers/dune-book.jpg', NULL, 'Science Fiction'
FROM DUAL WHERE NOT EXISTS (SELECT media_id FROM media WHERE title = 'Dune' AND media_type = 'book');
UPDATE media SET cover_image_url = '/covers/dune-book.jpg' WHERE title = 'Dune' AND media_type = 'book';

-- The Hobbit
INSERT INTO media (title, media_type, creator, series, description, release_year, cover_image_url, total_seasons, genre)
SELECT 'The Hobbit', 'book', 'J. R. R. Tolkien', NULL, 'A hobbit joins a company of dwarves on a journey to reclaim a kingdom.', '1937', '/covers/the-hobbit-book.jpg', NULL, 'Fantasy'
FROM DUAL WHERE NOT EXISTS (SELECT media_id FROM media WHERE title = 'The Hobbit' AND media_type = 'book');
UPDATE media SET cover_image_url = '/covers/the-hobbit-book.jpg' WHERE title = 'The Hobbit' AND media_type = 'book';

-- Pride and Prejudice
INSERT INTO media (title, media_type, creator, series, description, release_year, cover_image_url, total_seasons, genre)
SELECT 'Pride and Prejudice', 'book', 'Jane Austen', NULL, 'A novel about relationships, social expectations, and first impressions.', '1813', '/covers/pride-and-prejudice-book.jpg', NULL, 'Romance'
FROM DUAL WHERE NOT EXISTS (SELECT media_id FROM media WHERE title = 'Pride and Prejudice' AND media_type = 'book');
UPDATE media SET cover_image_url = '/covers/pride-and-prejudice-book.jpg' WHERE title = 'Pride and Prejudice' AND media_type = 'book';

-- 1984
INSERT INTO media (title, media_type, creator, series, description, release_year, cover_image_url, total_seasons, genre)
SELECT '1984', 'book', 'George Orwell', NULL, 'A man struggles against a surveillance-driven totalitarian state.', '1949', '/covers/1984-book.jpg', NULL, 'Science Fiction'
FROM DUAL WHERE NOT EXISTS (SELECT media_id FROM media WHERE title = '1984' AND media_type = 'book');
UPDATE media SET cover_image_url = '/covers/1984-book.jpg' WHERE title = '1984' AND media_type = 'book';

-- Animal Farm
INSERT INTO media (title, media_type, creator, series, description, release_year, cover_image_url, total_seasons, genre)
SELECT 'Animal Farm', 'book', 'George Orwell', NULL, 'Farm animals revolt against their owners in a political allegory.', '1945', '/covers/animal-farm-book.jpg', NULL, 'Classic'
FROM DUAL WHERE NOT EXISTS (SELECT media_id FROM media WHERE title = 'Animal Farm' AND media_type = 'book');
UPDATE media SET cover_image_url = '/covers/animal-farm-book.jpg' WHERE title = 'Animal Farm' AND media_type = 'book';

-- The Great Gatsby
INSERT INTO media (title, media_type, creator, series, description, release_year, cover_image_url, total_seasons, genre)
SELECT 'The Great Gatsby', 'book', 'F. Scott Fitzgerald', NULL, 'A narrator observes wealth, longing and ambition in the Jazz Age.', '1925', '/covers/the-great-gatsby-book.jpg', NULL, 'Classic'
FROM DUAL WHERE NOT EXISTS (SELECT media_id FROM media WHERE title = 'The Great Gatsby' AND media_type = 'book');
UPDATE media SET cover_image_url = '/covers/the-great-gatsby-book.jpg' WHERE title = 'The Great Gatsby' AND media_type = 'book';

-- The Fellowship of the Ring
INSERT INTO media (title, media_type, creator, series, description, release_year, cover_image_url, total_seasons, genre)
SELECT 'The Fellowship of the Ring', 'book', 'J. R. R. Tolkien', NULL, 'Frodo begins a dangerous journey to destroy the One Ring.', '1954', '/covers/the-fellowship-of-the-ring-book.jpg', NULL, 'Fantasy'
FROM DUAL WHERE NOT EXISTS (SELECT media_id FROM media WHERE title = 'The Fellowship of the Ring' AND media_type = 'book');
UPDATE media SET cover_image_url = '/covers/the-fellowship-of-the-ring-book.jpg' WHERE title = 'The Fellowship of the Ring' AND media_type = 'book';

-- Frankenstein
INSERT INTO media (title, media_type, creator, series, description, release_year, cover_image_url, total_seasons, genre)
SELECT 'Frankenstein', 'book', 'Mary Shelley', NULL, 'A scientist creates life and confronts the consequences.', '1818', '/covers/frankenstein-book.jpg', NULL, 'Horror'
FROM DUAL WHERE NOT EXISTS (SELECT media_id FROM media WHERE title = 'Frankenstein' AND media_type = 'book');
UPDATE media SET cover_image_url = '/covers/frankenstein-book.jpg' WHERE title = 'Frankenstein' AND media_type = 'book';

-- The Martian
INSERT INTO media (title, media_type, creator, series, description, release_year, cover_image_url, total_seasons, genre)
SELECT 'The Martian', 'book', 'Andy Weir', NULL, 'An astronaut uses science to survive after being stranded on Mars.', '2011', '/covers/the-martian-book.jpg', NULL, 'Science Fiction'
FROM DUAL WHERE NOT EXISTS (SELECT media_id FROM media WHERE title = 'The Martian' AND media_type = 'book');
UPDATE media SET cover_image_url = '/covers/the-martian-book.jpg' WHERE title = 'The Martian' AND media_type = 'book';

-- The Hitchhiker's Guide to the Galaxy
INSERT INTO media (title, media_type, creator, series, description, release_year, cover_image_url, total_seasons, genre)
SELECT 'The Hitchhiker''s Guide to the Galaxy', 'book', 'Douglas Adams', NULL, 'An unwitting traveler explores the galaxy after Earth''s destruction.', '1979', '/covers/the-hitchhiker-s-guide-to-the-galaxy-book.jpg', NULL, 'Science Fiction'
FROM DUAL WHERE NOT EXISTS (SELECT media_id FROM media WHERE title = 'The Hitchhiker''s Guide to the Galaxy' AND media_type = 'book');
UPDATE media SET cover_image_url = '/covers/the-hitchhiker-s-guide-to-the-galaxy-book.jpg' WHERE title = 'The Hitchhiker''s Guide to the Galaxy' AND media_type = 'book';

-- To Kill a Mockingbird
INSERT INTO media (title, media_type, creator, series, description, release_year, cover_image_url, total_seasons, genre)
SELECT 'To Kill a Mockingbird', 'book', 'Harper Lee', NULL, 'A child observes injustice and moral courage in the American South.', '1960', '/covers/to-kill-a-mockingbird-book.jpg', NULL, 'Classic'
FROM DUAL WHERE NOT EXISTS (SELECT media_id FROM media WHERE title = 'To Kill a Mockingbird' AND media_type = 'book');
UPDATE media SET cover_image_url = '/covers/to-kill-a-mockingbird-book.jpg' WHERE title = 'To Kill a Mockingbird' AND media_type = 'book';

COMMIT;
SET SQL_SAFE_UPDATES = @old_safe_updates;
SELECT COUNT(*) AS media_count FROM media;
