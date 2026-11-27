package dev.encantamientos;

import java.util.EnumSet;
import java.util.Set;
import java.util.function.Predicate;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Trident;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockIgniteEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerShearEntityEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

/** Detecta cuándo un objeto se usa para lo que está hecho. */
final class UseListener implements Listener {
    /** Daños que la armadura sí reduce o recibe. */
    private static final Set<DamageCause> ARMOR_CAUSES = EnumSet.of(
            DamageCause.ENTITY_ATTACK, DamageCause.ENTITY_SWEEP_ATTACK, DamageCause.PROJECTILE,
            DamageCause.FIRE, DamageCause.FIRE_TICK, DamageCause.LAVA, DamageCause.HOT_FLOOR,
            DamageCause.CONTACT, DamageCause.BLOCK_EXPLOSION, DamageCause.ENTITY_EXPLOSION,
            DamageCause.LIGHTNING, DamageCause.FALLING_BLOCK, DamageCause.THORNS);

    private final EncantamientosPlugin plugin;
    private final Enchanter enchanter;

    UseListener(EncantamientosPlugin plugin, Enchanter enchanter) {
        this.plugin = plugin;
        this.enchanter = enchanter;
    }

    /** Ranura de la mano que sostiene un objeto que cumple la condición (principal primero). */
    private static EquipmentSlot holding(Player player, Predicate<Material> test) {
        if (test.test(player.getInventory().getItemInMainHand().getType())) {
            return EquipmentSlot.HAND;
        }
        if (test.test(player.getInventory().getItemInOffHand().getType())) {
            return EquipmentSlot.OFF_HAND;
        }
        return null;
    }

    // ------------------------------------------------------------ herramientas

    /** Pico, hacha, pala, azada y tijeras: al romper un bloque para el que sirven. */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBreak(BlockBreakEvent e) {
        Player player = e.getPlayer();
        ItemStack tool = player.getInventory().getItemInMainHand();
        if (!Items.isMiningTool(tool.getType()) || !e.getBlock().isPreferredTool(tool)) {
            return;
        }
        enchanter.apply(player, EquipmentSlot.HAND);
    }

    /** Azada, hacha y pala: al arar, pelar troncos o hacer caminos. */
    @EventHandler(priority = EventPriority.MONITOR)
    public void onInteract(PlayerInteractEvent e) {
        if (e.getAction() != Action.RIGHT_CLICK_BLOCK || e.getClickedBlock() == null
                || e.getHand() == null || e.useInteractedBlock() == Event.Result.DENY) {
            return;
        }
        Player player = e.getPlayer();
        EquipmentSlot hand = e.getHand();
        ItemStack item = player.getInventory().getItem(hand);
        if (item == null || !Items.isUtilityTool(item.getType())) {
            return;
        }
        Block block = e.getClickedBlock();
        Material before = block.getType();
        Bukkit.getScheduler().runTask(plugin, () -> {
            if (player.isOnline() && block.getType() != before) {
                enchanter.apply(player, hand);
            }
        });
    }

    /** Tijeras: al esquilar. */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onShear(PlayerShearEntityEvent e) {
        enchanter.apply(e.getPlayer(), holding(e.getPlayer(), Items::isShears));
    }

    /** Caña de pescar: al pescar algo. */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onFish(PlayerFishEvent e) {
        if (e.getState() != PlayerFishEvent.State.CAUGHT_FISH
                && e.getState() != PlayerFishEvent.State.CAUGHT_ENTITY) {
            return;
        }
        enchanter.apply(e.getPlayer(), holding(e.getPlayer(), Items::isFishingRod));
    }

    /** Mechero: al encender fuego. */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onIgnite(BlockIgniteEvent e) {
        Player player = e.getPlayer();
        if (player == null || e.getCause() != BlockIgniteEvent.IgniteCause.FLINT_AND_STEEL) {
            return;
        }
        enchanter.apply(player, holding(player, Items::isFlintAndSteel));
    }

    // ------------------------------------------------------------ armas

    /** Espada, hacha, maza, tridente y lanza: al golpear a una criatura. */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onAttack(EntityDamageByEntityEvent e) {
        if (!(e.getDamager() instanceof Player player) || !(e.getEntity() instanceof LivingEntity)
                || e.getEntity() instanceof ArmorStand || e.getCause() != DamageCause.ENTITY_ATTACK) {
            return;
        }
        if (Items.isMelee(player.getInventory().getItemInMainHand().getType())) {
            enchanter.apply(player, EquipmentSlot.HAND);
        }
    }

    /** Arco y ballesta: al disparar. */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onShoot(EntityShootBowEvent e) {
        if (e.getEntity() instanceof Player player) {
            enchanter.apply(player, holding(player, Items::isBow));
        }
    }

    /** Tridente: al lanzarlo (se encanta el tridente que vuela y que luego recoges). */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onThrow(ProjectileLaunchEvent e) {
        if (e.getEntity() instanceof Trident trident && trident.getShooter() instanceof Player player) {
            ItemStack stack = trident.getItemStack();
            if (enchanter.applyToStack(player, stack)) {
                trident.setItemStack(stack);
            }
        }
    }

    // ------------------------------------------------------------ armadura y escudo

    /** Armadura: al recibir daño. Escudo: al bloquear. */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDamaged(EntityDamageEvent e) {
        if (!(e.getEntity() instanceof Player player) || e.getFinalDamage() <= 0) {
            return;
        }
        if (player.isBlocking()) {
            enchanter.apply(player, holding(player, Items::isShield));
        }
        if (ARMOR_CAUSES.contains(e.getCause())) {
            enchanter.applyArmor(player);
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        enchanter.forget(e.getPlayer().getUniqueId());
    }
}
