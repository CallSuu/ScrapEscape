UPDATE game
SET medical_kit_amount=medical_kit_amount-1,contamination=GREATEST(0,contamination-60),
diseased=FALSE,disease_started_hour=NULL,treatment_count=treatment_count+?,medical_kits_used=medical_kits_used+1
WHERE game_id=?
