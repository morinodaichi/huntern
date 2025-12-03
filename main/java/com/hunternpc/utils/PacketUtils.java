package com.hunternpc.utils;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.wrappers.*;
import com.hunternpc.model.NPCData;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.*;

public class PacketUtils {

    /**
     * Envia os pacotes necessários para fazer o NPC aparecer para um jogador.
     */
    public static void spawnNPC(Player player, NPCData npc) {
        if (npc.getLocation() == null) return;

        try {
            // 1. Criar o Perfil do Jogador Falso (GameProfile)
            WrappedGameProfile profile = new WrappedGameProfile(
                    UUID.randomUUID(), // UUID aleatório para não conflitar
                    npc.getDisplayName()
            );

            // 2. Aplicar a Skin (Se houver)
            if (npc.getSkin() != null) {
                profile.getProperties().put("textures", new WrappedSignedProperty(
                        "textures",
                        npc.getSkin().getValue(),
                        npc.getSkin().getSignature()
                ));
            }

            // 3. Pacote de Informação (PLAYER_INFO)
            // O ProtocolLib 5.x converte automaticamente para PLAYER_INFO_UPDATE na 1.19.3+
            PacketContainer infoPacket = ProtocolLibrary.getProtocolManager()
                    .createPacket(PacketType.Play.Server.PLAYER_INFO);

            // Define a ação como ADD_PLAYER
            infoPacket.getPlayerInfoAction().write(0, EnumWrappers.PlayerInfoAction.ADD_PLAYER);

            // Preenche os dados do jogador fake
            WrappedGameProfile finalProfile = profile;
            List<PlayerInfoData> dataList = Collections.singletonList(new PlayerInfoData(
                    finalProfile,
                    0, // Latência (Ping)
                    EnumWrappers.NativeGameMode.SURVIVAL,
                    WrappedChatComponent.fromText(npc.getDisplayName())
            ));

            // ATENÇÃO: No PLAYER_INFO antigo, a lista fica no índice 0
            infoPacket.getPlayerInfoDataLists().write(0, dataList);


            // 4. Pacote de Spawn (NAMED_ENTITY_SPAWN)
            PacketContainer spawnPacket = ProtocolLibrary.getProtocolManager()
                    .createPacket(PacketType.Play.Server.NAMED_ENTITY_SPAWN);

            Location loc = npc.getLocation();
            spawnPacket.getIntegers().write(0, npc.getEntityId()); // ID da Entidade
            spawnPacket.getUUIDs().write(0, profile.getUUID());    // UUID do Profile

            // Coordenadas
            spawnPacket.getDoubles().write(0, loc.getX());
            spawnPacket.getDoubles().write(1, loc.getY());
            spawnPacket.getDoubles().write(2, loc.getZ());

            // Rotação (Byte = Graus * 256 / 360)
            spawnPacket.getBytes().write(0, (byte) (loc.getYaw() * 256.0F / 360.0F));
            spawnPacket.getBytes().write(1, (byte) (loc.getPitch() * 256.0F / 360.0F));


            // 5. Pacote de Rotação da Cabeça (ENTITY_HEAD_ROTATION)
            PacketContainer headPacket = ProtocolLibrary.getProtocolManager()
                    .createPacket(PacketType.Play.Server.ENTITY_HEAD_ROTATION);
            headPacket.getIntegers().write(0, npc.getEntityId());
            headPacket.getBytes().write(0, (byte) (loc.getYaw() * 256.0F / 360.0F));


            // 6. Pacote de Metadados (ENTITY_METADATA)
            PacketContainer metaPacket = ProtocolLibrary.getProtocolManager()
                    .createPacket(PacketType.Play.Server.ENTITY_METADATA);
            metaPacket.getIntegers().write(0, npc.getEntityId());

            WrappedDataWatcher watcher = new WrappedDataWatcher();

            // Index 17 (byte) controla as partes da skin (Capa, Jaqueta, Mangas, Calças, Chapéu)
            // O parâmetro 'false' corrige o warning de depreciação (indica que não é opcional/nullable)
            WrappedDataWatcher.Serializer byteSerializer = WrappedDataWatcher.Registry.get(Byte.class, false);
            watcher.setObject(17, byteSerializer, (byte) 127); // 127 ativa todas as layers

            // Escreve os metadados no pacote
            metaPacket.getDataValueCollectionModifier().write(0, watcher.toDataValueCollection());


            // --- ENVIAR TUDO NA ORDEM CERTA ---
            ProtocolLibrary.getProtocolManager().sendServerPacket(player, infoPacket);
            ProtocolLibrary.getProtocolManager().sendServerPacket(player, spawnPacket);
            ProtocolLibrary.getProtocolManager().sendServerPacket(player, metaPacket);
            ProtocolLibrary.getProtocolManager().sendServerPacket(player, headPacket);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Remove o NPC da tela do jogador.
     */
    public static void destroyNPC(Player player, NPCData npc) {
        try {
            // Pacote de Destruir Entidade
            PacketContainer destroyPacket = ProtocolLibrary.getProtocolManager()
                    .createPacket(PacketType.Play.Server.ENTITY_DESTROY);

            // Lista de IDs para remover
            List<Integer> ids = Collections.singletonList(npc.getEntityId());
            destroyPacket.getIntLists().write(0, ids);

            ProtocolLibrary.getProtocolManager().sendServerPacket(player, destroyPacket);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}