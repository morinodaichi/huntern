package com.hunternpc.listeners;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.events.PacketAdapter;
import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.events.PacketEvent;
import com.comphenix.protocol.wrappers.EnumWrappers;
import com.hunternpc.HunterNPC;
import com.hunternpc.manager.NPCManager;
import com.hunternpc.model.NPCData;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class InteractListener extends PacketAdapter {

    private final HunterNPC plugin;

    public InteractListener(HunterNPC plugin) {
        super(plugin, PacketType.Play.Client.USE_ENTITY);
        this.plugin = plugin;
    }

    @Override
    public void onPacketReceiving(PacketEvent event) {
        PacketContainer packet = event.getPacket();
        Player player = event.getPlayer();

        int entityId = packet.getIntegers().read(0);

        EnumWrappers.EntityUseAction action;
        try {
            action = packet.getEnumEntityUseActions().read(0).getAction();
        } catch (Exception e) {
            return; 
        }

        if (action == EnumWrappers.EntityUseAction.INTERACT || action == EnumWrappers.EntityUseAction.ATTACK) {
            
            Bukkit.getScheduler().runTask(plugin, () -> {
                NPCManager manager = plugin.getNPCManager();

                // 1. Validações
                if (!manager.isNPC(entityId)) return;
                if (manager.isOnCooldown(player)) return;
                manager.setCooldown(player);

                // 2. Executa as Ações
                NPCData npc = manager.getNPC(entityId);
                
                for (String line : npc.getActions()) {
                    processAction(player, line);
                }
            });
        }
    }

    private void processAction(Player player, String line) {
        // Remove a tag e substitui %player%
        String content = line.substring(line.indexOf("]") + 2).replace("%player%", player.getName());

        if (line.startsWith("[MESSAGE]")) {
            player.sendMessage(ChatColor.translateAlternateColorCodes('&', content));
        } 
        else if (line.startsWith("[CONSOLE]")) {
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), content);
        }
        else if (line.startsWith("[SOUND]")) {
            try {
                String[] parts = content.split(" ");
                Sound sound = Sound.valueOf(parts[0].toUpperCase());
                float volume = Float.parseFloat(parts[1]);
                float pitch = Float.parseFloat(parts[2]);
                player.playSound(player.getLocation(), sound, volume, pitch);
            } catch (Exception e) {
                plugin.getLogger().warning("Som inválido no NPC: " + content);
            }
        }
        // --- NOVA FUNCIONALIDADE: DAR ITEM ---
        else if (line.startsWith("[ITEM]")) {
            try {
                // Formato: [ITEM] DIAMOND 5
                String[] parts = content.split(" ");
                Material mat = Material.valueOf(parts[0].toUpperCase());
                int amount = parts.length > 1 ? Integer.parseInt(parts[1]) : 1;
                
                ItemStack item = new ItemStack(mat, amount);
                
                // Verifica se cabe no inventário
                if (player.getInventory().firstEmpty() != -1) {
                    player.getInventory().addItem(item);
                } else {
                    player.getWorld().dropItemNaturally(player.getLocation(), item);
                    player.sendMessage("§cInventário cheio! O item caiu no chão.");
                }
                
            } catch (Exception e) {
                plugin.getLogger().warning("Item inválido no NPC (Use nomes em inglês): " + content);
            }
        }
    }
}