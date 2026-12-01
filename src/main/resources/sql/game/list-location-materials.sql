SELECT m.material_id,m.name
FROM location_material lm
JOIN material m ON m.material_id=lm.material_id
WHERE lm.location_id=?
ORDER BY m.material_id
