package dev.encantamientos;

import java.util.List;
import java.util.Locale;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;

/** /encantamientos [estado|activar|desactivar|recargar] */
final class EncantamientosCommand implements TabExecutor {
    private static final List<String> SUBS = List.of("estado", "activar", "desactivar", "recargar");

    private final EncantamientosPlugin plugin;
    private final Enchanter enchanter;

    EncantamientosCommand(EncantamientosPlugin plugin, Enchanter enchanter) {
        this.plugin = plugin;
        this.enchanter = enchanter;
    }

    private void say(CommandSender to, String text, NamedTextColor color) {
        to.sendMessage(Component.text("[Encantamientos] ", NamedTextColor.GOLD)
                .append(Component.text(text, color)));
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("encantamientos.admin")) {
            say(sender, "No tienes permiso para usar este comando.", NamedTextColor.RED);
            return true;
        }
        String sub = args.length == 0 ? "estado" : args[0].toLowerCase(Locale.ROOT);
        switch (sub) {
            case "estado" -> say(sender, "Mecánica " + (enchanter.isActive() ? "activada" : "desactivada")
                    + " · nivel máximo: " + enchanter.levelCap(), NamedTextColor.GRAY);
            case "activar" -> {
                enchanter.setActive(true);
                plugin.saveActive(true);
                say(sender, "Mecánica activada.", NamedTextColor.GREEN);
            }
            case "desactivar" -> {
                enchanter.setActive(false);
                plugin.saveActive(false);
                say(sender, "Mecánica desactivada.", NamedTextColor.RED);
            }
            case "recargar" -> {
                plugin.reload();
                say(sender, "Configuración recargada.", NamedTextColor.GREEN);
            }
            default -> say(sender, "Uso: /" + label + " [estado|activar|desactivar|recargar]", NamedTextColor.GRAY);
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1 && sender.hasPermission("encantamientos.admin")) {
            String p = args[0].toLowerCase(Locale.ROOT);
            return SUBS.stream().filter(s -> s.startsWith(p)).toList();
        }
        return List.of();
    }
}
