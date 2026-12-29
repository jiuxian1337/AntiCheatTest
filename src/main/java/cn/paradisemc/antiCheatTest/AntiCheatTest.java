package cn.paradisemc.antiCheatTest;

import cn.paradisemc.antiCheatTest.commands.*;
import cn.paradisemc.antiCheatTest.config.ConfigManager;
import cn.paradisemc.antiCheatTest.listeners.*;
import cn.paradisemc.antiCheatTest.placeholderapi.AntiCheatExpansion;
import com.comphenix.protocol.ProtocolLibrary;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

public final class AntiCheatTest extends JavaPlugin {
    @Getter
    private static AntiCheatTest instance;
    @Getter
    private ConfigManager configManager;

    @Override
    public void onEnable() {
        if (instance != null) {
            Bukkit.getServer().getLogger().severe("不能重复加载");
            return;
        }
        instance = this;
        this.configManager = new ConfigManager(this);
        this.configManager.init();

        Bukkit.getPluginManager().registerEvents(new BlockListener(), this);
        Bukkit.getPluginManager().registerEvents(new DamageListener(), this);
        Bukkit.getPluginManager().registerEvents(new InteractionListener(), this);
        Bukkit.getPluginManager().registerEvents(new DeathListener(), this);
        Bukkit.getPluginManager().registerEvents(new ChestListener(), this);
        Bukkit.getPluginManager().registerEvents(new BedListener(), this);
        BedListener.registerPacketListener(this);

        if (Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null) {
            new AntiCheatExpansion().register();
        }

        this.getCommand("damage").setExecutor(new DamageCommand());
        this.getCommand("fly").setExecutor(new FlyCommand());
        this.getCommand("clear").setExecutor(new ClearCommand());
        this.getCommand("spawn").setExecutor(new SpawnCommand());
        this.getCommand("gma").setExecutor(new GmaCommand());
        this.getCommand("gmc").setExecutor(new GmcCommand());
        this.getCommand("gms").setExecutor(new GmsCommand());
        this.getCommand("gmsp").setExecutor(new GmspCommand());
        this.getCommand("back").setExecutor(new BackCommand());
        this.getCommand("kill").setExecutor(new KillCommand());
        this.getCommand("give").setExecutor(new GiveCommand());
        this.getCommand("effect").setExecutor(new EffectCommand());
        this.getCommand("chestclear").setExecutor(new ChestClearCommand());
        this.getCommand("actreload").setExecutor(new CommandReload());

        ClearBlock.run();
        Bukkit.getServer().getLogger().info("AntiCheatTest 启动了");

    }

    @Override
    public void onDisable() {
        if (configManager != null) {
            configManager.shutdown();
        }
        ProtocolLibrary.getProtocolManager().removePacketListeners(this);
        Bukkit.getServer().getLogger().info("AntiCheatTest 被害死了");
    }
}
