package com.scrapescape.game;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties="spring.datasource.url=${MYSQL_TEST_URL}")
@AutoConfigureMockMvc
@Import(GameServiceIntegrationTest.RandomConfig.class)
@EnabledIfEnvironmentVariable(named="MYSQL_TEST_URL",matches=".*scrap_escape_test.*")
class GameFlowIntegrationTest {
    @Autowired GameService service;
    @Autowired JdbcTemplate jdbc;
    @Autowired GameServiceIntegrationTest.ScriptedRandom random;
    @Autowired MockMvc mvc;
    final List<UUID> games=new ArrayList<>();
    UUID fresh() { random.set();var id=service.create().gameId();games.add(id);return id; }
    @AfterEach void cleanup(){for(var id:games)jdbc.update("DELETE FROM game WHERE game_id=?",id.toString());}
    @Test void escapeRequiresAllRepairsAndIsExplicit() throws Exception {
        var id=fresh();mvc.perform(post("/api/games/"+id+"/escape")).andExpect(status().isConflict());
        jdbc.update("UPDATE game_repair SET repaired=TRUE WHERE game_id=?",id.toString());
        assertEquals(GameModels.Status.RUNNING,service.state(id).status());
        mvc.perform(post("/api/games/"+id+"/escape")).andExpect(status().isOk()).andExpect(jsonPath("$.state.status").value("SUCCESS"));
        mvc.perform(post("/api/games/"+id+"/escape")).andExpect(status().isConflict());
    }
    @Test void legacyGamesRemainReadableButActionsAreRejected() {
        var id=fresh();jdbc.update("UPDATE game SET rules_version=1 WHERE game_id=?",id.toString());
        assertNotNull(service.state(id));assertThrows(GameException.class,()->service.rest(id,1));
    }
    @Test void partialLootReportsOnlyStoredMaterials() {
        var id=fresh();
        for(int i=0;i<3;i++)jdbc.update("INSERT INTO item_batch(game_id,material_id,quantity,storage_type,acquired_hour,item_condition) VALUES (?,1,1,'INVENTORY',0,'DIRTY')",id.toString());
        random.set(99,0,0,0,99,99);var result=service.explore(id,6);
        assertEquals(3,result.loot().quantity());assertEquals(1,result.loot().collectedQuantity());assertEquals(2,result.loot().leftBehindQuantity());
        assertEquals(1,result.state().statistics().collected());assertEquals(4,result.state().inventory().size());
    }
    @Test void timeLimitOverridesEscape() throws Exception {
        var id=fresh();
        jdbc.update("UPDATE game_repair SET repaired=TRUE WHERE game_id=?",id.toString());
        jdbc.update("UPDATE game SET elapsed_hours=240 WHERE game_id=?",id.toString());
        mvc.perform(post("/api/games/"+id+"/escape")).andExpect(status().isOk()).andExpect(jsonPath("$.state.status").value("FAILED"));
    }

}
