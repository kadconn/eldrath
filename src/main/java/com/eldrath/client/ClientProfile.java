package com.eldrath.client;

import com.eldrath.rpg.PlayerProfile;

/** Cópia local da ficha do jogador recebida do servidor. */
public final class ClientProfile {
    private ClientProfile() {}
    public static PlayerProfile profile = new PlayerProfile();
    public static int[] cooldowns = new int[3];
    public static boolean synced;

    public static void update(PlayerProfile p, int[] cd) {
        profile = p;
        cooldowns = cd.clone();
        synced = true;
    }

    public static void tick() {
        for (int i = 0; i < 3; i++) if (cooldowns[i] > 0) cooldowns[i]--;
    }

    public static void reset() {
        profile = new PlayerProfile();
        cooldowns = new int[3];
        synced = false;
    }
}
