import test from 'node:test';
import assert from 'node:assert/strict';
import { explorationDeadlineRisk } from '../../main/resources/static/js/exploration.mjs';
test('day exploration before the deadline is allowed',()=>{
 assert.equal(explorationDeadlineRisk({durationHours:6},{remainingHours:240}),false);
});
test('completing exactly at survival deadline is warned',()=>{
 assert.equal(explorationDeadlineRisk({durationHours:7},{remainingHours:7}),true);
});
test('shorter exploration remains allowed before the deadline',()=>{
 assert.equal(explorationDeadlineRisk({durationHours:8},{remainingHours:100}),false);
});
test('shared header shows daytime costs and reward probabilities',async()=>{
 const {explorationSharedInfo}=await import('../../main/resources/static/js/exploration.mjs');
 const {default:fs}=await import('node:fs');const screen=JSON.parse(fs.readFileSync(new URL('../../../docs/api/examples/SE-16.json',import.meta.url))).response.body;
 screen.locations.forEach(c=>c.cleanerRewards=[{quantity:1,probabilityPercent:70},{quantity:2,probabilityPercent:30}]);
 const info=explorationSharedInfo(screen.locations,screen.state);
 assert.match(info.cost,/시간 6h/);assert.match(info.cost,/체력 2/);
 assert.match(info.rewards,/0개 5%/);assert.match(info.rewards,/세척액 1개 70% \/ 2개 30%/);
 assert.equal(info.risk,'');
});
test('shared header refreshes night costs and warns without blocking cards',async()=>{
 const {explorationSharedInfo}=await import('../../main/resources/static/js/exploration.mjs');
 const info=explorationSharedInfo([{durationHours:7,staminaCost:3,cleanerProbabilityPercent:50,rewards:[{quantity:0,probabilityPercent:5},{quantity:4,probabilityPercent:40}]}],{night:true,remainingHours:7});
 assert.match(info.cost,/밤/);assert.match(info.cost,/7h/);assert.match(info.cost,/체력 3/);assert.ok(info.risk);
});
