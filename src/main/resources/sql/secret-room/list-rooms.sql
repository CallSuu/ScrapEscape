SELECT sr.*,l.name
FROM game_secret_room sr
JOIN location l ON l.location_id=sr.location_id
WHERE sr.game_id=?
ORDER BY sr.location_id
