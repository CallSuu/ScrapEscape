UPDATE game_secret_room
SET immediate_available=FALSE,opened_hour=?,visit_mode=?,outcome=?,duration_hours=?,stamina_cost=?,
contamination_increase=?,storm_exposure_hours=?,material_id=?,material_quantity=?,materials_collected=?,materials_lost=?,cleaner_added=?,medical_kits_added=?
WHERE game_id=? AND location_id=?
