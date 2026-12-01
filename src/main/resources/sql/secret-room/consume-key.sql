UPDATE game
SET secret_key_amount=secret_key_amount-1,secret_keys_used=secret_keys_used+1
WHERE game_id=?
