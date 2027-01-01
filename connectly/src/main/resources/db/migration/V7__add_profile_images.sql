-- Stor bakgrundsbild och tre bilder på det arbete man är mest stolt över (länkar, precis som avatar_url)
ALTER TABLE profile ADD COLUMN cover_url VARCHAR(500);
ALTER TABLE profile ADD COLUMN work1_url VARCHAR(500);
ALTER TABLE profile ADD COLUMN work2_url VARCHAR(500);
ALTER TABLE profile ADD COLUMN work3_url VARCHAR(500);
