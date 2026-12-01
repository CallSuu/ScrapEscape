UPDATE game
SET status='FAILED',failure_reason=?
WHERE game_id=?
