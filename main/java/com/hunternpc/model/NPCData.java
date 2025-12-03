package com.hunternpc.model;

import org.bukkit.Location;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class NPCData {

    // Identificador único no config (ex: "guardiao_ponte")
    private final String id;
    
    // Nome que aparece em cima da cabeça
    private String displayName;
    
    // Onde ele está (pode ser null se for apenas um catálogo)
    private Location location;
    
    // Dados da Skin (Value + Signature)
    private SkinData skin;
    
    // Lista de ações ao clicar (Mensagens, Sons, Comandos)
    private List<String> actions;
    
    // Configurações específicas deste NPC
    private boolean lookAtPlayer;
    
    // ID numérico falso para o Minecraft (Protocolo)
    // Geramos um número aleatório grande para tentar evitar colisão com entidades reais
    private final int entityId;

    public NPCData(String id, String displayName, Location location, SkinData skin) {
        this.id = id;
        this.displayName = displayName;
        this.location = location;
        this.skin = skin;
        this.actions = new ArrayList<>();
        this.lookAtPlayer = true;
        
        // Gera um ID de entidade aleatório para usarmos nos pacotes
        this.entityId = ThreadLocalRandom.current().nextInt(100000, 999999);
    }

    // --- Getters & Setters ---

    public String getId() {
        return id;
    }

    public int getEntityId() {
        return entityId;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public Location getLocation() {
        return location;
    }

    public void setLocation(Location location) {
        this.location = location;
    }

    public SkinData getSkin() {
        return skin;
    }

    public void setSkin(SkinData skin) {
        this.skin = skin;
    }

    public List<String> getActions() {
        return actions;
    }

    public void setActions(List<String> actions) {
        this.actions = actions;
    }

    public boolean isLookAtPlayer() {
        return lookAtPlayer;
    }

    public void setLookAtPlayer(boolean lookAtPlayer) {
        this.lookAtPlayer = lookAtPlayer;
    }

    // --- Subclasse para organizar a Skin ---
    
    public static class SkinData {
        private final String value;
        private final String signature;

        public SkinData(String value, String signature) {
            this.value = value;
            this.signature = signature;
        }

        public String getValue() {
            return value;
        }

        public String getSignature() {
            return signature;
        }
    }
}