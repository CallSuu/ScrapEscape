SELECT start_hour,end_hour
FROM radiation_storm
WHERE game_id=?
ORDER BY start_hour
