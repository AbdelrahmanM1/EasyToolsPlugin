package me.abdelrahmanmoharramdev.easyToolsPlugin;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Final Project Plugin: EasyToolsPlugin
 * ✅ Features:
 *   - /givestick: Gives admin stick
 *   - /count: Shows online players
 *   - /easyreload: Dummy reload
 *   - Welcome message on join
 *   - Kick players when hit with Admin Stick
 */
public final class EasyToolsPlugin extends JavaPlugin implements Listener {

    // Called when plugin is enabled
    @Override
    public void onEnable() {
        // Register this class as an event listener
        getServer().getPluginManager().registerEvents(this, this);
        // Print to console
        getLogger().info("✅ EasyToolsPlugin has been enabled!");
    }

    // Called when plugin is disabled
    @Override
    public void onDisable() {
        getLogger().info("❌ EasyToolsPlugin has been disabled!");
    }

    // Handles all commands
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        // Make sure the command sender is a player (not console)
        if (!(sender instanceof Player)) {
            sender.sendMessage("⛔ This command can only be used by players!");
            return true;
        }

        Player player = (Player) sender;

        // --- /givestick command ---
        if (command.getName().equalsIgnoreCase("givestick")) {
            if (!player.hasPermission("easytools.givestick")) {
                player.sendMessage(ChatColor.RED + "⛔ You don't have permission to use this command.");
                return true;
            }

            // Create the admin stick item
            ItemStack stick = new ItemStack(Material.STICK);
            ItemMeta meta = stick.getItemMeta();
            meta.setDisplayName(ChatColor.YELLOW + "Admin Stick"); // Unique name
            stick.setItemMeta(meta);

            // Add the stick to player's inventory
            player.getInventory().addItem(stick);
            player.sendMessage(ChatColor.GREEN + "✅ You've received the special stick!");
            return true;
        }

        // --- /count command ---
        if (command.getName().equalsIgnoreCase("count")) {
            if (!player.hasPermission("easytools.count")) {
                player.sendMessage(ChatColor.RED + "⛔ You don't have permission to use this command.");
                return true;
            }

            // Count online players
            int count = Bukkit.getOnlinePlayers().size();
            player.sendMessage(ChatColor.AQUA + "👥 Online players: " + count);
            return true;
        }

        // --- /easyreload command (dummy) ---
        if (command.getName().equalsIgnoreCase("easyreload")) {
            if (!player.hasPermission("easytools.reload")) {
                player.sendMessage(ChatColor.RED + "⛔ You don't have permission to use this command.");
                return true;
            }

            player.sendMessage(ChatColor.GRAY + "🔁 Settings reloaded (dummy)");
            return true;
        }

        return false;
    }

    // --- Player join event ---
    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();

        // Send welcome message in chat
        player.sendMessage(ChatColor.GOLD + "👋 Welcome to the server, " + player.getName() + "!");

        // Print to console
        getLogger().info("Welcome to " + player.getName() + " joined the server");
    }

    // --- Hit player with Admin Stick event ---
    @EventHandler
    public void onHit(EntityDamageByEntityEvent event) {
        // Make sure the damager is a player and the entity hit is a player
        if (!(event.getDamager() instanceof Player)) return;
        if (!(event.getEntity() instanceof Player)) return;

        Player attacker = (Player) event.getDamager();
        Player target = (Player) event.getEntity();

        // Get the item in the attacker's main hand
        ItemStack item = attacker.getInventory().getItemInHand();

        // Check if it's the Admin Stick
        if (item != null &&
                item.getType() == Material.STICK &&
                item.hasItemMeta() &&
                item.getItemMeta().hasDisplayName() &&
                item.getItemMeta().getDisplayName().equals(ChatColor.YELLOW + "Admin Stick")) {

            // Cancel the damage event so the player doesn't take damage
            event.setCancelled(true);

            // Kick the target player
            target.kickPlayer("🚫 You were kicked by the Admin Stick!");

            // Log the action in the console
            Bukkit.getLogger().info(attacker.getName() + " kicked " + target.getName() + " using the Admin Stick");
        }
    }
}
