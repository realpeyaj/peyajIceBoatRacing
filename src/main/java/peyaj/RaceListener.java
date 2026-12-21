package peyaj;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.entity.Boat;
import org.bukkit.entity.Player;
import org.bukkit.entity.Vehicle;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDismountEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.vehicle.VehicleBlockCollisionEvent;
import org.bukkit.event.vehicle.VehicleEntityCollisionEvent;
import org.bukkit.event.vehicle.VehicleEnterEvent;
import org.bukkit.event.vehicle.VehicleExitEvent;
import org.bukkit.event.vehicle.VehicleMoveEvent;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.util.Vector;
import java.util.UUID;
import peyaj.arena.RaceState;
import peyaj.cosmetics.EditMode;

public class RaceListener implements Listener {

    private final IceBoatRacing plugin;
    private final java.util.Map<UUID, Double> boatMomentum = new java.util.concurrent.ConcurrentHashMap<>();
    private final java.util.Map<UUID, Integer> climbStuckTicks = new java.util.concurrent.ConcurrentHashMap<>();

    public RaceListener(IceBoatRacing plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent e) {
        if (!(e.getWhoClicked() instanceof Player p))
            return;

        // Cancel all inventory clicks for racers to prevent moving lobby/spectator
        // items
        if (plugin.isRacer(p.getUniqueId())) {
            e.setCancelled(true);
        }

        ItemStack clicked = e.getCurrentItem();
        if (clicked == null || clicked.getItemMeta() == null)
            return;

        if (clicked.getType() == Material.COMPASS) {
            boolean isRaceMenu = false;
            if (clicked.getItemMeta().getPersistentDataContainer().has(new NamespacedKey(plugin, "race_menu"), PersistentDataType.BYTE)) {
                isRaceMenu = true;
            } else if (clicked.getItemMeta().displayName() != null) {
                String plain = net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer.plainText()
                        .serialize(clicked.getItemMeta().displayName());
                if (plain.contains("Race Menu")) {
                    isRaceMenu = true;
                }
            }
            if (isRaceMenu) {
                e.setCancelled(true);
                p.closeInventory();
                plugin.guiManager.openMainMenu(p);
                return;
            }
        }

        if (clicked.getType() == Material.RED_DYE) {
            String displayName = clicked.getItemMeta().displayName() != null
                    ? net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer.plainText()
                            .serialize(clicked.getItemMeta().displayName())
                    : "";
            if (displayName.contains("Reset Run")) {
                RaceArena arena = plugin.getPlayerArena(p.getUniqueId());
                if (arena != null && arena.isTimeTrial()) {
                    arena.resetTimeTrial(p);
                    e.setCancelled(true);
                }
            }
        }
    }

