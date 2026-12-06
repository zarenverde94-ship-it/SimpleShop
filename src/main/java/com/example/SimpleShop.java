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
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionData;
import org.bukkit.potion.PotionType;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

public class SimpleShop extends JavaPlugin implements Listener {

    private final Map<ItemStack, Double> shopItems = new LinkedHashMap<>();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);

        // Regular Items
        addItem(Material.DIAMOND, 250.0);
        addItem(Material.IRON_INGOT, 40.0);
        addItem(Material.GOLD_INGOT, 60.0);
        addItem(Material.EMERALD, 150.0);
        addItem(Material.OBSIDIAN, 100.0);
        addItem(Material.ENDER_PEARL, 75.0);
        addItem(Material.SHULKER_BOX, 1500.0);
        addItem(Material.ELYTRA, 10000.0);

        // Your Potions (Potion of Strength II, Swiftness II, Fire Resistance)
        addPotion(PotionType.STRENGTH, true, false, 400.0);
        addPotion(PotionType.SPEED, true, false, 350.0);
        addPotion(PotionType.FIRE_RESISTANCE, false, true, 300.0);
    }

    private void addItem(Material mat, double price) {
        shopItems.put(new ItemStack(mat, 1), price);
    }

    private void addPotion(PotionType type, boolean upgraded, boolean extended, double price) {
        ItemStack potion = new ItemStack(Material.POTION, 1);
        PotionMeta meta = (PotionMeta) potion.getItemMeta();
        meta.setBasePotionData(new PotionData(type, extended, upgraded));
        potion.setItemMeta(meta);
        shopItems.put(potion, price);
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
            shopItems.forEach((baseItem, price) -> {
                ItemStack display = baseItem.clone();
                ItemMeta meta = display.getItemMeta();
                meta.setLore(Arrays.asList(
                    "§aLeft-Click to Buy: $" + price,
                    "§eRight-Click to Sell: $" + (price / 2)
                ));
                display.setItemMeta(meta);
                gui.addItem(display);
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
        ItemStack clicked = event.getCurrentItem().clone();
        ItemMeta meta = clicked.getItemMeta();
        meta.setLore(null);
        clicked.setItemMeta(meta);
        clicked.setAmount(1);

        Double price = null;
        for (Map.Entry<ItemStack, Double> entry : shopItems.entrySet()) {
            if (entry.getKey().isSimilar(clicked)) {
                price = entry.getValue();
                break;
            }
        }

        if (price == null) return;
        UUID uuid = player.getUniqueId();
        double bal = getMoney(uuid);

        if (event.isLeftClick()) {
            if (bal >= price) {
                setMoney(uuid, bal - price);
                player.getInventory().addItem(clicked);
                player.sendMessage("§aBought 1x " + clicked.getType().name() + " for $" + price);
            } else {
                player.sendMessage("§cYou need $" + price + " (Balance: $" + bal + ")");
            }
        } else if (event.isRightClick()) {
            if (player.getInventory().containsAtLeast(clicked, 1)) {
                player.getInventory().removeItem(clicked);
                double sellPrice = price / 2;
                setMoney(uuid, bal + sellPrice);
                player.sendMessage("§eSold 1x " + clicked.getType().name() + " for $" + sellPrice);
            } else {
                player.sendMessage("§cYou don't have that item to sell!");
            }
        }
    }
            }
        
