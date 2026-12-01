package com.scrapescape.game;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.util.*;
import static com.scrapescape.game.GameModels.*;

@Repository
public class SecretRoomRepository {
    private static final String FIND_KEYS = SqlResource.load("secret-room/find-keys.sql");
    private static final String LIST_ROOMS = SqlResource.load("secret-room/list-rooms.sql");
    private static final String COUNT_DISCOVERED_ROOM = SqlResource.load("secret-room/count-discovered-room.sql");
    private static final String DISCOVER_ROOM = SqlResource.load("secret-room/discover-room.sql");
    private static final String ADD_KEY = SqlResource.load("secret-room/add-key.sql");
    private static final String INVALIDATE_IMMEDIATE = SqlResource.load("secret-room/invalidate-immediate.sql");
    private static final String DEFER_ROOM = SqlResource.load("secret-room/defer-room.sql");
    private static final String CONSUME_KEY = SqlResource.load("secret-room/consume-key.sql");
    private static final String RECORD_REVISIT = SqlResource.load("secret-room/record-revisit.sql");
    private static final String RECORD_REWARDS = SqlResource.load("secret-room/record-rewards.sql");
    private static final String RECORD_OPENED_ROOM = SqlResource.load("secret-room/record-opened-room.sql");

    private final JdbcTemplate jdbc;
    public SecretRoomRepository(JdbcTemplate jdbc){this.jdbc=jdbc;}
    record Keys(int amount,int acquired,int used) {}
    record Room(long locationId,String name,int discoveredHour,boolean immediateAvailable,Integer openedHour,
                RoomMode mode,RoomOutcome outcome,int durationHours,int staminaCost,int contaminationIncrease,
                int stormExposureHours,Long materialId,int materialQuantity,int collected,int lost,int cleanerAdded,int medicalAdded) {}
    Keys keys(UUID id){return jdbc.queryForObject(FIND_KEYS,
        (r,n)->new Keys(r.getInt(1),r.getInt(2),r.getInt(3)),id.toString());}
    List<Room> rooms(UUID id){return jdbc.query(LIST_ROOMS,(r,n)->new Room(r.getLong("location_id"),r.getString("name"),r.getInt("discovered_hour"),r.getBoolean("immediate_available"),
            r.getObject("opened_hour",Integer.class),r.getString("visit_mode")==null?null:RoomMode.valueOf(r.getString("visit_mode")),
            r.getString("outcome")==null?null:RoomOutcome.valueOf(r.getString("outcome")),r.getInt("duration_hours"),r.getInt("stamina_cost"),
            r.getInt("contamination_increase"),r.getInt("storm_exposure_hours"),r.getObject("material_id",Long.class),
            r.getInt("material_quantity"),r.getInt("materials_collected"),r.getInt("materials_lost"),r.getInt("cleaner_added"),r.getInt("medical_kits_added")),id.toString());}
    Room room(UUID id,long location){return rooms(id).stream().filter(r->r.locationId()==location).findFirst()
        .orElseThrow(()->GameException.missing("아직 발견하지 않은 비밀의 방입니다."));}
    boolean discovered(UUID id,long location){return jdbc.queryForObject(COUNT_DISCOVERED_ROOM,Integer.class,id.toString(),location)>0;}
    void find(UUID id,long location,int hour){jdbc.update(DISCOVER_ROOM,id.toString(),location,hour);}
    void addKey(UUID id){jdbc.update(ADD_KEY,id.toString());}
    void invalidateImmediate(UUID id){jdbc.update(INVALIDATE_IMMEDIATE,id.toString());}
    void defer(UUID id,long location){jdbc.update(DEFER_ROOM,id.toString(),location);}
    void consumeKey(UUID id){jdbc.update(CONSUME_KEY,id.toString());}
    void revisit(UUID id){jdbc.update(RECORD_REVISIT,id.toString());}
    void rewards(UUID id,int collected,int cleaner,int medical){jdbc.update(RECORD_REWARDS,
        collected,cleaner,medical,id.toString());}
    void opened(UUID id,SecretRoomOutcome result,int hour){
        var materials=result.loot()==null?List.<MaterialLoot>of():result.loot().materials();
        jdbc.update(RECORD_OPENED_ROOM,hour,result.mode().name(),result.outcome().name(),result.durationHours(),result.staminaCost(),result.contaminationIncrease(),result.stormExposureHours(),
            materials.isEmpty()?null:materials.get(0).materialId(),result.loot()==null?0:result.loot().quantity(),
            result.loot()==null?0:result.loot().collectedQuantity(),result.lostQuantity(),result.loot()==null?0:result.loot().cleanerAdded(),
            result.loot()==null?0:result.loot().medicalKitsAdded(),id.toString(),result.locationId());
    }
}
