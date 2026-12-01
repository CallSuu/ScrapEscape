INSERT INTO game_recipe
SELECT ?,part_id,material_id,required_quantity
FROM recipe
WHERE part_id=?
