UPDATE game
SET max_contamination=GREATEST(max_contamination,LEAST(100,contamination+?)),
contamination=LEAST(100,contamination+?),storm_exposure_hours=storm_exposure_hours+?,
diseased=IF(?,TRUE,diseased),disease_started_hour=IF(?,?,disease_started_hour),disease_count=disease_count+?
WHERE game_id=?
