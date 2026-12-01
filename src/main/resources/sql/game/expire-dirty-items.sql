UPDATE item_batch
SET item_condition='UNUSABLE'
WHERE game_id=? AND item_condition='DIRTY' AND acquired_hour<=?
