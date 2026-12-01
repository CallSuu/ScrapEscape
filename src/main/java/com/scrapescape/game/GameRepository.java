package com.scrapescape.game;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.util.*;
import static com.scrapescape.game.GameModels.*;

@Repository
public class GameRepository {
    private static final String FIND_GAME = SqlResource.load("game/find-game.sql");
    private static final String LOCK_GAME = SqlResource.load("game/lock-game.sql");
    private static final String INSERT_GAME = SqlResource.load("game/insert-game.sql");
    private static final String INSERT_GAME_REPAIR = SqlResource.load("game/insert-game-repair.sql");
    private static final String COPY_GAME_RECIPE = SqlResource.load("game/copy-game-recipe.sql");
    private static final String INSERT_STORM = SqlResource.load("game/insert-storm.sql");
    private static final String LIST_PART_IDS = SqlResource.load("game/list-part-ids.sql");
    private static final String LIST_ITEMS = SqlResource.load("game/list-items.sql");
    private static final String COUNT_STORAGE_SLOTS = SqlResource.load("game/count-storage-slots.sql");
    private static final String LIST_REPAIRS = SqlResource.load("game/list-repairs.sql");
    private static final String LIST_REPAIR_INGREDIENTS = SqlResource.load("game/list-repair-ingredients.sql");
    private static final String LIST_STORMS = SqlResource.load("game/list-storms.sql");
    private static final String LIST_LOCATIONS = SqlResource.load("game/list-locations.sql");
    private static final String LIST_LOCATION_MATERIALS = SqlResource.load("game/list-location-materials.sql");
    private static final String INSERT_ITEM = SqlResource.load("game/insert-item.sql");
    private static final String PROGRESS_GAME = SqlResource.load("game/progress-game.sql");
    private static final String RECORD_EXPLORATION = SqlResource.load("game/record-exploration.sql");
    private static final String RECORD_CONTAMINATION = SqlResource.load("game/record-contamination.sql");
    private static final String REST_HEALTH = SqlResource.load("game/rest-health.sql");
    private static final String TREAT_GAME = SqlResource.load("game/treat-game.sql");
    private static final String MOVE_ITEM = SqlResource.load("game/move-item.sql");
    private static final String INCREASE_ITEM_QUANTITY = SqlResource.load("game/increase-item-quantity.sql");
    private static final String SET_ITEM_QUANTITY = SqlResource.load("game/set-item-quantity.sql");
    private static final String MARK_ITEM_CLEAN = SqlResource.load("game/mark-item-clean.sql");
    private static final String RECORD_CLEANED = SqlResource.load("game/record-cleaned.sql");
    private static final String DELETE_ITEM = SqlResource.load("game/delete-item.sql");
    private static final String RECORD_DISCARDED = SqlResource.load("game/record-discarded.sql");
    private static final String CONSUME_ITEM = SqlResource.load("game/consume-item.sql");
    private static final String MARK_PART_REPAIRED = SqlResource.load("game/mark-part-repaired.sql");
    private static final String EXPIRE_DIRTY_ITEMS = SqlResource.load("game/expire-dirty-items.sql");
    private static final String FAIL_GAME = SqlResource.load("game/fail-game.sql");
    private static final String COMPLETE_GAME = SqlResource.load("game/complete-game.sql");

