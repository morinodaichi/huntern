package com.hunternpc;

import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.ProtocolManager;
import com.hunternpc.commands.NPCCommand;
import com.hunternpc.listeners.InteractListener;
import com.hunternpc.listeners.JoinListener;
import com.hunternpc.manager.NPCManager;
import com.hunternpc.utils.ConfigManager;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.logging.Level;

public class HunterNPC extends JavaPlugin {

    // Instância Singleton
    private static HunterNPC instance;
    
    // ProtocolLib
    private ProtocolManager protocolManager;

    // Nossos Gerenciadores
    private ConfigManager configManager;
    private NPCManager npcManager;

    @Override
    public void onEnable() {
        instance = this;

        // 1. Branding no Console
        getLogger().info("§8§m----------------------------------------");
        getLogger().info(" §4HunterNPCs Awaken §7- §fv" + getDescription().getVersion());
        getLogger().info(" §7Status: §aIniciando Protocolos de Invocação...");
        getLogger().info("§8§m----------------------------------------");

        // 2. Verificar ProtocolLib (Essencial)
        if (getServer().getPluginManager().getPlugin("ProtocolLib") == null) {
            getLogger().log(Level.SEVERE, "ERRO CRÍTICO: ProtocolLib não encontrado! Desabilitando.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        
        // Inicializa a API de pacotes
        this.protocolManager = ProtocolLibrary.getProtocolManager();

        // 3. Inicializar Managers (A Ordem importa!)
        // Primeiro carregamos as configs
        this.configManager = new ConfigManager(this);
        
        // Depois o gerente de NPCs (que precisa das configs)
        this.npcManager = new NPCManager(this);
        this.npcManager.loadNPCs(); // Lê o npcs.yml e cria os objetos na memória

        // 4. Registrar Comandos
        // Define que /hunternpc (e /hnpc) será tratado pela classe NPCCommand
        if (getCommand("hunternpc") != null) {
            getCommand("hunternpc").setExecutor(new NPCCommand(this));
            getCommand("hunternpc").setTabCompleter(new NPCCommand(this));
        }

        // 5. Registrar Eventos (Listeners)
        registerListeners();

        getLogger().info("§aTodos os sistemas operacionais. Os NPCs estão vivos.");
    }

    @Override
    public void onDisable() {
        getLogger().info("Desativando HunterNPCs e removendo entidades...");
        
        // Remove listeners do ProtocolLib para evitar vazamento de memória
        if (protocolManager != null) {
            protocolManager.removePacketListeners(this);
        }

        // Aqui poderíamos forçar o despawn visual dos NPCs se quiséssemos ser perfeccionistas,
        // mas como o server vai fechar, os clientes desconectam de qualquer forma.
    }

    private void registerListeners() {
        // Listener Bukkit (Entrada de Jogador)
        getServer().getPluginManager().registerEvents(new JoinListener(this), this);

        // Listener ProtocolLib (Cliques nos NPCs)
        // Esse é diferente! Não usa o PluginManager do Bukkit.
        protocolManager.addPacketListener(new InteractListener(this));
    }

    /* --- Getters Estáticos & API --- */

    public static HunterNPC getInstance() {
        return instance;
    }

    public ProtocolManager getProtocolManager() {
        return protocolManager;
    }

    public NPCManager getNPCManager() {
        return npcManager;
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }
}