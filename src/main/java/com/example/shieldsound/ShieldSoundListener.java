package com.example.shieldsound;

import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.ItemStack;

/**
 * 仅在服务端确认伤害真的被盾牌挡下时播放格挡音效。
 */
public class ShieldSoundListener implements Listener {

    @SuppressWarnings("deprecation")
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }

        // 必须处于格挡状态，且主手/副手拿的确实是盾牌
        if (!player.isBlocking() || !isHoldingShield(player)) {
            return;
        }

        // BLOCKING 修正值由服务端按真实格挡判定计算：
        // 只有伤害确实被盾牌挡下时才小于 0；背面命中、穿透箭、荆棘、
        // 被保护插件清零的伤害等情况均为 0，不会播放音效。
        if (!event.isApplicable(EntityDamageEvent.DamageModifier.BLOCKING)
                || event.getDamage(EntityDamageEvent.DamageModifier.BLOCKING) >= 0.0) {
            return;
        }

        // 玩家对玩家的伤害要求世界 PVP 开启；怪物/环境伤害不受此限制。
        // 监听器使用 MONITOR + ignoreCancelled，区域保护插件取消的伤害不会执行到这里。
        if (isPvpDamage(event) && !player.getWorld().getPVP()) {
            return;
        }

        player.getWorld().playSound(player.getLocation(), Sound.ITEM_SHIELD_BLOCK, 1.0f, 1.0f);
    }

    private static boolean isHoldingShield(Player player) {
        ItemStack mainHand = player.getInventory().getItemInMainHand();
        if (mainHand.getType() == Material.SHIELD) {
            return true;
        }
        return player.getInventory().getItemInOffHand().getType() == Material.SHIELD;
    }

    private static boolean isPvpDamage(EntityDamageEvent event) {
        Entity causing = event.getDamageSource().getCausingEntity();
        if (causing instanceof Player) {
            return true;
        }
        Entity direct = event.getDamageSource().getDirectEntity();
        return direct instanceof Projectile projectile && projectile.getShooter() instanceof Player;
    }
}
