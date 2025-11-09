package me.fenix.rcon;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.HashSet;
import java.util.Set;

public class FenixRcon extends JavaPlugin implements Listener {

    private final Set<Player> enabledPlayers = new HashSet<>();
    private static final String GITHUB_API_URL = "https://api.github.com/repos/FenixPlugins/FenixRcon/releases/latest";

    @Override
    public void onEnable() {
        Bukkit.getPluginManager().registerEvents(this, this);
        printBanner();
        checkForUpdates();
    }

    @Override
    public void onDisable() {
        getLogger().info("§cFenixRcon disabled!");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(ChatColor.RED + "Команду может использовать только игрок!");
            return true;
        }

        if (cmd.getName().equalsIgnoreCase("rcon")) {
            if (args.length == 0) {
                player.sendMessage(ChatColor.YELLOW + "Используй: /rcon <on|off>");
                return true;
            }

            if (args[0].equalsIgnoreCase("on")) {
                enabledPlayers.add(player);
                player.sendMessage(ChatColor.GREEN + "Консоль включена! Теперь ты видишь все команды игроков (кроме паролей).");
            } else if (args[0].equalsIgnoreCase("off")) {
                enabledPlayers.remove(player);
                player.sendMessage(ChatColor.RED + "Консоль выключена!");
            } else {
                player.sendMessage(ChatColor.YELLOW + "Используй: /rcon <on|off>");
            }
            return true;
        }

        return false;
    }

    @EventHandler
    public void onCommandExecute(PlayerCommandPreprocessEvent e) {
        String message = e.getMessage().toLowerCase();

        // Команды, которые не должны отображаться (авторизация)
        if (message.startsWith("/login") ||
                message.startsWith("/l") ||
                message.startsWith("/log") ||
                message.startsWith("/register") ||
                message.startsWith("/reg") ||
                message.startsWith("/auth") ||
                message.startsWith("/password") ||
                message.startsWith("/pass")) {
            return;
        }

        String msg = ChatColor.RED + "[RCON] " + ChatColor.GRAY + "Игрок " +
                ChatColor.GREEN + e.getPlayer().getName() +
                ChatColor.GRAY + " использовал команду: " +
                ChatColor.WHITE + e.getMessage();

        for (Player p : enabledPlayers) {
            p.sendMessage(msg);
        }
    }

    // ---------- БАННЕР ----------
    private void printBanner() {
        String banner = "\n" +
                "§b███████╗███████╗███╗   ██╗██╗██╗   ██╗\n" +
                "§b██╔════╝██╔════╝████╗  ██║██║ ██╔ ██╔╝\n" +
                "§b███████╗█████╗  ██╔██╗ ██║██║  ███╔╝\n" +
                "§b██╔════╝██╔══╝  ██║╚██╗██║██║ ██═██╗\n" +
                "§b██║     ███████╗██║ ╚████║██║██╗  ██╗\n" +
                "§b╚═╝     ╚══════╝╚═╝  ╚═══╝╚═╝╚═╝  ╚═╝\n" +
                "§7-----------------------------------------------\n" +
                "§fПлагин: §aFenixRcon\n" +
                "§fАвтор: §bFenix\n" +
                "§fTelegram: §b@no_informations\n" +
                "§fДля: §dNestorLands\n" +
                "§7-----------------------------------------------";
        Bukkit.getConsoleSender().sendMessage(banner);
    }

    // ---------- Проверка обновлений ----------
    private void checkForUpdates() {
        Bukkit.getScheduler().runTaskAsynchronously(this, () -> {
            try {
                URL url = new URL(GITHUB_API_URL);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setRequestProperty("Accept", "application/vnd.github.v3+json");

                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                reader.close();

                JSONObject json = new JSONObject(response.toString());
                String latestVersion = json.getString("tag_name");
                String currentVersion = getDescription().getVersion();

                if (!latestVersion.equalsIgnoreCase(currentVersion)) {
                    getLogger().warning("§e-----------------------------------------------");
                    getLogger().warning("§6Доступно новое обновление FenixRcon!");
                    getLogger().warning("§7Текущая версия: §c" + currentVersion);
                    getLogger().warning("§7Новая версия: §a" + latestVersion);
                    getLogger().warning("§7Скачать: §b" + json.getString("html_url"));
                    getLogger().warning("§e-----------------------------------------------");
                } else {
                    getLogger().info("§aВы используете последнюю версию FenixRcon (" + currentVersion + ")");
                }

            } catch (Exception e) {
                getLogger().warning("§cНе удалось проверить обновления: " + e.getMessage());
            }
        });
    }
}
