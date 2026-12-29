package me.neouhc;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.FishHook;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.event.player.PlayerItemDamageEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

public final class RodListener implements Listener {
   private static final double DAMAGE = 0.0001;
   private static final int PULL_WEAR = 5;
   private final NeoUHC plugin;
   private final Set<UUID> struck = new HashSet<>();

   public RodListener(NeoUHC plugin) {
      this.plugin = plugin;
   }

   @EventHandler(ignoreCancelled = true)
   public void onHookHit(ProjectileHitEvent e) {
      if (e.getEntity() instanceof FishHook hook
         && hook.getShooter() instanceof Player attacker
         && e.getHitEntity() instanceof Player victim) {
         this.strike(hook, attacker, victim);
      }
   }

   @EventHandler(ignoreCancelled = true)
   public void onCast(PlayerFishEvent e) {
      if (e.getState() == PlayerFishEvent.State.FISHING && this.enabled()) {
         FishHook hook = e.getHook();
         double speed = this.plugin.getConfig().getDouble("fishing-rod.cast-speed", 1.5);
         hook.setVelocity(hook.getVelocity().multiply(Math.max(0.5, Math.min(speed, 3.0))));
         this.follow(hook, e.getPlayer());
      }
   }

   @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
   public void onReel(PlayerFishEvent e) {
      if (e.getState() != PlayerFishEvent.State.CAUGHT_ENTITY || !(e.getCaught() instanceof Player)) {
         return;
      }

      if (this.enabled() && !this.plugin.getConfig().getBoolean("fishing-rod.pull-players", false)) {
         e.setCancelled(true);
         e.getHook().remove();
         this.wear(e.getPlayer(), e.getHand());
      }
   }

   @EventHandler(ignoreCancelled = true)
   public void onRodWear(PlayerItemDamageEvent e) {
      if (this.enabled() && e.getItem().getType() == Material.FISHING_ROD) {
         e.setDamage(this.scaled(e.getDamage()));
      }
   }

   private void follow(FishHook hook, Player attacker) {
      new BukkitRunnable() {
         private Location last = hook.getLocation();

         @Override
         public void run() {
            if (!hook.isValid() || hook.isOnGround() || hook.getHookedEntity() != null) {
               RodListener.this.struck.remove(hook.getUniqueId());
               this.cancel();
               return;
            }

            Location now = hook.getLocation();
            Player victim = RodListener.this.findHit(this.last, now, attacker);
            this.last = now;
            if (victim != null) {
               hook.setHookedEntity(victim);
               RodListener.this.strike(hook, attacker, victim);
            }
         }
      }.runTaskTimer(this.plugin, 1L, 1L);
   }

   Player findHit(Location from, Location to, Player attacker) {
      if (from.getWorld() != to.getWorld()) {
         return null;
      }

      double margin = this.plugin.getConfig().getDouble("fishing-rod.hit-margin", 0.35);
      Vector start = from.toVector();
      Vector path = to.toVector().subtract(start);
      double length = path.length();
      Player closest = null;
      double best = Double.MAX_VALUE;

      for (Player victim : to.getWorld().getPlayers()) {
         if (victim.equals(attacker) || !this.canBeHit(attacker, victim)) {
            continue;
         }

         var box = victim.getBoundingBox().expand(margin);
         if (box.contains(start) || length > 1.0E-4 && box.rayTrace(start, path, length) != null) {
            double distance = victim.getLocation().toVector().distanceSquared(start);
            if (distance < best) {
               best = distance;
               closest = victim;
            }
         }
      }

      return closest;
   }

   private void strike(FishHook hook, Player attacker, Player victim) {
      if (!this.enabled() || !this.plugin.isPvp() || attacker.equals(victim) || !this.canBeHit(attacker, victim)) {
         return;
      }

      if (!this.struck.add(hook.getUniqueId())) {
         return;
      }

      int ticks = victim.getNoDamageTicks();
      double lastDamage = victim.getLastDamage();
      victim.setNoDamageTicks(0);
      victim.damage(DAMAGE, attacker);
      boolean hit = victim.getNoDamageTicks() > 0;
      victim.setNoDamageTicks(ticks);
      victim.setLastDamage(lastDamage);
      if (hit) {
         victim.setVelocity(this.knockback(attacker, victim));
      }
   }

   private boolean enabled() {
      return this.plugin.getConfig().getBoolean("fishing-rod.enabled", true);
   }

   private boolean canBeHit(Player attacker, Player victim) {
      GameMode mode = victim.getGameMode();
      if (mode != GameMode.SURVIVAL && mode != GameMode.ADVENTURE) {
         return false;
      }

      return this.plugin.getConfig().getBoolean("friendly-fire", false)
         || !this.plugin.teams().sameTeam(attacker.getUniqueId(), victim.getUniqueId());
   }

   private int scaled(int damage) {
      double multiplier = Math.max(1.0, this.plugin.getConfig().getDouble("fishing-rod.durability-multiplier", 1.5));
      double value = damage / multiplier;
      int whole = (int)value;
      return ThreadLocalRandom.current().nextDouble() < value - whole ? whole + 1 : whole;
   }

   private void wear(Player player, EquipmentSlot hand) {
      if (player.getGameMode() == GameMode.CREATIVE) {
         return;
      }

      PlayerInventory inventory = player.getInventory();
      EquipmentSlot slot = hand != null ? hand
         : inventory.getItemInMainHand().getType() == Material.FISHING_ROD ? EquipmentSlot.HAND : EquipmentSlot.OFF_HAND;
      ItemStack rod = slot == EquipmentSlot.HAND ? inventory.getItemInMainHand() : inventory.getItemInOffHand();
      if (rod.getType() != Material.FISHING_ROD) {
         return;
      }

      ItemMeta meta = rod.getItemMeta();
      if (!(meta instanceof Damageable damageable) || meta.isUnbreakable()) {
         return;
      }

      int unbreaking = rod.getEnchantmentLevel(Enchantment.UNBREAKING);
      int points = 0;
      for (int i = this.scaled(PULL_WEAR); i > 0; i--) {
         if (ThreadLocalRandom.current().nextInt(unbreaking + 1) == 0) {
            points++;
         }
      }

      if (damageable.getDamage() + points >= rod.getType().getMaxDurability()) {
         rod = null;
         player.playSound(player.getLocation(), Sound.ENTITY_ITEM_BREAK, 1.0F, 1.0F);
      } else {
         damageable.setDamage(damageable.getDamage() + points);
         rod.setItemMeta(meta);
      }

      if (slot == EquipmentSlot.HAND) {
         inventory.setItemInMainHand(rod);
      } else {
         inventory.setItemInOffHand(rod);
      }
   }

   private Vector knockback(Player attacker, Player victim) {
      double horizontal = this.plugin.getConfig().getDouble("fishing-rod.knockback-horizontal", 0.4);
      double vertical = this.plugin.getConfig().getDouble("fishing-rod.knockback-vertical", 0.4);
      double x = victim.getLocation().getX() - attacker.getLocation().getX();
      double z = victim.getLocation().getZ() - attacker.getLocation().getZ();
      double length = Math.hypot(x, z);
      if (length < 1.0E-4) {
         Vector look = attacker.getLocation().getDirection();
         x = look.getX();
         z = look.getZ();
         length = Math.max(Math.hypot(x, z), 1.0E-4);
      }

      Vector current = victim.getVelocity();
      return new Vector(
         current.getX() / 2.0 + x / length * horizontal,
         Math.min(current.getY() / 2.0 + vertical, vertical),
         current.getZ() / 2.0 + z / length * horizontal
      );
   }
}
