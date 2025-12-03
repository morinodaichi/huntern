package com.hunternpc.utils;

import com.hunternpc.HunterNPC;
import com.hunternpc.model.NPCData;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;

public class ConfigManager {

    private final HunterNPC plugin;
    private File file;
    private FileConfiguration config;

    public ConfigManager(HunterNPC plugin) {
        this.plugin = plugin;
        // Prepara o arquivo npcs.yml
        this.file = new File(plugin.getDataFolder(), "npcs.yml");
        if (!file.exists()) {
            plugin.saveResource("npcs.yml", false);
        }
        this.config = YamlConfiguration.loadConfiguration(file);
    }

    /**
     * Lê todos os NPCs definidos no arquivo e retorna uma lista de objetos.
     */
    public List<NPCData> loadAllNPCs() {
        List<NPCData> loadedNPCs = new ArrayList<>();
        
        // Verifica se a seção "npcs" existe
        if (!config.isConfigurationSection("npcs")) {
            return loadedNPCs;
        }

        ConfigurationSection section = config.getConfigurationSection("npcs");
        for (String id : section.getKeys(false)) {
            try {
                NPCData npc = loadSingleNPC(id, section.getConfigurationSection(id));
                if (npc != null) {
                    loadedNPCs.add(npc);
                }
            } catch (Exception e) {
                plugin.getLogger().log(Level.WARNING, "Erro ao carregar NPC: " + id, e);
            }
        }
        
        return loadedNPCs;
    }

    private NPCData loadSingleNPC(String id, ConfigurationSection section) {
        // 1. Carrega Nome e Skin
        String displayName = ChatColor.translateAlternateColorCodes('&', section.getString("display_name", "&7NPC"));
        
        String skinValue = section.getString("skin.value", "");
        String signature = section.getString("skin.signature", "");
        NPCData.SkinData skin = new NPCData.SkinData(skinValue, signature);

        // 2. Carrega Localização (Pode ser null se for apenas catálogo)
        Location location = null;
        if (section.isConfigurationSection("location")) {
            location = parseLocation(section.getConfigurationSection("location"));
        }

        // 3. Cria o objeto
        NPCData npc = new NPCData(id, displayName, location, skin);

        // 4. Carrega configurações extras
        npc.setLookAtPlayer(section.getBoolean("settings.look_at_player", true));
        npc.setActions(section.getStringList("actions"));

        return npc;
    }

    /**
     * Salva a nova localização de um NPC no arquivo.
     * Usado quando damos /hnpc spawn
     */
    public void saveLocation(String id, Location loc) {
        String path = "npcs." + id + ".location";
        
        config.set(path + ".world", loc.getWorld().getName());
        config.set(path + ".x", loc.getX());
        config.set(path + ".y", loc.getY());
        config.set(path + ".z", loc.getZ());
        config.set(path + ".yaw", loc.getYaw());
        config.set(path + ".pitch", loc.getPitch());
        
        saveFile();
    }

    public void reload() {
        this.config = YamlConfiguration.loadConfiguration(file);
    }

    private void saveFile() {
        try {
            config.save(file);
        } catch (IOException e) {
            plugin.getLogger().log(Level.SEVERE, "Nao foi possivel salvar o npcs.yml", e);
        }
    }

    // Utilitário para ler Location do YAML
    private Location parseLocation(ConfigurationSection section) {
        if (section == null) return null;
        
        String worldName = section.getString("world");
        if (worldName == null) return null;

        World world = Bukkit.getWorld(worldName);
        if (world == null) return null; // Mundo não carregado ainda

        double x = section.getDouble("x");
        double y = section.getDouble("y");
        double z = section.getDouble("z");
        float yaw = (float) section.getDouble("yaw");
        float pitch = (float) section.getDouble("pitch");

        return new Location(world, x, y, z, yaw, pitch);
    }
}