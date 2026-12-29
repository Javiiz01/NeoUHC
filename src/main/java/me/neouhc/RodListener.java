package me.neouhc;

import org.bukkit.GameMode;
import org.bukkit.entity.FishHook;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.util.Vector;

public final class RodListener implements Listener {
   private static final double DAMAGE = 0.0001;
   private final NeoUHC plugin;

   public RodListener(NeoUHC plugin) {
      this.plugin = plugin;
   }

   @EventHandler(ignoreCancelled = true)
   public void onHookHit(ProjectileHitEvent e) {
      if (!this.plugin.getConfig().getBoolean("fishing-rod.enabled", true) || !this.plugin.isPvp()) {
         return;
      }

      if (e.getEntity() instanceof FishHook hook
         && hook.getShooter() instanceof Player attacker
         && e.getHitEntity() instanceof Player victim
         && !attacker.equals(victim)
         && this.canBeHit(attacker, victim)) {
         int before = victim.getNoDamageTicks();
         if (before > victim.getMaximumNoDamageTicks() / 2) {
            return;
         }

         victim.damage(DAMAGE, attacker);
         if (victim.getNoDamageTicks() > before) {
            victim.setVelocity(this.knockback(attacker, victim));
         }
      }
   }

   private boolean canBeHit(Player attacker, Player victim) {
      GameMode mode = victim.getGameMode();
      if (mode != GameMode.SURVIVAL && mode != GameMode.ADVENTURE) {
         return false;
      }

      return this.plugin.getConfig().getBoolean("friendly-fire", false)
         || !this.plugin.teams().sameTeam(attacker.getUniqueId(), victim.getUniqueId());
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
