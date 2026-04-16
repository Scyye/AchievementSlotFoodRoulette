package dev.scyye.achievementSlotFoodRoulette;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryInteractEvent;
import org.bukkit.event.player.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

public final class AchievementSlotFoodRoulette extends JavaPlugin implements org.bukkit.event.Listener {
	HashMap<UUID, Integer> slots = new HashMap<>();

	@Override
	public void onEnable() {
		// Plugin startup logic
		Bukkit.getPluginManager().registerEvents(this, this);
	}

	@Override
	public void onDisable() {
		// Plugin shutdown logic
	}

	void setUpInventory(Player player, boolean isChanged) {
		slots.putIfAbsent(player.getUniqueId(), 0);
		ItemStack item = new ItemStack(Material.COMMAND_BLOCK);
		ItemMeta meta = item.getItemMeta();
		meta.displayName(Component.text(""));
		item.setItemMeta(meta);
		for (int i = 36; i > slots.get(player.getUniqueId()); i--) {
			player.getInventory().setItem(i-1, item);
		}
		if (isChanged) {
			player.getInventory().setItem(slots.get(player.getUniqueId())-1, null);
		}
	}

	@EventHandler
	public void onJoin(PlayerJoinEvent e) {
		slots.putIfAbsent(e.getPlayer().getUniqueId(), 0);
		if (slots.get(e.getPlayer().getUniqueId()) < 1) {
			return;
		}
		setUpInventory(e.getPlayer(), false);
	}

	@EventHandler
	public void onInventoryClick(org.bukkit.event.inventory.InventoryClickEvent e) {
		if (e.getCurrentItem() != null && e.getCurrentItem().getType() == Material.COMMAND_BLOCK) {
			e.setCancelled(true);
		}
	}

	@EventHandler
	public void onDrop(PlayerDropItemEvent e) {
		if (e.getItemDrop().getItemStack().getType() == Material.COMMAND_BLOCK) {
			e.setCancelled(true);
		}
	}

	@EventHandler
	public void onAchieve(PlayerAdvancementDoneEvent event) {
		if (event.getAdvancement().getKey().toString().contains("minecraft:recipe"))
			return;
		System.out.println("player got an advancement");
		slots.put(event.getPlayer().getUniqueId(),  slots.get(event.getPlayer().getUniqueId())+1);
		if (slots.get(event.getPlayer().getUniqueId()) > 36) {
			event.getPlayer().sendMessage(Component.text("Slot is out of bounds."));
			return;
		}
		setUpInventory(event.getPlayer(), true);
		for (Player player : Bukkit.getOnlinePlayers()) {
			player.sendMessage(Component.text(event.getPlayer() + " now has " + slots.get(event.getPlayer().getUniqueId()) + " slots!"));
		}
	}

	@EventHandler
	public void onDeath(PlayerDeathEvent event) {
		event.getDrops().removeIf(stack -> stack.getType() == Material.COMMAND_BLOCK);
	}

	@EventHandler
	public void onRespawn(PlayerRespawnEvent event) {
		setUpInventory(event.getPlayer(), false);
	}

	@EventHandler
	public void onEat(PlayerItemConsumeEvent event) {
		HashMap<PotionEffectType, Integer> effects = new HashMap<>(){{
			put(PotionEffectType.SPEED, 2);
			put(PotionEffectType.SLOWNESS, 2);
			put(PotionEffectType.HASTE, 3);
			put(PotionEffectType.MINING_FATIGUE, 3);
			put(PotionEffectType.STRENGTH, 2);
			put(PotionEffectType.JUMP_BOOST, 10);
			put(PotionEffectType.NAUSEA, 5);
			put(PotionEffectType.REGENERATION, 2);
			put(PotionEffectType.RESISTANCE, 2);
			put(PotionEffectType.FIRE_RESISTANCE, 1);
			put(PotionEffectType.WATER_BREATHING, 1);
			put(PotionEffectType.INVISIBILITY, 1);
			put(PotionEffectType.BLINDNESS, 3);
			put(PotionEffectType.NIGHT_VISION, 1);
			put(PotionEffectType.HUNGER, 3);
			put(PotionEffectType.WEAKNESS, 2);
			put(PotionEffectType.POISON, 2);
			put(PotionEffectType.WITHER, 1);
			put(PotionEffectType.HEALTH_BOOST, 5);
			put(PotionEffectType.ABSORPTION, 5);
			put(PotionEffectType.SATURATION, 1);
			put(PotionEffectType.GLOWING, 1);
			put(PotionEffectType.LEVITATION, 3);
			put(PotionEffectType.SLOW_FALLING, 1);
			put(PotionEffectType.DOLPHINS_GRACE, 3);
			put(PotionEffectType.BAD_OMEN, 5);
			put(PotionEffectType.DARKNESS, 1);
		}};

		Random rand = new Random();
		int i = rand.nextInt(0, effects.size() - 1);
		Map.Entry<PotionEffectType, Integer> entry = effects.entrySet().stream().toList().get(i);

		event.getPlayer().addPotionEffect(new PotionEffect(
				entry.getKey(),
				20*30,
				entry.getValue() -1
		));
		for (Player player : Bukkit.getOnlinePlayers()) {
			player.sendMessage(Component.text(event.getPlayer().getName() + " now has " + entry.getKey().getName() + " " + entry.getValue()));
		}
	}
}
