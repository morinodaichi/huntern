package com.hunternpc.commands;

import com.hunternpc.HunterNPC;
import com.hunternpc.model.NPCData;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class NPCCommand implements CommandExecutor, TabCompleter {

    private final HunterNPC plugin;

    public NPCCommand(HunterNPC plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!sender.hasPermission("hunternpc.admin")) {
            sender.sendMessage("§cSem permissão.");
            return true;
        }

        if (args.length == 0) {
            sender.sendMessage("§eUso: /hnpc <spawn|list|reload>");
            return true;
        }

        String subCommand = args[0].toLowerCase();

        switch (subCommand) {
            case "spawn":
                handleSpawn(sender, args);
                break;
            case "reload":
                handleReload(sender);
                break;
            case "list":
                handleList(sender);
                break;
            default:
                sender.sendMessage("§cComando desconhecido.");
                break;
        }
        return true;
    }

    private void handleSpawn(CommandSender sender, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("§cApenas jogadores.");
            return;
        }

        if (args.length < 2) {
            sender.sendMessage("§cUso: /hnpc spawn <id_do_catalogo>");
            return;
        }

        Player player = (Player) sender;
        String npcId = args[1];

        if (!plugin.getNPCManager().existsInCatalog(npcId)) {
            sender.sendMessage("§cNPC '" + npcId + "' não existe no npcs.yml.");
            return;
        }
        
        plugin.getNPCManager().spawnNPC(npcId, player.getLocation());
        sender.sendMessage("§aNPC " + npcId + " posicionado aqui!");
    }

    private void handleReload(CommandSender sender) {
        plugin.getNPCManager().reloadAll();
        sender.sendMessage("§aNPCs recarregados com sucesso!");
    }

    private void handleList(CommandSender sender) {
        sender.sendMessage("§6--- Catálogo de NPCs ---");
        for (String id : plugin.getNPCManager().getAllIDs()) {
            NPCData npc = plugin.getNPCManager().getNPC(id);
            String loc = (npc.getLocation() == null) ? "§7(Não spawnado)" : "§a(Spawnado)";
            sender.sendMessage("§e- " + id + " §f: " + npc.getDisplayName() + " " + loc);
        }
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        List<String> suggestions = new ArrayList<>();

        if (args.length == 1) {
            suggestions.add("spawn");
            suggestions.add("reload");
            suggestions.add("list");
        } 
        else if (args.length == 2 && args[0].equalsIgnoreCase("spawn")) {
            // Sugere os IDs reais do catálogo!
            suggestions.addAll(plugin.getNPCManager().getAllIDs());
        }

        return suggestions;
    }
}