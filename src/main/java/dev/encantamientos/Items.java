package dev.encantamientos;

import org.bukkit.Material;

/** Clasifica los objetos según para qué se usan. */
final class Items {
    private Items() {}

    static boolean isArmor(Material m) {
        String n = m.name();
        return n.endsWith("_HELMET") || n.endsWith("_CHESTPLATE") || n.endsWith("_LEGGINGS")
                || n.endsWith("_BOOTS") || n.equals("ELYTRA");
    }

    /** Armas cuerpo a cuerpo. */
    static boolean isMelee(Material m) {
        String n = m.name();
        return n.endsWith("_SWORD") || n.endsWith("_AXE") || n.endsWith("_SPEAR")
                || n.equals("TRIDENT") || n.equals("MACE");
    }

    /** Herramientas para romper bloques. */
    static boolean isMiningTool(Material m) {
        String n = m.name();
        return n.endsWith("_PICKAXE") || n.endsWith("_AXE") || n.endsWith("_SHOVEL")
                || n.endsWith("_HOE") || n.equals("SHEARS");
    }

    /** Herramientas que transforman bloques con clic derecho (arar, pelar, hacer camino). */
    static boolean isUtilityTool(Material m) {
        String n = m.name();
        return n.endsWith("_AXE") || n.endsWith("_SHOVEL") || n.endsWith("_HOE");
    }

    static boolean isBow(Material m) {
        return m == Material.BOW || m == Material.CROSSBOW;
    }

    static boolean isFishingRod(Material m) {
        return m == Material.FISHING_ROD;
    }

    static boolean isShears(Material m) {
        return m == Material.SHEARS;
    }

    static boolean isFlintAndSteel(Material m) {
        return m == Material.FLINT_AND_STEEL;
    }

    static boolean isShield(Material m) {
        return m == Material.SHIELD;
    }
}
