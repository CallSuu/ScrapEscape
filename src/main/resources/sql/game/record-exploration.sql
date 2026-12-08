UPDATE game
SET explorations=explorations+1,day_explorations=day_explorations+?,night_explorations=night_explorations+?,
empty_explorations=empty_explorations+?,collected=collected+?
WHERE game_id=?
