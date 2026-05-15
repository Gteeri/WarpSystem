package dev.gteeri.warpsystem.models;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;

import java.util.UUID;

public class Warp {

    private final String name;
    private final String world;
    private final double x, y, z;
    private final float yaw, pitch;
    private final Material icon;
    private final UUID creator;

    public Warp(String name, Location loc, Material icon, UUID creator) {
        this.name = name;
        this.world = loc.getWorld().getName();
        this.x = loc.getX();
        this.y = loc.getY();
        this.z = loc.getZ();
        this.yaw = loc.getYaw();
        this.pitch = loc.getPitch();
        this.icon = icon;
        this.creator = creator;
    }

    public Warp(String name, String world, double x, double y, double z,
                float yaw, float pitch, Material icon, UUID creator) {
        this.name = name;
        this.world = world;
        this.x = x;
        this.y = y;
        this.z = z;
        this.yaw = yaw;
        this.pitch = pitch;
        this.icon = icon;
        this.creator = creator;
    }

    public String getName() { return name; }
    public Material getIcon() { return icon; }
    public UUID getCreator() { return creator; }

    public Location getLocation() {
        return new Location(Bukkit.getWorld(world), x, y, z, yaw, pitch);
    }

    public String getWorld() { return world; }
    public double getX() { return x; }
    public double getY() { return y; }
    public double getZ() { return z; }
    public float getYaw() { return yaw; }
    public float getPitch() { return pitch; }
}
