package com.example;

import net.milkbowl.vault.economy.Economy;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class SimpleShop extends JavaPlugin implements Listener {

    private Economy econ;
    private final Map<Material, Double> items = new LinkedHashMap<>();

    @Override
    public void onEnable() {
        RegisteredServiceProvider<Economy> rsp = getServer().getServicesManager().getRegistration(Economy.class);
        if (rsp == null) {
            getLogger().severe("Vault or an Economy plugin not found!");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        econ = rsp.getProvider();
        getServer().getPluginManager().registerEvents(this, this);

        items.put(Material.DIAMOND, 250.0);
        items.put(Material.IRON_INGOT, 40.0);
        items.put(Material.GOLD_INGOT, 60.0);
        items.put(Material.EMERALD, 150.0);
        items.put(Material.OBSIDIAN, 100.0);
        items.put(Material.ENDER_PEARL, 75.0);
        items.put(Material.SHULKER_BOX, 1500.0);
        items.put(Material.ELYTRA, 10000.0);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player)) return true;
        Player player = (Player) sender;

        Inventory gui = Bukkit.createInventory(null, 54, "Survival Shop");

        items.forEach((mat, price) -> {
            ItemStack item = new ItemStack(mat);
            ItemMeta meta = item.getItemMeta();
            meta.setLore(Collections.singletonList("§aPrice: $" + price));
            item.setItemMeta(meta);
            gui.addItem(item);
        });

        player.openInventory(gui);
        return true;
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!event.getView().getTitle().equals("Survival Shop")) return;
        event.setCancelled(true);

        if (event.getCurrentItem() == null) return;
        Player player = (Player) event.getWhoClicked();
        Material mat = event.getCurrentItem().getType();

        if (!items.containsKey(mat)) return;
        double price = items.get(mat);

        if (econ.getBalance(player) >= price) {
            econ.withdrawPlayer(player, price);
            player.getInventory().addItem(new ItemStack(mat));
            player.sendMessage("§aBought 1x " + mat.name() + " for $" + price + "!");
        } else {
            player.sendMessage("§cYou need $" + price + "!");
        }
    }
              }
