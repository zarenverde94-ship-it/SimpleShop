package com.example;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

public class SimpleShop extends JavaPlugin implements Listener {

    private final Map<Material, Double> items = new LinkedHashMap<>();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);

        // Add or edit your shop items here
        items.put(Material.DIAMOND, 250.0);
        items.put(Material.IRON_INGOT, 40.0);
        items.put(Material.GOLD_INGOT, 60.0);
        items.put(Material.EMERALD, 150.0);
        items.put(Material.OBSIDIAN, 100.0);
        items.put(Material.ENDER_PEARL, 75.0);
        items.put(Material.SHULKER_BOX, 1500.0);
        items.put(Material.ELYTRA, 10000.0);
    }

    // Give new players $500 starting money
    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        UUID uuid = event.getPlayer().getUniqueId();
        if (!getConfig().contains("balances." + uuid)) {
            setMoney(uuid, 500.0);
        }
    }

    private double getMoney(UUID uuid) {
        return getConfig().getDouble("balances." + uuid, 0.0);
    }

    private void setMoney(UUID uuid, double amount) {
        getConfig().set("balances." + uuid, amount);
        saveConfig();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        String name = cmd.getName().toLowerCase();

        if (name.equals("shop")) {
            if (!(sender instanceof Player)) return true;
            Player player = (Player) sender;

            Inventory gui = Bukkit.createInventory(null, 54, "SimpleShop");
            items.forEach((mat, price) -> {
                ItemStack item = new ItemStack(mat);
                ItemMeta meta = item.getItemMeta();
                meta.setLore(Arrays.asList(
                    "§aLeft-Click to Buy: $" + price,
                    "§eRight-Click to Sell: $" + (price / 2)
                ));
                item.setItemMeta(meta);
                gui.addItem(item);
            });

            player.openInventory(gui);
            return true;
        }

        if (name.equals("bal") || name.equals("money")) {
            if (!(sender instanceof Player)) return true;
            Player player = (Player) sender;
            player.sendMessage("§aYour Balance: §f$" + getMoney(player.getUniqueId()));
            return true;
        }

        if (name.equals("givemoney")) {
            if (!sender.hasPermission("simpleshop.admin")) {
                sender.sendMessage("§cYou don't have permission.");
                return true;
            }
            if (args.length != 2) {
                sender.sendMessage("§cUsage: /givemoney <player> <amount>");
                return true;
            }
            Player target = Bukkit.getPlayer(args[0]);
            if (target == null) {
                sender.sendMessage("§cPlayer not found.");
                return true;
            }
            double amount = Double.parseDouble(args[1]);
            setMoney(target.getUniqueId(), getMoney(target.getUniqueId()) + amount);
            sender.sendMessage("§aGave $" + amount + " to " + target.getName());
            target.sendMessage("§aYou received $" + amount + "!");
            return true;
        }

        return true;
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!event.getView().getTitle().equals("SimpleShop")) return;
        event.setCancelled(true);

        if (event.getCurrentItem() == null) return;
        Player player = (Player) event.getWhoClicked();
        Material mat = event.getCurrentItem().getType();

        if (!items.containsKey(mat)) return;
        double price = items.get(mat);
        UUID uuid = player.getUniqueId();
        double bal = getMoney(uuid);

        if (event.isLeftClick()) {
            if (bal >= price) {
                setMoney(uuid, bal - price);
                player.getInventory().addItem(new ItemStack(mat, 1));
                player.sendMessage("§aBought 1x " + mat.name() + " for $" + price);
            } else {
                player.sendMessage("§cYou need $" + price + " (Balance: $" + bal + ")");
            }
        } else if (event.isRightClick()) {
            if (player.getInventory().contains(mat, 1)) {
                player.getInventory().removeItem(new ItemStack(mat, 1));
                double sellPrice = price / 2;
                setMoney(uuid, bal + sellPrice);
                player.sendMessage("§eSold 1x " + mat.name() + " for $" + sellPrice);
            } else {
                player.sendMessage("§cYou don't have any " + mat.name() + " to sell!");
            }
        }
    }
                  }
            
