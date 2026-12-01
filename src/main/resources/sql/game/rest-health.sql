UPDATE game
SET contamination=GREATEST(0,contamination-?),consecutive_explorations=IF(?,0,consecutive_explorations)
WHERE game_id=?
