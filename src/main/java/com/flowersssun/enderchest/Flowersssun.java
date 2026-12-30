package com.flowersssun.enderchest;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class Flowersssun extends JavaPlugin implements Listener {

    private boolean enabled;
    private boolean playSound;
    private float soundVolume;
    private float soundPitch;
    private long cooldownMs;
    private String openMessage;
    private String cooldownMessage;

    private final Map<UUID, Long> cooldowns = new HashMap<>();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        loadConfig();
        Bukkit.getPluginManager().registerEvents(this, this);
        getCommand("flowersssun").setExecutor((sender, command, label, args) -> {
            loadConfig();
            sender.sendMessage(ChatColor.GREEN + "[Flowersssun] Конфиг перезагружен!");
            return true;
        });
        getLogger().info("Flowersssun включён!");
    }

    @Override
    public void onDisable() {
        getLogger().info("Flowersssun выключён.");
    }

    private void loadConfig() {
        reloadConfig();
        FileConfiguration cfg = getConfig();
        enabled = cfg.getBoolean("enabled", true);
        playSound = cfg.getBoolean("play-sound", true);
        soundVolume = (float) cfg.getDouble("sound-volume", 1.0);
        soundPitch = (float) cfg.getDouble("sound-pitch", 1.0);
        cooldownMs = cfg.getLong("cooldown-ms", 500);
        openMessage = colorize(cfg.getString("open-message", ""));
        cooldownMessage = colorize(cfg.getString("cooldown-message", "&cПодождите %time% мс!"));
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPlayerInteract(PlayerInteractEvent event) {
        if (!enabled) return;
        Action action = event.getAction();
        if (action != Action.RIGHT_CLICK_AIR && action != Action.RIGHT_CLICK_BLOCK) return;
        if (event.getHand() != EquipmentSlot.HAND) return;

        Player player = event.getPlayer();
        ItemStack item = event.getItem();
        if (item == null || item.getType() != Material.ENDER_CHEST) return;
        if (!player.hasPermission("flowersssun.use")) return;

        if (cooldownMs > 0 && !player.hasPermission("flowersssun.bypass.cooldown")) {
            long now = System.currentTimeMillis();
            Long lastUse = cooldowns.get(player.getUniqueId());
            if (lastUse != null && (now - lastUse) < cooldownMs) {
                long remaining = cooldownMs - (now - lastUse);
                if (!cooldownMessage.isEmpty()) {
                    player.sendMessage(cooldownMessage.replace("%time%", String.valueOf(remaining)));
                }
                return;
            }
            cooldowns.put(player.getUniqueId(), now);
        }

        event.setCancelled(true);
        player.openInventory(player.getEnderChest());

        if (playSound) {
            player.playSound(player.getLocation(), Sound.BLOCK_ENDER_CHEST_OPEN, soundVolume, soundPitch);
        }
        if (!openMessage.isEmpty()) {
            player.sendMessage(openMessage);
        }
    }

    private String colorize(String text) {
        return ChatColor.translateAlternateColorCodes('&', text);
    }
}
