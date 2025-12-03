package com.hunternpc.manager;

import com.hunternpc.HunterNPC;
import com.hunternpc.model.NPCData;
import com.hunternpc.utils.PacketUtils;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class NPCManager {

    private final HunterNPC plugin;
    
    // Armazena os dados dos NPCs carregados (ID -> Dados)
    private final Map<String, NPCData> npcCatalog = new HashMap<>();

    // Mapeia ID da Entidade (Minecraft) para ID do NPC (String)
    // Usado para saber qual NPC o jogador clicou rapidinho
    private final Map<Integer, String> entityIdMap = new ConcurrentHashMap<>();

    // Controle de Cooldown para não spammar clique
    private final Map<UUID, Long> interactCooldowns = new HashMap<>();

    public NPCManager(HunterNPC plugin) {
        this.plugin = plugin;
    }

    /**
     * Carrega os NPCs do arquivo npcs.yml para a memória
     */
    public void loadNPCs() {
        // Limpa dados antigos para não duplicar
        npcCatalog.clear();
        entityIdMap.clear();

        // Pede ao ConfigManager para ler o arquivo
        List<NPCData> loaded = plugin.getConfigManager().loadAllNPCs();
        
        for (NPCData npc : loaded) {
            // Guarda no catálogo principal
            npcCatalog.put(npc.getId(), npc);
            
            // Mapeia o ID numérico (ex: 12345) para o ID texto (ex: "mestre_guilda")
            entityIdMap.put(npc.getEntityId(), npc.getId());
            
            plugin.getLogger().info("NPC Carregado: " + npc.getId() + " (EntityID: " + npc.getEntityId() + ")");
        }
    }

    /**
     * Envia os pacotes de todos os NPCs para um jogador (ao entrar)
     */
    public void showAllNPCs(Player player) {
        for (NPCData npc : npcCatalog.values()) {
            // Só spawna se tiver localização definida
            if (npc.getLocation() != null) {
                PacketUtils.spawnNPC(player, npc);
            }
        }
    }

    /**
     * Define o local de spawn de um NPC e salva no config
     */
    public void spawnNPC(String npcId, Location location) {
        NPCData npc = npcCatalog.get(npcId);
        if (npc == null) return;

        // 1. Atualiza na memória
        npc.setLocation(location);
        
        // 2. Salva no arquivo (ConfigManager)
        plugin.getConfigManager().saveLocation(npcId, location);

        // 3. Atualiza visualmente para quem está online
        // O ideal seria remover o antigo e por o novo, mas spawnar por cima funciona pra testes
        for (Player p : Bukkit.getOnlinePlayers()) {
            // Opcional: PacketUtils.destroyNPC(p, npc);
            PacketUtils.spawnNPC(p, npc);
        }
        
        plugin.getLogger().info("NPC " + npcId + " spawnado em: " + location.toString());
    }

    // --- Utilitários de Busca ---

    public boolean isNPC(int entityId) {
        return entityIdMap.containsKey(entityId);
    }
    
    public NPCData getNPC(int entityId) {
        String id = entityIdMap.get(entityId);
        return npcCatalog.get(id);
    }
    
    public NPCData getNPC(String id) {
        return npcCatalog.get(id);
    }

    public boolean existsInCatalog(String npcId) {
        return npcCatalog.containsKey(npcId);
    }
    
    public Set<String> getAllIDs() {
        return npcCatalog.keySet();
    }

    /* --- Sistema de Cooldown --- */

    public boolean isOnCooldown(Player player) {
        if (!interactCooldowns.containsKey(player.getUniqueId())) return false;
        long lastClick = interactCooldowns.get(player.getUniqueId());
        // 1 segundo de cooldown
        return (System.currentTimeMillis() - lastClick) < 1000L;
    }

    public void setCooldown(Player player) {
        interactCooldowns.put(player.getUniqueId(), System.currentTimeMillis());
    }

    public void reloadAll() {
        // Para destruir os antigos, precisariamos iterar players online
        // Mas como é reload, vamos focar em recarregar dados
        plugin.getConfigManager().reload();
        loadNPCs();
        
        // Re-envia para quem está on
        for (Player p : Bukkit.getOnlinePlayers()) {
             showAllNPCs(p);
        }
    }
}