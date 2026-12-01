UPDATE game_secret_room
SET immediate_available=FALSE
WHERE game_id=? AND location_id=?
