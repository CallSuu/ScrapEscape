INSERT INTO game_repair(game_id,part_id,part_name)
SELECT ?,part_id,name
FROM part
WHERE part_id=?
