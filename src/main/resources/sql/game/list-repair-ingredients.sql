SELECT r.material_id,m.name,r.required_quantity
FROM game_recipe r
JOIN material m ON m.material_id=r.material_id
WHERE r.game_id=? AND r.part_id=?
ORDER BY r.material_id
