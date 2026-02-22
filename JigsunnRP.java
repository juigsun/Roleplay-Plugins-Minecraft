package com.jigsunn.rp;

import net.luckperms.api.LuckPerms;
import net.luckperms.api.LuckPermsProvider;
import net.luckperms.api.model.user.User;
import net.luckperms.api.node.types.InheritanceNode;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.NamespacedKey;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scoreboard.*;

import java.util.*;

public class JigsunnRP extends JavaPlugin implements CommandExecutor {

    private LuckPerms luckPerms;
    private NamespacedKey modeKey;
    private final Map<UUID, Long> cooldowns = new HashMap<>();

    @Override
    public void onEnable() {
        this.modeKey = new NamespacedKey(this, "player_mode");

        if (getServer().getPluginManager().getPlugin("LuckPerms") != null) {
            this.luckPerms = LuckPermsProvider.get();
        } else {
            getLogger().severe("LuckPerms tidak ditemukan! Mematikan plugin...");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        getCommand("moderp").setExecutor(this);
        getCommand("modeooc").setExecutor(this);
        getCommand("setmode").setExecutor(this);

        getServer().getPluginManager().registerEvents(new RPListener(this), this);

        Bukkit.getScheduler().runTaskTimer(this, () -> {
            for (Player p : Bukkit.getOnlinePlayers()) {
                updateScoreboard(p);
            }
        }, 0L, 40L);
        
        getLogger().info("JigsunnRP Berhasil diaktifkan!");
    }

    public boolean isRP(Player player) {
        if (player == null) return false;
        String mode = player.getPersistentDataContainer().get(modeKey, PersistentDataType.STRING);
        return "RP".equals(mode);
    }

    public void setMode(Player player, String mode) {
        player.getPersistentDataContainer().set(modeKey, PersistentDataType.STRING, mode.toUpperCase());
        
        if (mode.equalsIgnoreCase("RP")) {
            setLuckPermsGroup(player, "rp");
            player.sendMessage(ChatColor.RED + "● " + ChatColor.WHITE + "Anda memasuki mode " + ChatColor.RED + "ROLEPLAY");
        } else {
            setLuckPermsGroup(player, "ooc");
            player.sendMessage(ChatColor.GREEN + "● " + ChatColor.WHITE + "Anda memasuki mode " + ChatColor.GREEN + "OOC");
        }
        updateScoreboard(player);
    }

    private void setLuckPermsGroup(Player player, String group) {
        luckPerms.getUserManager().modifyUser(player.getUniqueId(), user -> {
            user.data().clear(node -> node instanceof InheritanceNode);
            user.data().add(InheritanceNode.builder(group).build());
        });
    }

    public void updateScoreboard(Player player) {
        Scoreboard board = Bukkit.getScoreboardManager().getNewScoreboard();
        Objective obj = board.registerNewObjective("rpinfo", "dummy", ChatColor.GOLD + "Roleplay Guard");
        obj.setDisplaySlot(DisplaySlot.SIDEBAR);

        if (isRP(player)) {
            obj.getScore("§7----------------").setScore(5);
            obj.getScore("ᴍᴏᴅᴇ: §c§lROLEPLAY").setScore(4);
            obj.getScore("ᴍᴏᴅᴇ ɪɴɪ ᴅᴀᴘᴀᴛ ᴍᴇɴᴇʀɪᴍᴀ").setScore(3);
            obj.getScore("ᴅᴀᴍᴀɢᴇ ᴅᴀʀɪ ᴘʟᴀʏᴇʀ.").setScore(2);
            obj.getScore("§e/ᴍᴏᴅᴇʀᴘ  /ᴍᴏᴅᴇᴏᴏᴄ").setScore(1);
        } else {
            obj.getScore("§7----------------").setScore(5);
            obj.getScore("ᴍᴏᴅᴇ: §a§lOOC").setScore(4);
            obj.getScore("ᴛɪᴅᴀᴋ ᴅᴀᴘᴀᴛ ʙᴇʀᴛᴀʀᴜɴɢ").setScore(3);
            obj.getScore("ᴀɴᴅᴀ ꜰᴏᴋᴜꜱ ᴘᴀᴅᴀ ᴋᴇɢɪᴀᴛᴀɴ.").setScore(2);
            obj.getScore("§e/ᴍᴏᴅᴇʀᴘ  /ᴍᴏᴅᴇᴏᴏᴄ").setScore(1);
        }
        player.setScoreboard(board);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (cmd.getName().equalsIgnoreCase("setmode")) {
            if (!sender.hasPermission("jigsunnrp.admin")) {
                sender.sendMessage("§cNo Permission.");
                return true;
            }
            if (args.length < 2) return false;
            Player target = Bukkit.getPlayer(args[0]);
            if (target != null) {
                setMode(target, args[1]);
                sender.sendMessage("§aBerhasil mengubah mode " + target.getName());
            }
            return true;
        }

        if (!(sender instanceof Player player)) return true;

        UUID uuid = player.getUniqueId();
        if (cooldowns.containsKey(uuid) && !player.isOp()) {
            long secondsLeft = ((cooldowns.get(uuid) / 1000) + 300) - (System.currentTimeMillis() / 1000);
            if (secondsLeft > 0) {
                player.sendMessage(ChatColor.RED + "Tunggu " + secondsLeft + " detik lagi.");
                return true;
            }
        }

        if (cmd.getName().equalsIgnoreCase("moderp")) {
            setMode(player, "RP");
            cooldowns.put(uuid, System.currentTimeMillis());
        } else if (cmd.getName().equalsIgnoreCase("modeooc")) {
            setMode(player, "OOC");
            cooldowns.put(uuid, System.currentTimeMillis());
        }
        return true;
    }
}