    @EventHandler
    public void onPlayerDamage(org.bukkit.event.entity.EntityDamageEvent e) {
        if (e.getEntity() instanceof Player p) {
            RaceArena arena = plugin.getPlayerArena(p.getUniqueId());
            if (arena != null && arena.getState() == RaceState.ACTIVE) {
                e.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onFoodLevelChange(org.bukkit.event.entity.FoodLevelChangeEvent e) {
        if (e.getEntity() instanceof Player p) {
            RaceArena arena = plugin.getPlayerArena(p.getUniqueId());
            if (arena != null && arena.getState() != RaceState.LOBBY) {
                e.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onBlockBreak(org.bukkit.event.block.BlockBreakEvent e) {
        if (plugin.isRacer(e.getPlayer().getUniqueId())) {
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void onBlockPlace(org.bukkit.event.block.BlockPlaceEvent e) {
        if (plugin.isRacer(e.getPlayer().getUniqueId())) {
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void onItemDrop(org.bukkit.event.player.PlayerDropItemEvent e) {
        if (plugin.isRacer(e.getPlayer().getUniqueId())) {
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void onPlayerCommand(org.bukkit.event.player.PlayerCommandPreprocessEvent e) {
        Player p = e.getPlayer();
        if (plugin.isRacer(p.getUniqueId())) {
            String cmd = e.getMessage().toLowerCase();
            if (!cmd.startsWith("/race") && !cmd.startsWith("/iceboat") && !cmd.startsWith("/checkpoint")
                    && !cmd.startsWith("/cp") && !cmd.startsWith("/stuck")) {
                if (!p.hasPermission("race.admin")) {
                    e.setCancelled(true);
                    p.sendMessage(Component.text("You cannot use other commands while in a race!", NamedTextColor.RED));
                }
            }
        }
    }

    @EventHandler
    public void onPlayerTeleport(org.bukkit.event.player.PlayerTeleportEvent e) {
        if (plugin.isRacer(e.getPlayer().getUniqueId())) {
            org.bukkit.event.player.PlayerTeleportEvent.TeleportCause cause = e.getCause();
            if (cause == org.bukkit.event.player.PlayerTeleportEvent.TeleportCause.ENDER_PEARL ||
                    cause.name().equals("CHORUS_FRUIT") ||
                    cause.name().equals("CONSUMABLE_EFFECT")) {
                e.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onChat(AsyncPlayerChatEvent e) {
        Player p = e.getPlayer();
        if (!plugin.inputMode.containsKey(p.getUniqueId()))
            return;

        String mode = plugin.inputMode.remove(p.getUniqueId());
        e.setCancelled(true);
        String input = e.getMessage();

        if (mode.equals("create_arena")) {
            String name = input.replace(" ", "_");
            if (name.isEmpty()) {
                Bukkit.getScheduler().runTask(plugin,
                        () -> p.sendMessage(Component.text("Arena name cannot be empty!", NamedTextColor.RED)));
                return;
            }
            if (plugin.getArena(name) != null) {
                Bukkit.getScheduler().runTask(plugin,
                        () -> p.sendMessage(Component.text("Arena already exists!", NamedTextColor.RED)));
                return;
            }

            RaceArena arena = new RaceArena(name, plugin);
            plugin.addArena(name, arena);
            plugin.editorArena.put(p.getUniqueId(), name);
            plugin.editorMode.put(p.getUniqueId(), EditMode.SPAWN);

            Bukkit.getScheduler().runTask(plugin, () -> {
                p.sendMessage(Component.text("Arena '" + name + "' created! Use the Race Wand to set it up.",
                        NamedTextColor.GREEN));
                p.playSound(p.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1f, 1.5f);
            });
        }
    }

    // Replaced isIce with direct teleports

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onBoatMove(VehicleMoveEvent e) {
        if (!(e.getVehicle() instanceof Boat boat))
            return;
        if (boat.getPassengers().isEmpty() || !(boat.getPassengers().get(0) instanceof Player p))
            return;

        RaceArena arena = plugin.getPlayerArena(p.getUniqueId());
        if (arena != null && arena.getState() == RaceState.STARTING) {
            Location to = e.getTo();
            Location spawn = arena.getPlayerSpawn(p.getUniqueId());
            if (spawn != null && spawn.getWorld() != null && spawn.getWorld().equals(to.getWorld())) {
                double centerX = (plugin.cageSize == 2) ? (spawn.getBlockX() + 1.0) : (spawn.getBlockX() + 0.5);
                double centerZ = (plugin.cageSize == 2) ? (spawn.getBlockZ() + 1.0) : (spawn.getBlockZ() + 0.5);
                double maxOffset = (plugin.cageSize == 2) ? 0.95 : 1.45;
                double clampLimit = (plugin.cageSize == 2) ? 0.90 : 1.40;

                double dx = Math.abs(to.getX() - centerX);
                double dz = Math.abs(to.getZ() - centerZ);

                // Allow completely free rotation and movement inside the cage air space!
                // Only clamp if player attempts to glitch out through the cage walls:
                if (dx > maxOffset || dz > maxOffset) {
                    Location clamped = to.clone();
                    if (dx > maxOffset) {
                        clamped.setX(centerX + Math.signum(to.getX() - centerX) * clampLimit);
                    }
                    if (dz > maxOffset) {
                        clamped.setZ(centerZ + Math.signum(to.getZ() - centerZ) * clampLimit);
                    }
                    // CRITICAL: Preserve yaw & pitch so camera and boat rotation are never snapped back!
                    clamped.setYaw(to.getYaw());
                    clamped.setPitch(to.getPitch());
                    boat.setVelocity(new Vector(0, 0, 0));
                    boat.teleport(clamped);
                }
            }
            return;
        }

        // Custom boat mechanics (staircase gliding, step height, momentum tracking) strictly apply during active race matches on race boats
        if (arena == null || arena.getState() != RaceState.ACTIVE || !plugin.isRaceBoat(boat)) {
            return;
        }

        // Ensure step height is set for Paper native smooth stepping
        try {
            boat.getClass().getMethod("setStepHeight", float.class).invoke(boat, 1.25f);
        } catch (Throwable ignored) {
        }

        Location from = e.getFrom();
        Location to = e.getTo();

        Vector velocity = boat.getVelocity();
        double speed = velocity.clone().setY(0).length();

        if (speed > 0.05) {
            boatMomentum.put(boat.getUniqueId(), speed);
        }

        double moveDist = from.distanceSquared(to);
        if (speed < 0.02 && moveDist < 0.0001)
            return;

        // Determine forward direction: prefer actual motion vector over facing when moving
        Vector moveVec = to.toVector().subtract(from.toVector()).setY(0);
        Vector direction;
        if (moveVec.lengthSquared() > 0.0004) {
            direction = moveVec.normalize();
        } else {
            direction = boat.getLocation().getDirection().setY(0);
            if (direction.lengthSquared() > 0.0001) {
                direction.normalize();
            } else {
                direction = new Vector(0, 0, 1);
            }
        }

        Location boatLoc = boat.getLocation();

        // Check ahead for 1-block ice step-ups (staircase gliding)
        double maxProbe = Math.min(1.2, Math.max(0.4, speed + 0.2));
        double[] offsets = { 0.25, 0.55, maxProbe };
        boolean isClimbing = false;

        for (double offset : offsets) {
            Location check = boatLoc.clone().add(direction.clone().multiply(offset));
            Block wallBlock = check.getBlock();

            if (!wallBlock.getType().isSolid())
                continue;

            // Restrict smooth staircase climbing exclusively to ICE block types
            if (!Utils.isIceBlock(wallBlock.getType()))
                continue;

            Block aboveWall = wallBlock.getRelative(org.bukkit.block.BlockFace.UP);
            Block twoAboveWall = aboveWall.getRelative(org.bukkit.block.BlockFace.UP);

            if (!aboveWall.getType().isSolid() && !twoAboveWall.getType().isSolid()) {
                double diffY = (wallBlock.getY() + 1.0) - boatLoc.getY();

                // 1-block ice step up (diffY between 0.05 and 1.5)
                if (diffY > 0.05 && diffY <= 1.5) {
                    double forwardSpeed = Math.max(speed, boatMomentum.getOrDefault(boat.getUniqueId(), 0.8));
                    int stuckCount = climbStuckTicks.getOrDefault(boat.getUniqueId(), 0) + 1;

                    if (stuckCount >= 4) {
                        // Failsafe: if velocity impulse didn't clear the step after 4 ticks, snap onto the step
                        climbStuckTicks.remove(boat.getUniqueId());
                        if (arena != null) {
                            arena.markTeleportGrace(p.getUniqueId());
                        }
                        Location stepLoc = boatLoc.clone().add(direction.clone().multiply(0.65));
                        stepLoc.setY(wallBlock.getY() + 1.0);
                        stepLoc.setYaw(boatLoc.getYaw());
                        stepLoc.setPitch(boatLoc.getPitch());
                        boat.teleport(stepLoc);
                        boat.setVelocity(direction.clone().multiply(forwardSpeed).setY(0.0));
                    } else {
                        climbStuckTicks.put(boat.getUniqueId(), stuckCount);
                        // Smooth vertical impulse: glide up like sprinting without camera jitter
                        boat.setVelocity(new Vector(direction.getX() * forwardSpeed, 0.42, direction.getZ() * forwardSpeed));
                    }

                    isClimbing = true;
                    break;
                }
            }
        }

        if (!isClimbing) {
            climbStuckTicks.remove(boat.getUniqueId());
        }

        // Zero-Collision Assist for Racing Boats (No Teleports, No Leapfrog)
        if (arena != null && arena.getState() == RaceState.ACTIVE) {
            for (UUID otherUuid : arena.getPlayers()) {
                if (otherUuid.equals(p.getUniqueId())) continue;
                Boat otherBoat = arena.getPlayerBoat(otherUuid);
                if (otherBoat == null || !otherBoat.isValid() || otherBoat.getWorld() == null || !otherBoat.getWorld().equals(boatLoc.getWorld())) continue;

                double distSq = boatLoc.distanceSquared(otherBoat.getLocation());
                if (distSq < 3.24) { // Within 1.8 blocks of another boat
                    // Lock velocity forward along driving direction so boats never bounce, slow down, or get shoved into walls
                    double forwardSpeed = Math.max(speed, boatMomentum.getOrDefault(boat.getUniqueId(), 0.8));
                    boat.setVelocity(direction.clone().multiply(forwardSpeed).setY(boat.getVelocity().getY()));
                }
            }
        }

        // Stick smoothly to block top after climb (staircase effect)
        if (!isClimbing && velocity.getY() > 0.05) {
            Block below = boatLoc.clone().subtract(0, 0.1, 0).getBlock();
            if (below.getType().isSolid() && Utils.isIceBlock(below.getType())) {
                double forwardSpeed = Math.max(speed, boatMomentum.getOrDefault(boat.getUniqueId(), 0.8));
                boat.setVelocity(direction.clone().multiply(forwardSpeed).setY(0.0));
            }
        }
    }

    @EventHandler
    public void onBoatCollision(VehicleBlockCollisionEvent e) {
        if (!(e.getVehicle() instanceof Boat boat))
            return;
        if (boat.getPassengers().isEmpty() || !(boat.getPassengers().get(0) instanceof Player p))
            return;

        RaceArena arena = plugin.getPlayerArena(p.getUniqueId());
        if (arena == null || arena.getState() != RaceState.ACTIVE || !plugin.isRaceBoat(boat))
            return;

        Block block = e.getBlock();
        // Restrict collision climbing strictly to ICE block types
        if (!Utils.isIceBlock(block.getType()))
            return;

        Block aboveBlock = block.getRelative(org.bukkit.block.BlockFace.UP);
        Block twoAbove = aboveBlock.getRelative(org.bukkit.block.BlockFace.UP);

        if (!aboveBlock.getType().isSolid() && !twoAbove.getType().isSolid()) {
            double diffY = (block.getY() + 1.0) - boat.getLocation().getY();

            if (diffY > 0.05 && diffY <= 1.5) {
                Vector dir = boat.getLocation().getDirection().setY(0);
                if (dir.lengthSquared() < 0.0001) {
                    dir = block.getLocation().add(0.5, 0, 0.5).toVector().subtract(boat.getLocation().toVector()).setY(0);
                }
                if (dir.lengthSquared() > 0.0001) {
                    dir.normalize();
                } else {
                    dir = new Vector(0, 0, 1);
                }

                double forwardSpeed = Math.max(0.7, boatMomentum.getOrDefault(boat.getUniqueId(), 0.9));
                // Smooth vertical impulse on impact
                boat.setVelocity(new Vector(dir.getX() * forwardSpeed, 0.42, dir.getZ() * forwardSpeed));
            }
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onVehicleEntityCollision(VehicleEntityCollisionEvent e) {
        Vehicle vehicle = e.getVehicle();
        org.bukkit.entity.Entity entity = e.getEntity();

        boolean isRaceCollision = false;

        if (vehicle instanceof Boat b && plugin.isRaceBoat(b)) {
            isRaceCollision = true;
        } else if (entity instanceof Boat b && plugin.isRaceBoat(b)) {
            isRaceCollision = true;
        } else if (vehicle.getPassengers().stream().anyMatch(p -> p instanceof Player pl && plugin.isRacer(pl.getUniqueId()))) {
            isRaceCollision = true;
        } else if (entity instanceof Player pl && plugin.isRacer(pl.getUniqueId())) {
            isRaceCollision = true;
        }

        if (isRaceCollision) {
            e.setCancelled(true);
            try {
                e.setCollisionCancelled(true);
                e.setPickupCancelled(true);
            } catch (Throwable ignored) {
            }
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onVehicleEnter(VehicleEnterEvent e) {
        if (e.getVehicle() instanceof Boat b && plugin.isRaceBoat(b)) {
            org.bukkit.entity.Entity entered = e.getEntered();
            // Disallow entering if boat already has a driver, or if the entity is not an active racer
            if (!b.getPassengers().isEmpty()) {
                e.setCancelled(true);
            } else if (entered instanceof Player p) {
                if (!plugin.isRacer(p.getUniqueId())) {
                    e.setCancelled(true);
                }
            } else {
                e.setCancelled(true);
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onVehicleExit(VehicleExitEvent e) {
        if (!(e.getVehicle() instanceof Boat boat) || !(e.getExited() instanceof Player p))
            return;

        RaceArena arena = plugin.getPlayerArena(p.getUniqueId());
        if (arena != null
                && (arena.getState() == RaceState.ACTIVE || arena.getState() == RaceState.STARTING)
                && !arena.isSpectator(p.getUniqueId())
                && arena.getPlayerBoat(p.getUniqueId()) == boat
                && boat.isValid() && !boat.isDead()) {
            e.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onDismount(EntityDismountEvent e) {
        if (!(e.getDismounted() instanceof Boat boat))
            return;

        if (e.getEntity() instanceof Player p) {
            RaceArena arena = plugin.getPlayerArena(p.getUniqueId());
            if (arena != null
                    && (arena.getState() == RaceState.ACTIVE || arena.getState() == RaceState.STARTING)
                    && !arena.isSpectator(p.getUniqueId())
                    && arena.getPlayerBoat(p.getUniqueId()) == boat
                    && boat.isValid() && !boat.isDead()) {
                e.setCancelled(true);
                return;
            }
        }

        boatMomentum.remove(boat.getUniqueId());
        climbStuckTicks.remove(boat.getUniqueId());
    }

    @EventHandler
    public void onVehicleDamage(org.bukkit.event.vehicle.VehicleDamageEvent e) {
        if (e.getVehicle() instanceof Boat boat && !boat.getPassengers().isEmpty()) {
            if (boat.getPassengers().get(0) instanceof Player p) {
                if (plugin.isRacer(p.getUniqueId())) {
                    e.setCancelled(true);
                }
            }
        }
    }

    @EventHandler
    public void onVehicleDestroy(org.bukkit.event.vehicle.VehicleDestroyEvent e) {
        if (e.getVehicle() instanceof Boat boat && !boat.getPassengers().isEmpty()) {
            if (boat.getPassengers().get(0) instanceof Player p) {
                if (plugin.isRacer(p.getUniqueId())) {
                    e.setCancelled(true);
                }
            }
        }
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent e) {
        Player p = e.getPlayer();
        RaceArena arena = plugin.getPlayerArena(p.getUniqueId());
        if (arena != null) {
            arena.removePlayer(p);
        }
        plugin.editorArena.remove(p.getUniqueId());
        plugin.editorMode.remove(p.getUniqueId());
        plugin.activeVisualizers.remove(p.getUniqueId());
        plugin.inputMode.remove(p.getUniqueId());
        plugin.openBoatUtilsPlayers.remove(p.getUniqueId());
        if (p.getVehicle() instanceof Boat b) {
            boatMomentum.remove(b.getUniqueId());
            climbStuckTicks.remove(b.getUniqueId());
        }
        boatMomentum.remove(p.getUniqueId());
        climbStuckTicks.remove(p.getUniqueId());
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent e) {
        Player p = e.getPlayer();
        ItemStack item = e.getItem();

        if (item == null || item.getItemMeta() == null)
            return;

        // Check for race wand
        if (item.getItemMeta().getPersistentDataContainer().has(plugin.guiManager.raceWandKey,
                PersistentDataType.BYTE)) {
            e.setCancelled(true);
            handleWand(p, e.getAction(), e.getClickedBlock());
            return;
        }

        // Check for race menu compass
        if (item.getType() == Material.COMPASS && (e.getAction() == Action.RIGHT_CLICK_AIR || e.getAction() == Action.RIGHT_CLICK_BLOCK)) {
            boolean isRaceMenu = false;
            if (item.getItemMeta().getPersistentDataContainer().has(new NamespacedKey(plugin, "race_menu"), PersistentDataType.BYTE)) {
                isRaceMenu = true;
            } else if (item.getItemMeta().displayName() != null) {
                String plain = net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer.plainText()
                        .serialize(item.getItemMeta().displayName());
                if (plain.contains("Race Menu")) {
                    isRaceMenu = true;
                }
            }
            if (isRaceMenu) {
                e.setCancelled(true);
                plugin.guiManager.openMainMenu(p);
                return;
            }
        }

        // Check for reset run item
        if (item.getType() == Material.RED_DYE) {
            String displayName = item.getItemMeta().displayName() != null
                    ? net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer.plainText()
                            .serialize(item.getItemMeta().displayName())
                    : "";
            if (displayName.contains("Reset Run")) {
                RaceArena arena = plugin.getPlayerArena(p.getUniqueId());
                if (arena != null && arena.isTimeTrial()) {
                    e.setCancelled(true);
                    arena.resetTimeTrial(p);
                }
            }
        }

        // Spectator items
        if (plugin.isRacer(p.getUniqueId())) {
            RaceArena arena = plugin.getPlayerArena(p.getUniqueId());
            if (arena != null && arena.isSpectator(p.getUniqueId())) {
                e.setCancelled(true);
                if (item.getType() == Material.CLOCK && e.getAction().name().contains("RIGHT")) {
                    arena.cycleSpectatorMode(p);
                } else if (item.getType() == Material.BARRIER && e.getAction().name().contains("RIGHT")) {
                    arena.removePlayer(p);
                }
            }
        }
    }

    private void handleWand(Player p, Action action, Block clickedBlock) {
        String arenaName = plugin.editorArena.get(p.getUniqueId());
        EditMode mode = plugin.editorMode.get(p.getUniqueId());

        if (arenaName == null || mode == null) {
            p.sendMessage(Component.text("Select an arena to edit from the Admin Panel first!", NamedTextColor.RED));
            return;
        }

        RaceArena arena = plugin.getArena(arenaName);
        if (arena == null) {
            p.sendMessage(Component.text("Arena '" + arenaName + "' not found.", NamedTextColor.RED));
            return;
        }

        if (action == Action.RIGHT_CLICK_AIR || action == Action.RIGHT_CLICK_BLOCK) {
            if (p.isSneaking() && clickedBlock != null) {
                // Shift+Right-Click: Remove point
                handleRemovePoint(p, arena, mode, clickedBlock);
            } else {
                // Right-Click: Cycle mode
                EditMode next = mode.next();
                plugin.editorMode.put(p.getUniqueId(), next);
                p.sendMessage(Component.text("Wand mode: " + next.displayName, next.color));
                p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 1f, 1.2f);
            }
            return;
        }

        if (action == Action.LEFT_CLICK_AIR || action == Action.LEFT_CLICK_BLOCK) {
            // Left-Click: Add point
            Location loc = clickedBlock != null ? clickedBlock.getLocation().add(0.5, 1, 0.5) : p.getLocation();

            switch (mode) {
                case SPAWN -> {
                    arena.addSpawn(loc);
                    p.sendMessage(Component.text("Added Spawn #" + arena.getSpawns().size(), NamedTextColor.GREEN));
                }
                case CHECKPOINT -> {
                    arena.addCheckpoint(loc);
                    p.sendMessage(
                            Component.text("Added Checkpoint #" + arena.getCheckpoints().size(), NamedTextColor.RED));
                }
                case FINISH_1 -> {
                    arena.setFinishLine(loc, arena.getFinishPos2());
                    p.sendMessage(Component.text("Set Finish Position 1", NamedTextColor.AQUA));
                }
                case FINISH_2 -> {
                    arena.setFinishLine(arena.getFinishPos1(), loc);
                    p.sendMessage(Component.text("Set Finish Position 2", NamedTextColor.AQUA));
                }
                case LOBBY -> {
                    arena.setLobby(loc);
                    p.sendMessage(Component.text("Set Pre-Race Lobby", NamedTextColor.GOLD));
                }
                case MAIN_LOBBY -> {
                    arena.setMainLobby(loc);
                    p.sendMessage(Component.text("Set Main Lobby (Post-Race)", NamedTextColor.YELLOW));
                }
                case LEADERBOARD -> {
                    arena.setLeaderboardLocation(loc);
                    p.sendMessage(Component.text("Set Leaderboard Hologram Position", NamedTextColor.LIGHT_PURPLE));
                }
            }
            p.playSound(p.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1f, 2f);
            plugin.saveArenas();
        }
    }

    private void handleRemovePoint(Player p, RaceArena arena, EditMode mode, Block clickedBlock) {
        Location loc = clickedBlock.getLocation();
        boolean removed = false;

        switch (mode) {
            case SPAWN -> removed = arena.removeNodeAtBlock(arena.getSpawns(), loc);
            case CHECKPOINT -> removed = arena.removeNodeAtBlock(arena.getCheckpoints(), loc);
            default -> p.sendMessage(Component.text("Can only remove spawns and checkpoints!", NamedTextColor.RED));
        }

        if (removed) {
            p.sendMessage(Component.text("Removed point!", NamedTextColor.YELLOW));
            p.playSound(p.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1f, 0.5f);
            plugin.saveArenas();
        } else {
            p.sendMessage(Component.text("No point found at that location.", NamedTextColor.GRAY));
        }
    }
}