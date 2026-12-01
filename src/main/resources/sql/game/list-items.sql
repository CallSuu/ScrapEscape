SELECT b.*,m.name
FROM item_batch b
JOIN material m ON m.material_id=b.material_id
WHERE b.game_id=?
ORDER BY b.acquired_hour,b.batch_id
