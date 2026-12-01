UPDATE game
SET elapsed_hours=elapsed_hours+?,stamina=LEAST(?,stamina+?),cleaner_amount=LEAST(?,cleaner_amount+?)
WHERE game_id=?
