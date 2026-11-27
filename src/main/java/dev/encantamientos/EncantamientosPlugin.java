package dev.encantamientos;

import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

public final class EncantamientosPlugin extends JavaPlugin {
    private Enchanter enchanter;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        enchanter = new Enchanter();
        enchanter.load(getConfig());

        getServer().getPluginManager().registerEvents(new UseListener(this, enchanter), this);

        PluginCommand command = getCommand("encantamientos");
        if (command != null) {
            EncantamientosCommand handler = new EncantamientosCommand(this, enchanter);
            command.setExecutor(handler);
            command.setTabCompleter(handler);
        }
    }

    void reload() {
        reloadConfig();
        enchanter.load(getConfig());
    }

    /** Guarda en config.yml si la mecánica está activa. */
    void saveActive(boolean value) {
        getConfig().set("activo", value);
        saveConfig();
    }
}
