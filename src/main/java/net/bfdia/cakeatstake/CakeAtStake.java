package net.bfdia.cakeatstake;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.FireworkEffect;
import org.bukkit.SoundCategory;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Firework;
import org.bukkit.entity.Player;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.time.Duration;

public class CakeAtStake extends JavaPlugin {

    private static final String TEXT = "CAKE AT STAKE";

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!command.getName().equalsIgnoreCase("cakeatstake")) return false;

        Title.Times times = Title.Times.times(
                Duration.ofMillis(200),
                Duration.ofSeconds(4),
                Duration.ofSeconds(1));

        for (Player p : Bukkit.getOnlinePlayers()) {
            p.playSound(p.getLocation(), "cakeatstake.theme", SoundCategory.MASTER, 1.0f, 1.0f);
            spawnFirework(p);
        }

        new BukkitRunnable() {
            int tick = 0;

            @Override
            public void run() {
                if (tick >= 8) {
                    cancel();
                    return;
                }
                Component title = rainbow(TEXT, tick * 0.12f);
                Component sub = Component.text("Who will go home?", TextColor.color(0xFFFFFF));
                for (Player p : Bukkit.getOnlinePlayers()) {
                    p.showTitle(Title.title(title, sub, times));
                }
                tick++;
            }
        }.runTaskTimer(this, 0L, 10L);

        return true;
    }

    private Component rainbow(String text, float offset) {
        Component result = Component.empty();
        int n = text.length();
        for (int i = 0; i < n; i++) {
            float hue = ((float) i / n + offset) % 1.0f;
            int rgb = java.awt.Color.HSBtoRGB(hue, 1.0f, 1.0f) & 0xFFFFFF;
            result = result.append(Component.text(String.valueOf(text.charAt(i)), TextColor.color(rgb)));
        }
        return result;
    }

    private void spawnFirework(Player p) {
        Firework fw = p.getWorld().spawn(p.getLocation().add(0, 1, 0), Firework.class);
        FireworkMeta meta = fw.getFireworkMeta();
        meta.addEffect(FireworkEffect.builder()
                .with(FireworkEffect.Type.BALL_LARGE)
                .withColor(Color.RED, Color.YELLOW, Color.LIME, Color.AQUA, Color.FUCHSIA)
                .withFade(Color.WHITE)
                .flicker(true)
                .build());
        meta.setPower(1);
        fw.setFireworkMeta(meta);
    }
}
