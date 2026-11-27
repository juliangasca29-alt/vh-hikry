package dev.encantamientos;

import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

/** Elige y agrega encantamientos aleatorios a los objetos. */
final class Enchanter {
    record Applied(Enchantment enchantment, int level) {}

    private final Random random = new Random();
    private final Map<UUID, Integer> armorTicks = new HashMap<>();
    private final Set<String> disabled = new HashSet<>();

    private boolean active = true;
    private int levelCap = 255;
    private boolean curses = false;
    private boolean conflicts = false;
    private boolean ignoreCreative = true;
    private boolean showMessage = true;
    private int armorCooldown = 10;

    void load(FileConfiguration cfg) {
        active = cfg.getBoolean("activo", true);
        levelCap = Math.max(1, Math.min(255, cfg.getInt("nivel-maximo", 255)));
        curses = cfg.getBoolean("incluir-maldiciones", false);
        conflicts = cfg.getBoolean("permitir-conflictos", false);
        ignoreCreative = cfg.getBoolean("ignorar-creativo", true);
        showMessage = cfg.getBoolean("mostrar-mensaje", true);
        armorCooldown = Math.max(0, cfg.getInt("cooldown-armadura-ticks", 10));
        disabled.clear();
        for (String key : cfg.getStringList("encantamientos-desactivados")) {
            disabled.add(key.toLowerCase(java.util.Locale.ROOT));
        }
    }

    boolean isActive() {
        return active;
    }

    void setActive(boolean value) {
        active = value;
    }

    int levelCap() {
        return levelCap;
    }

    /** ¿Se le aplica la mecánica a este jugador? */
    boolean canUse(Player player) {
        if (!active || !player.hasPermission("encantamientos.usar")) {
            return false;
        }
        GameMode mode = player.getGameMode();
        if (mode == GameMode.SPECTATOR) {
            return false;
        }
        return !(ignoreCreative && mode == GameMode.CREATIVE);
    }

    /** Agrega un encantamiento al objeto que el jugador lleva en esa ranura. */
    boolean apply(Player player, EquipmentSlot slot) {
        if (slot == null || !canUse(player)) {
            return false;
        }
        ItemStack item = player.getInventory().getItem(slot);
        if (item == null || item.getType().isAir()) {
            return false;
        }
        Applied applied = enchantStack(item);
        if (applied == null) {
            return false;
        }
        player.getInventory().setItem(slot, item);
        notify(player, applied);
        return true;
    }

    /** Agrega un encantamiento a un ítem suelto (por ejemplo un tridente lanzado). */
    boolean applyToStack(Player player, ItemStack item) {
        if (!canUse(player) || item == null || item.getType().isAir()) {
            return false;
        }
        Applied applied = enchantStack(item);
        if (applied == null) {
            return false;
        }
        notify(player, applied);
        return true;
    }

    /** Aplica a las 4 piezas de armadura, respetando la pausa entre aplicaciones. */
    void applyArmor(Player player) {
        if (!canUse(player)) {
            return;
        }
        int now = Bukkit.getCurrentTick();
        Integer last = armorTicks.get(player.getUniqueId());
        if (last != null && now - last < armorCooldown) {
            return;
        }
        armorTicks.put(player.getUniqueId(), now);
        for (EquipmentSlot slot : new EquipmentSlot[] {
                EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            ItemStack item = player.getInventory().getItem(slot);
            if (item != null && Items.isArmor(item.getType())) {
                apply(player, slot);
            }
        }
    }

    void forget(UUID id) {
        armorTicks.remove(id);
    }

    // ------------------------------------------------------------------ lógica

    private Applied enchantStack(ItemStack item) {
        Applied applied = choose(item);
        if (applied == null) {
            return null;
        }
        item.editMeta(meta -> meta.addEnchant(applied.enchantment(), applied.level(), true));
        return applied;
    }

    private Applied choose(ItemStack item) {
        Map<Enchantment, Integer> current = item.getEnchantments();
        List<Enchantment> options = new ArrayList<>();
        List<Enchantment> noBenefit = new ArrayList<>();

        for (Enchantment enchantment : RegistryAccess.registryAccess().getRegistry(RegistryKey.ENCHANTMENT)) {
            if (!enchantment.canEnchantItem(item)) {
                continue;
            }
            if (disabled.contains(enchantment.getKey().asString())) {
                continue;
            }
            if (!curses && enchantment.isCursed()) {
                continue;
            }
            int level = current.getOrDefault(enchantment, 0);
            if (level >= levelCap) {
                continue;
            }
            if (level == 0 && !conflicts && conflictsWithAny(enchantment, current)) {
                continue;
            }
            // Los que ya tiene y solo tienen un nivel útil no mejoran al subirlos: último recurso.
            if (level > 0 && enchantment.getMaxLevel() <= 1) {
                noBenefit.add(enchantment);
                continue;
            }
            options.add(enchantment);
        }

        List<Enchantment> pool = options.isEmpty() ? noBenefit : options;
        if (pool.isEmpty()) {
            return null;
        }
        Enchantment chosen = pool.get(random.nextInt(pool.size()));
        return new Applied(chosen, current.getOrDefault(chosen, 0) + 1);
    }

    private boolean conflictsWithAny(Enchantment candidate, Map<Enchantment, Integer> current) {
        for (Enchantment existing : current.keySet()) {
            if (!existing.equals(candidate) && candidate.conflictsWith(existing)) {
                return true;
            }
        }
        return false;
    }

    private void notify(Player player, Applied applied) {
        if (!showMessage) {
            return;
        }
        player.sendActionBar(Component.text("\u2726 ", NamedTextColor.GOLD)
                .append(applied.enchantment().displayName(applied.level())));
    }
}
