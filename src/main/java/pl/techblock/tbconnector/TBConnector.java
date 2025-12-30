package pl.techblock.tbconnector;

import org.bukkit.plugin.java.JavaPlugin;
import java.util.logging.Logger;

public final class TBConnector extends JavaPlugin {

    private static JavaPlugin plugin;

    @Override
    public void onEnable() {
        plugin = this;
        getServer().getPluginManager().registerEvents(new ListenerIslands(), this);
    }

    public static Logger logger(){
        return plugin.getLogger();
    }
}