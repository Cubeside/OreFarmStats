package de.cubeside.orefarmstats;

import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldguard.protection.regions.ProtectedRegion;
import io.papermc.paper.datacomponent.DataComponentTypes;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World.Environment;
import org.bukkit.block.Block;
import org.bukkit.block.data.Ageable;
import org.bukkit.block.data.type.Cake;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Chicken;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.entity.Snowball;
import org.bukkit.entity.Strider;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPistonExtendEvent;
import org.bukkit.event.block.BlockPistonRetractEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityBreedEvent;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerBucketEmptyEvent;
import org.bukkit.event.player.PlayerBucketFillEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.BoundingBox;

import java.util.UUID;

public class PlayerListener implements Listener {
    private final OreFarmStatsPlugin plugin;

    public PlayerListener(OreFarmStatsPlugin plugin) {
        this.plugin = plugin;
        plugin.getServer().getScheduler().runTaskTimer(plugin, this::onTick, 1, 1);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent e) {
        Material material = e.getBlock().getType();

        if (plugin.isOre(material) && plugin.isWorldLogged(e.getBlock().getWorld())) {
            Location loc = e.getBlock().getLocation();
            if (plugin.getKnownWorldOreLocations(loc.getWorld()).add(loc)) {
                plugin.addOreMined(e.getPlayer());
                if (plugin.isDeepOre(material)) {
                    plugin.addDeepOreMined(e.getPlayer());
                }
                /*
                 * if (plugin.isNowInEvent() && plugin.isMedal(material)) {
                 * plugin.addMedalMined(e.getPlayer(), plugin.getMedalScore(material));
                 * }
                 */
            }
        }

        if (plugin.isBuddelzeug(material) && plugin.isWorldLogged(e.getBlock().getWorld())) {
            Location loc = e.getBlock().getLocation();
            if (plugin.getKnownWorldBuddelLocations(loc.getWorld()).add(loc)) {
                plugin.addBuddeled(e.getPlayer());
            }
        }

        if (plugin.isLog(material)) {
            Location loc = e.getBlock().getLocation();
            if (!plugin.getKnownWorldLogLocations(loc.getWorld()).remove(loc)) {
                ItemStack tool = e.getPlayer().getInventory().getItemInMainHand();
                if (tool == null || tool.getEnchantmentLevel(Enchantment.EFFICIENCY) <= 5) {
                    plugin.addLogFarmed(e.getPlayer(), material);
                }
            }
        }

        if (plugin.isVeggie(material, false)) {
            if (e.getBlock().getBlockData() instanceof Ageable ageable) {
                if (ageable.getAge() == ageable.getMaximumAge()) {
                    plugin.addVeggie(e.getPlayer(), e.getBlock().getLocation());
                }
            }
        }

        if (plugin.isIceSnow(material) && plugin.isWorldLogged(e.getBlock().getWorld())) {
            Location loc = e.getBlock().getLocation();
            if (plugin.getKnownWorldIceSnowLocations(loc.getWorld()).add(loc)) {
                plugin.addIceSnowMined(e.getPlayer());
                if (plugin.isNowInEvent() && plugin.getCurrentEventWeek() >= 1) {
                    plugin.addIceSnowChristmasMined(e.getPlayer());
                }
            }
        }

        /*
        if (plugin.isNowInEvent() && material == Material.WHEAT) {
            if (e.getBlock().getBlockData() instanceof Ageable ageable) {
                if (ageable.getAge() == ageable.getMaximumAge()) {
                    plugin.addBirthdayWheatScore(e.getPlayer(), e.getBlock().getLocation());
                }
            }
        }

         * if (plugin.isNowInEvent() && plugin.isGrass(material) && plugin.isWorldLogged(e.getBlock().getWorld())) {
         * Location loc = e.getBlock().getLocation();
         * if (plugin.getKnownWorldGrasscutLocations(loc.getWorld()).add(loc)) {
         * plugin.addGrassCut(e.getPlayer());
         * }
         * }
         *
         * if (plugin.isNowInEvent() && plugin.isVeggie(material, true)) {
         * if (e.getBlock().getBlockData() instanceof Ageable ageable) {
         * if (ageable.getAge() == ageable.getMaximumAge()) {
         * plugin.addHerbstfestScore(e.getPlayer(), material, e.getBlock().getLocation());
         * }
         * } else {
         * plugin.addHerbstfestScore(e.getPlayer(), material, e.getBlock().getLocation());
         * }
         * }
         *
         * if (!plugin.isNowInEvent()) {
         * return;
         * }
         *
         * if (plugin.isHalloweenMiningMaterial(material) && plugin.isWorldLogged(e.getBlock().getWorld())) {
         * Location loc = e.getBlock().getLocation();
         * if (plugin.getKnownWorldEventOreLocations(loc.getWorld()).add(loc)) {
         * plugin.addHalloweenMiningScore(e.getPlayer());
         * }
         * }
         *
         * if (material == Material.NETHER_WART) {
         * if (e.getBlock().getBlockData() instanceof Ageable ageable) {
         * if (ageable.getAge() == ageable.getMaximumAge()) {
         * plugin.addHalloweenNetherwarzenScore(e.getPlayer(), e.getBlock().getLocation());
         * }
         * }
         *
         * }
         *
         * if (plugin.isHalloweenNetherbaumMaterial(material)) {
         * Location loc = e.getBlock().getLocation();
         * if (!plugin.getKnownWorldEventLogLocations(loc.getWorld()).remove(loc)) {
         * ItemStack tool = e.getPlayer().getInventory().getItemInMainHand();
         * if (tool == null || tool.getEnchantmentLevel(Enchantment.EFFICIENCY) <= 5) {
         * plugin.addHalloweenNetherbaumScore(e.getPlayer());
         * }
         * }
         * }
         */
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onEntityDeath(EntityDeathEvent e) {
        Player player = e.getEntity().getKiller();

        if (player == null) {
            return;
        }

        if (plugin.isMonster(e.getEntityType())) {
            Location loc = e.getEntity().getLocation();
            if (plugin.getKnownWorldMonsterLocations(loc.getWorld()).add(player.getUniqueId(), loc.getBlockX() >> 4, loc.getBlockZ() >> 4)) {
                plugin.addMonsterSlayen(player);
            }
        }

        if (!plugin.isNowInEvent()) {
            return;
        }

        if (plugin.getCurrentEventWeek() >= 2 && e.getEntityType() == EntityType.BLAZE && e.getDamageSource().getDirectEntity() instanceof Snowball) {
            Location loc = e.getEntity().getLocation();
            if (plugin.getKnownWorldEventMonsterkillingLocations(loc.getWorld()).add(player.getUniqueId(), loc.getBlockX() >> 4, loc.getBlockZ() >> 4)) {
                plugin.addChristmasBlazesScore(player);
            }
        }
        /*
         * if (plugin.isIllager(e.getEntityType()) && e.getDamageSource().getDirectEntity() instanceof Firework) {
         *   Location loc = e.getEntity().getLocation();
         *   if (plugin.getKnownWorldEventMonsterkillingLocations(loc.getWorld()).add(player.getUniqueId(), loc.getBlockX() >> 4, loc.getBlockZ() >> 4)) {
         *       plugin.addBirthdayIllagerScore(player);
         *   }
         * }
         */
        /*
         * if (plugin.isNowInEvent() && plugin.isFly(type) && player != null) {
         * plugin.addFlySwat(player);
         * }
         */
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBlockPlace(BlockPlaceEvent e) {
        if (plugin.isOre(e.getBlock().getType()) && plugin.isWorldLogged(e.getBlock().getWorld())) {
            Location loc = e.getBlock().getLocation();
            plugin.getKnownWorldOreLocations(loc.getWorld()).add(loc);
        }
        if (plugin.isLog(e.getBlock().getType())) {
            Location loc = e.getBlock().getLocation();
            plugin.getKnownWorldLogLocations(loc.getWorld()).add(loc);
        }
        if (plugin.isGrass(e.getBlock().getType())) {
            Location loc = e.getBlock().getLocation();
            plugin.getKnownWorldGrasscutLocations(loc.getWorld()).add(loc);
        }
        if (plugin.isIceSnow(e.getBlock().getType()) && plugin.isWorldLogged(e.getBlock().getWorld())) {
            Location loc = e.getBlock().getLocation();
            plugin.getKnownWorldIceSnowLocations(loc.getWorld()).add(loc);
        }
        if (!plugin.isNowInEvent()) {
            return;
        }
        if (plugin.isHalloweenMiningMaterial(e.getBlock().getType()) && plugin.isWorldLogged(e.getBlock().getWorld())) {
            Location loc = e.getBlock().getLocation();
            plugin.getKnownWorldEventOreLocations(loc.getWorld()).add(loc);
        }
        if (plugin.isHalloweenNetherbaumMaterial(e.getBlock().getType())) {
            Location loc = e.getBlock().getLocation();
            plugin.getKnownWorldEventLogLocations(loc.getWorld()).add(loc);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onCakeEat(EntityChangeBlockEvent e) {
        if (!plugin.isNowInEvent() && !plugin.isNowInKuchenNachspawnEvent()) {
            return;
        }
        if (e.getEntity() instanceof Player p) {
            if (e.getBlock().getType() != Material.CAKE) {
                return;
            }
            ProtectedRegion region = WorldGuard.getInstance().getPlatform().getRegionContainer().get(BukkitAdapter.adapt(p.getWorld())).getRegion("kuchenschmaus");
            Location loc = e.getBlock().getLocation();
            if (region == null || !region.contains(loc.getBlockX(), loc.getBlockY(), loc.getBlockZ())) {
                return;
            }
            if (e.getTo() == Material.AIR || (e.getTo() == Material.CAKE && ((Cake) e.getBlockData()).getBites() > ((Cake) e.getBlock().getBlockData()).getBites())) {
                if (plugin.isNowInEvent()) {
                    plugin.addBirthdayCakeScore(p);
                }
                if (e.getTo() == Material.AIR) {
                    plugin.getKnownWorldEatenCakeLocations(loc.getWorld()).add(loc);
                }
            }
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onFeedingLuma(PlayerInteractEntityEvent e) {
        int week = plugin.getCurrentEventWeek();
        if (!plugin.isNowInEvent() || week < 0) {
            if (e.getRightClicked().getUniqueId().equals(plugin.getReceivingEntity())) {
                Audience.audience(e.getPlayer()).sendMessage(Component.text("Aktuell gibt es kein laufendes Event, wo du ein Item abgeben könntest.", NamedTextColor.GOLD));
            }
            return;
        }
        UUID receiverId = plugin.getReceivingEntity();
        if (receiverId == null) {
            return;
        }
        if (!e.getRightClicked().getUniqueId().equals(receiverId)) {
            return;
        }
        e.setCancelled(true);
        Entity receiver = e.getRightClicked();

        ItemStack[] stacks = e.getPlayer().getInventory().getContents();
        Material giveItem = plugin.getCurrentEventMaterial(week);
        for (ItemStack item : stacks) {
            if (item != null && item.getType() == giveItem && Boolean.TRUE.equals(item.getData(DataComponentTypes.ENCHANTMENT_GLINT_OVERRIDE))) {
                Key model = item.getData(DataComponentTypes.ITEM_MODEL);
                if (model == null || model.compareTo(giveItem.key()) == 0) {
                    continue;
                }
                item.subtract();
                plugin.addChristmasLumaScore(e.getPlayer());
                receiver.getWorld().playSound(receiver.getLocation(), Sound.ENTITY_SNOW_GOLEM_DEATH, 1, 0.75f);
                BoundingBox box = receiver.getBoundingBox();
                receiver.getWorld().spawnParticle(Particle.HEART, receiver.getLocation().add(0, box.getHeight() / 2, 0), 5, box.getWidthX() / 4 + 0.1, box.getHeight() / 4 + 0.1, box.getWidthZ() / 4 + 0.1);
                return;
            }
        }
        Audience.audience(e.getPlayer()).sendMessage(Component.text("Du hast kein gültiges Item in deinem Inventar.", NamedTextColor.GOLD));
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPistonExtend(BlockPistonExtendEvent e) {
        for (Block b : e.getBlocks()) {
            if (plugin.isOre(b.getType()) && plugin.isWorldLogged(b.getWorld())) {
                Block newBlock = b.getRelative(e.getDirection());
                Location loc = newBlock.getLocation();
                plugin.getKnownWorldOreLocations(loc.getWorld()).add(loc);
            }
            if (plugin.isLog(b.getType())) {
                Block newBlock = b.getRelative(e.getDirection());
                Location loc = newBlock.getLocation();
                plugin.getKnownWorldLogLocations(loc.getWorld()).add(loc);
            }
            if (plugin.isIceSnow(b.getType()) && plugin.isWorldLogged(b.getWorld())) {
                Block newBlock = b.getRelative(e.getDirection());
                Location loc = newBlock.getLocation();
                plugin.getKnownWorldIceSnowLocations(loc.getWorld()).add(loc);
            }
            if (!plugin.isNowInEvent()) {
                return;
            }
            if (plugin.isHalloweenMiningMaterial(b.getType()) && plugin.isWorldLogged(b.getWorld())) {
                Block newBlock = b.getRelative(e.getDirection());
                Location loc = newBlock.getLocation();
                plugin.getKnownWorldEventOreLocations(loc.getWorld()).add(loc);
            }
            if (plugin.isHalloweenNetherbaumMaterial(b.getType())) {
                Block newBlock = b.getRelative(e.getDirection());
                Location loc = newBlock.getLocation();
                plugin.getKnownWorldEventLogLocations(loc.getWorld()).add(loc);
            }
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onEntityBreed(BlockPistonRetractEvent e) {
        for (Block b : e.getBlocks()) {
            if (plugin.isOre(b.getType()) && plugin.isWorldLogged(b.getWorld())) {
                Block newBlock = b.getRelative(e.getDirection());
                Location loc = newBlock.getLocation();
                plugin.getKnownWorldOreLocations(loc.getWorld()).add(loc);
            }
            if (plugin.isLog(b.getType())) {
                Block newBlock = b.getRelative(e.getDirection());
                Location loc = newBlock.getLocation();
                plugin.getKnownWorldLogLocations(loc.getWorld()).add(loc);
            }
            if (plugin.isIceSnow(b.getType()) && plugin.isWorldLogged(b.getWorld())) {
                Block newBlock = b.getRelative(e.getDirection());
                Location loc = newBlock.getLocation();
                plugin.getKnownWorldIceSnowLocations(loc.getWorld()).add(loc);
            }
            if (!plugin.isNowInEvent()) {
                return;
            }
            if (plugin.isHalloweenMiningMaterial(b.getType()) && plugin.isWorldLogged(b.getWorld())) {
                Block newBlock = b.getRelative(e.getDirection());
                Location loc = newBlock.getLocation();
                plugin.getKnownWorldEventOreLocations(loc.getWorld()).add(loc);
            }
            if (plugin.isHalloweenNetherbaumMaterial(b.getType())) {
                Block newBlock = b.getRelative(e.getDirection());
                Location loc = newBlock.getLocation();
                plugin.getKnownWorldEventLogLocations(loc.getWorld()).add(loc);
            }
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onEntityBreed(EntityBreedEvent e) {
        if (e.getBreeder() instanceof Player player) {
            plugin.getServer().getScheduler().scheduleSyncDelayedTask(plugin, () -> {
                Entity baby = e.getEntity();
                if (baby.isValid()) {
                    plugin.addAnimalBreed(player);
                    if (!plugin.isNowInEvent()) {
                        return;
                    }
                    if (baby.getType() == EntityType.COW) {
                        plugin.addBirthdayCowScore(player);
                    } else if (baby.getType() == EntityType.CHICKEN) {
                        plugin.addBirthdayChickenScore(player, ((Chicken) baby).getVariant());
                    }
                }
            }, 1L);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onEntityDamage(EntityDamageEvent event) {
        if (event.getEntity().getUniqueId().equals(plugin.getReceivingEntity())) {
            event.setCancelled(true);
        }
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }
        if (!plugin.isNowInEvent()) {
            return;
        }
        if (!plugin.isFireDamage(event.getCause())) {
            return;
        }
        plugin.addOlympicTorchScore(player, event.getFinalDamage());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlayerDeath(PlayerDeathEvent event) {
        if (!plugin.isNowInEvent()) {
            return;
        }
        if (!plugin.isFireDamage(event.getDamageSource().getDamageType())) {
            return;
        }
        plugin.addOlympicTorchScore(event.getPlayer(), -50);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBucketFill(PlayerBucketFillEvent e) {
        Block clickedBlock = e.getBlockClicked();
        if (plugin.isIceSnow(clickedBlock.getType()) && plugin.isWorldLogged(clickedBlock.getWorld())) {
            Location loc = clickedBlock.getLocation();
            if (plugin.getKnownWorldIceSnowLocations(loc.getWorld()).add(loc)) {
                plugin.addIceSnowMined(e.getPlayer());
            }
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBucketEmpty(PlayerBucketEmptyEvent e) {
        Block bucketBlock = e.getBlock();
        if (plugin.isIceSnow(bucketBlock.getType()) && plugin.isWorldLogged(bucketBlock.getWorld())) {
            Location loc = e.getBlock().getLocation();
            plugin.getKnownWorldIceSnowLocations(loc.getWorld()).add(loc);
        }
    }

    public void onTick() {
        for (Player p : plugin.getServer().getOnlinePlayers()) {
            if (p.getVehicle() instanceof Strider && p.getWorld().getEnvironment() == Environment.NETHER && plugin.isNowInEvent()) {
                Location loc = p.getLocation();
                if (plugin.getKnownWorldschreiterReiterLocations(loc.getWorld()).add(p.getUniqueId(), loc.getBlockX() >> 4, loc.getBlockZ() >> 4)) {
                    // plugin.getLogger().info("Player " + p.getName() + " moved on strider");
                    plugin.addHalloweenSchreiterreiterScore(p);
                }
            }
        }
    }
    /*
     * @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
     * public void onVehicleMove(VehicleMoveEvent e) {
     * if (plugin.isNowInEvent()) {
     * Entity vehicle = e.getVehicle();
     * if (vehicle instanceof Boat) {
     * Location pold = e.getFrom();
     * Location pnew = e.getTo();
     * if (pold.getWorld() == pnew.getWorld() && pold.getWorld() != null) {
     * double dist = pold.distance(pnew);
     * if (!Double.isNaN(dist) && !Double.isInfinite(dist) && dist > 0 && dist < 10) {
     * for (Entity passenger : vehicle.getPassengers()) {
     * if (passenger instanceof Player player) {
     * if (player.getGameMode() != GameMode.CREATIVE
     * && player.getGameMode() != GameMode.SPECTATOR) {
     * plugin.addBoatTravel(player, dist);
     * }
     * }
     * }
     * }
     * }
     * }
     * }
     * }
     */
}
