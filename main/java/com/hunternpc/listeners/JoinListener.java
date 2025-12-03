package com.hunternpc.listeners;

import com.hunternpc.HunterNPC;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class JoinListener implements Listener {

    private final HunterNPC plugin;

    public JoinListener(HunterNPC plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        // Delay de 20 ticks (1 segundo) para garantir que o cliente carregou o mundo
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            
            // AQUI SIM! Tirei as barras "//" do começo.
            // Agora o plugin vai mandar os pacotes pro jogador ver os NPCs.
            plugin.getNPCManager().showAllNPCs(event.getPlayer());
            
        }, 20L); 
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        // Deixei vazio por enquanto pq o NPCManager não tem o método handleQuit ainda.
        // Se deixar aquele código descomentado, o Java vai reclamar.
    }
}