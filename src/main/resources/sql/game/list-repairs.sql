SELECT part_id,part_name,repaired
FROM game_repair
WHERE game_id=?
ORDER BY part_id
