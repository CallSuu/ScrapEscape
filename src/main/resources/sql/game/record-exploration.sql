UPDATE game
SET explorations=explorations+1,day_explorations=day_explorations+?,night_explorations=night_explorations+?,
empty_explorations=empty_explorations+?,collected=collected+?,medical_kit_amount=medical_kit_amount+?,
consecutive_explorations=consecutive_explorations+1
WHERE game_id=?
