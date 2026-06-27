package com.dogtracker;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class DogTrackerClient implements ClientModInitializer {

    // Her köpek için son yeme zamanını tutar (UUID -> tick zamanı)
    private static final Map<UUID, Long> lastFedTime = new HashMap<>();

    // Kaç tick sonra "aç" sayılsın (20 tick = 1 saniye, 1200 = 1 dakika)
    // Köpekler gerçekte doygunluk sistemi yok, biz beslenme zamanını takip edeceğiz
    // 6000 tick = 5 dakika (isteğe göre ayarlanabilir)
    private static final long HUNGRY_AFTER_TICKS = 6000L;

    // Çiftleşme cooldown süresi: 6000 tick = 5 dakika (vanilla ile aynı)
    private static final long BREED_COOLDOWN_TICKS = 6000L;

    // Son çiftleşme zamanı
    private static final Map<UUID, Long> lastBreedTime = new HashMap<>();

    // Parçacık gösterimi için sayaç (her X tick'te bir göster)
    private long tickCounter = 0;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.world == null || client.player == null) return;

            tickCounter++;

            // Her 20 tick'te bir (1 saniyede bir) parçacık göster
            if (tickCounter % 20 != 0) return;

            World world = client.world;

            world.getEntitiesByClass(WolfEntity.class,
                    client.player.getBoundingBox().expand(32),
                    wolf -> wolf.isTamed()
            ).forEach(wolf -> {
                UUID id = wolf.getUuid();
                long currentTick = world.getTime();

                // Köpek yeni mi beslendi? (canı maksimumda mı kontrol et)
                // Tam can = taze beslenmiş sayarız
                boolean isFull = wolf.getHealth() >= wolf.getMaxHealth();

                // Tam canlıysa "yeni yedi" olarak işaretle
                if (isFull) {
                    lastFedTime.put(id, currentTick);
                }

                // Ne kadar önce yedi?
                long sinceLastFed = lastFedTime.containsKey(id)
                        ? currentTick - lastFedTime.get(id)
                        : Long.MAX_VALUE;

                // Çiftleşme durumu: LoveTicks > 0 ise çiftleşme modunda
                // cooldown geçtiyse hazır sayarız
                boolean isInLove = wolf.isInLove();
                boolean breedReady = false;

                if (lastBreedTime.containsKey(id)) {
                    long sinceBreed = currentTick - lastBreedTime.get(id);
                    breedReady = sinceBreed >= BREED_COOLDOWN_TICKS;
                }

                // Çiftleşme moduna girdiğinde zamanı kaydet
                if (isInLove) {
                    lastBreedTime.put(id, currentTick);
                }

                // Köpeğin üstündeki pozisyon
                double x = wolf.getX();
                double y = wolf.getY() + wolf.getHeight() + 0.3;
                double z = wolf.getZ();

                if (isInLove) {
                    // Aşk modunda - pembe kalp parçacığı (vanilla davranış)
                    // biz ekstra bir şey göstermiyoruz, zaten kalpler var
                } else if (breedReady && lastBreedTime.containsKey(id)) {
                    // Çiftleşmeye HAZIR - mor parçacık
                    spawnParticles(world, x, y, z, "purple");
                } else if (sinceLastFed <= HUNGRY_AFTER_TICKS) {
                    // Doymuş / yedi - yeşil parçacık
                    spawnParticles(world, x, y, z, "green");
                } else {
                    // Aç - kırmızı parçacık
                    spawnParticles(world, x, y, z, "red");
                }
            });
        });
    }

    private void spawnParticles(World world, double x, double y, double z, String color) {
        switch (color) {
            case "green":
                // Yeşil = Happy villager parçacığı
                world.addParticle(ParticleTypes.HAPPY_VILLAGER,
                        x, y, z, 0, 0.1, 0);
                break;
            case "red":
                // Kırmızı = Damage parçacığı (kırmızı)
                world.addParticle(ParticleTypes.DAMAGE_INDICATOR,
                        x, y, z, 0, 0.1, 0);
                break;
            case "purple":
                // Mor/pembe = Witch parçacığı
                world.addParticle(ParticleTypes.WITCH,
                        x, y, z, 0, 0.1, 0);
                break;
        }
    }
}