    private final JdbcTemplate jdbc;
    public GameRepository(JdbcTemplate jdbc) { this.jdbc=jdbc; }
    Game game(UUID id,boolean lock) {
        var rows=jdbc.query(lock ? LOCK_GAME : FIND_GAME,(r,n)->
            new Game(UUID.fromString(r.getString("game_id")),r.getInt("elapsed_hours"),r.getInt("stamina"),
                r.getInt("cleaner_amount"),Status.valueOf(r.getString("status")),r.getInt("explorations"),
                r.getInt("day_explorations"),r.getInt("night_explorations"),r.getInt("empty_explorations"),
                r.getInt("collected"),r.getInt("cleaned"),r.getInt("discarded"),r.getInt("rules_version"),
                r.getInt("medical_kit_amount"),r.getInt("contamination"),r.getBoolean("diseased"),
                r.getObject("disease_started_hour",Integer.class),r.getInt("consecutive_explorations"),r.getInt("disease_count"),
                r.getInt("treatment_count"),r.getInt("medical_kits_used"),r.getInt("max_contamination"),
                r.getInt("storm_exposure_hours"),r.getString("failure_reason")),id.toString());
        if(rows.isEmpty()) throw GameException.missing("게임을 찾을 수 없습니다.");
        return rows.get(0);
    }
    void create(UUID id,List<Long> broken,List<Storm> storms) {
        jdbc.update(INSERT_GAME,id.toString());
        for(long part:broken) {
            jdbc.update(INSERT_GAME_REPAIR,id.toString(),part);
            jdbc.update(COPY_GAME_RECIPE,id.toString(),part);
        }
        for(var storm:storms)jdbc.update(INSERT_STORM,id.toString(),storm.startHour(),storm.endHour());
    }
    List<Long> partIds() { return jdbc.query(LIST_PART_IDS,(r,n)->r.getLong(1)); }
    List<Item> items(Game g) {
        return jdbc.query(LIST_ITEMS,(r,n)->{
                var condition=Condition.valueOf(r.getString("item_condition"));
                return new Item(r.getLong("batch_id"),r.getLong("material_id"),r.getString("name"),r.getInt("quantity"),
                    Storage.valueOf(r.getString("storage_type")),r.getInt("acquired_hour"),condition,
                    condition==Condition.DIRTY?Math.max(0,48-(g.elapsed()-r.getInt("acquired_hour"))):null);
            },g.id().toString());
    }
    Item item(Game g,long batchId) {
        return items(g).stream().filter(b->b.batchId()==batchId).findFirst()
            .orElseThrow(()->GameException.missing("이 게임의 재료를 찾을 수 없습니다."));
    }
    int slots(UUID id,Storage storage) {
        return jdbc.queryForObject(COUNT_STORAGE_SLOTS,Integer.class,id.toString(),storage.name());
    }
    List<Repair> repairs(Game g,List<Item> items) {
        return jdbc.query(LIST_REPAIRS,(r,n)->{
            long part=r.getLong("part_id");boolean repaired=r.getBoolean("repaired");
            var ingredients=jdbc.query(LIST_REPAIR_INGREDIENTS,(ir,i)->{
                    long material=ir.getLong("material_id");
                    int available=items.stream().filter(b->b.condition()==Condition.CLEAN&&b.materialId()==material).mapToInt(Item::quantity).sum();
                    return new Ingredient(material,ir.getString("name"),ir.getInt("required_quantity"),available);
                },g.id().toString(),part);
            boolean canCraft=g.rulesVersion()==2&&g.status()==Status.RUNNING&&!repaired&&!ingredients.isEmpty()
                &&ingredients.stream().allMatch(i->i.availableQuantity()>=i.requiredQuantity());
            return new Repair(part,r.getString("part_name"),repaired,canCraft,ingredients);
        },g.id().toString());
    }
    List<Storm> storms(UUID id) {
        return jdbc.query(LIST_STORMS,
            (r,n)->new Storm(r.getInt(1),r.getInt(2)),id.toString());
    }
    int exposure(UUID id,int start,int end) {
        return storms(id).stream().mapToInt(s->Math.max(0,Math.min(end,s.endHour())-Math.max(start,s.startHour()))).sum();
    }
    List<LocationCard> cards(Game g) {
        boolean night=GameRules.isNight(g.elapsed());int hours=GameRules.duration(g),cost=GameRules.staminaCost(g);
        int consecutive=g.consecutive()>=2?5:0,exposure=exposure(g.id(),g.elapsed(),g.elapsed()+hours);
        int increase=10+consecutive+5*exposure;
        String reason=g.rulesVersion()!=2?"이전 규칙의 게임입니다. 새 게임을 시작하세요.":g.status()!=Status.RUNNING?"종료된 게임입니다.":
            slots(g.id(),Storage.INVENTORY)>=GameRules.INVENTORY_CAPACITY?"인벤토리가 가득 찼습니다.":g.stamina()<cost?"탐색할 체력이 부족합니다.":null;
        List<RewardProbability> probabilities=night?List.of(new RewardProbability(0,5),new RewardProbability(2,20),new RewardProbability(3,35),new RewardProbability(4,40)):
            List.of(new RewardProbability(0,5),new RewardProbability(1,15),new RewardProbability(2,35),new RewardProbability(3,45));
        return jdbc.query(LIST_LOCATIONS,(r,n)->new LocationCard(r.getLong("location_id"),
            r.getString("name"),r.getString("description"),candidates(r.getLong("location_id")),hours,cost,probabilities,GameRules.CLEANER_PROBABILITY_PERCENT,List.of(new RewardProbability(1,70),new RewardProbability(2,30)),reason==null,reason,
            r.getLong("location_id")==6?1:0,10,consecutive,exposure,5*exposure,increase,
            g.diseased()?0:GameRules.diseaseProbability(Math.min(100,g.contamination()+increase)),null));
    }
    List<Candidate> candidates(long location) {
        return jdbc.query(LIST_LOCATION_MATERIALS,
            (r,n)->new Candidate(r.getLong(1),r.getString(2),1),location);
    }
    void add(UUID id,long material,int quantity,int hour) {
        if(quantity<1||quantity>GameRules.STACK_LIMIT)throw new IllegalArgumentException("batch quantity must be 1..6");
        jdbc.update(INSERT_ITEM,
            id.toString(),material,quantity,hour);
    }
    void progress(UUID id,int hours,int staminaDelta,int cleanerDelta) {
        jdbc.update(PROGRESS_GAME,
            hours,GameRules.MAX_STAMINA,staminaDelta,GameRules.CLEANER_CAPACITY,cleanerDelta,id.toString());
    }
    void exploration(UUID id,boolean night,int generated,int collected,int medicalAdded) {
        jdbc.update(RECORD_EXPLORATION,night?0:1,night?1:0,generated==0?1:0,collected,medicalAdded,id.toString());
    }
    void contaminate(UUID id,int increase,int exposure,boolean newlyDiseased,int finishedHour) {
        jdbc.update(RECORD_CONTAMINATION,increase,increase,exposure,newlyDiseased,newlyDiseased,finishedHour,newlyDiseased?1:0,id.toString());
    }
    void restHealth(UUID id,int hours) {
        jdbc.update(REST_HEALTH,GameRules.restDecontamination(hours),hours>=4,id.toString());
    }
    void treat(Game g) {
        jdbc.update(TREAT_GAME,g.diseased()?1:0,g.id().toString());
    }
    void move(UUID id,long batchId,Storage to) { jdbc.update(MOVE_ITEM,to.name(),id.toString(),batchId); }
    void increase(UUID id,long batch,int amount) { jdbc.update(INCREASE_ITEM_QUANTITY,amount,id.toString(),batch); }
    void setQuantity(UUID id,long batch,int quantity) { jdbc.update(SET_ITEM_QUANTITY,quantity,id.toString(),batch); }
    void clean(UUID id,Item batch) {
        jdbc.update(MARK_ITEM_CLEAN,id.toString(),batch.batchId());
        jdbc.update(RECORD_CLEANED,batch.quantity(),id.toString());
    }
    void mergeClean(Game g,long material,Storage storage) {
        var matches=items(g).stream().filter(b->b.materialId()==material&&b.storage()==storage&&b.condition()==Condition.CLEAN).toList();
        int remaining=matches.stream().mapToInt(Item::quantity).sum();
        // Repack existing rows only; cleaning never needs a new slot.
        for(var batch:matches) {
            if(remaining==0)delete(g.id(),batch.batchId());
            else {
                int quantity=Math.min(GameRules.STACK_LIMIT,remaining);
                jdbc.update(SET_ITEM_QUANTITY,quantity,g.id().toString(),batch.batchId());
                remaining-=quantity;
            }
        }
    }
    void delete(UUID id,long batchId) { jdbc.update(DELETE_ITEM,id.toString(),batchId); }
    void discarded(UUID id,int quantity) { jdbc.update(RECORD_DISCARDED,quantity,id.toString()); }
    void consume(UUID id,Item batch,int quantity) {
        if(quantity==batch.quantity())delete(id,batch.batchId());
        else jdbc.update(CONSUME_ITEM,quantity,id.toString(),batch.batchId());
    }
    void repair(UUID id,long part) { jdbc.update(MARK_PART_REPAIRED,id.toString(),part); }
    void finish(UUID id) {
        Game g=game(id,false);
        jdbc.update(EXPIRE_DIRTY_ITEMS,id.toString(),g.elapsed()-48);
        String failure=g.elapsed()>=GameRules.DEADLINE?"TIME_LIMIT":
            g.diseased()&&g.diseaseStarted()!=null&&g.elapsed()-g.diseaseStarted()>=72?"UNTREATED_DISEASE":null;
        if(failure!=null)jdbc.update(FAIL_GAME,failure,id.toString());
    }
    void escape(UUID id) { jdbc.update(COMPLETE_GAME,id.toString()); }
}
