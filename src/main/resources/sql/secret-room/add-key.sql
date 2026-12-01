UPDATE game
SET secret_key_amount=secret_key_amount+1,secret_keys_acquired=secret_keys_acquired+1
WHERE game_id=?
