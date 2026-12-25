#modloader forge
import crafttweaker.forge.api.event.entity.EntityJoinLevelEvent;
import crafttweaker.forge.api.event.entity.living.LivingFallEvent;
import crafttweaker.forge.api.event.tick.LevelTickEvent;

// Chickens cannot be spawned
events.register<EntityJoinLevelEvent>(event => {
    if event.entity.type == <entitytype:minecraft:chicken> {
        println("verify: canceled a chicken");
        event.cancel();
    }
});
// Events that are called before and after something have one type
events.register<LevelTickEvent>(event => {
    if event.isStart {
        event.every(100, it => println("verify: level tick"));
    }
});
events.register<LivingFallEvent>(event => {
    println("verify: fell " + event.distance);
    event.distance = 0.0;
});
