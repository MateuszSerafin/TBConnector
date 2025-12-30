package pl.techblock.tbconnector;

import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import pl.b4gu5.data.islandData;
import pl.b4gu5.data.roles.rolesType;
import pl.b4gu5.techislandsbukkit.TechIslandsBukkit;
import pl.b4gu5.techislandsbukkit.events.spigot.*;
import pl.techblock.sync.TBSyncAPI;
import pl.techblock.sync.api.PartyPlayer;
import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class ListenerIslands implements Listener {

    @EventHandler(priority = EventPriority.MONITOR)
    public void onCreateIsland(createEvent createIsland) {
        TBConnector.logger().info("Creating island: " + createIsland.getIslandData().getIslandUUID());

        islandData data = createIsland.getIslandData();
        Wrapper wrapper = new Wrapper(createIsland.getIslandData());
        for (UUID uuid : wrapper.getPlayersWithOwner()) {
            TBSyncAPI.loadPlayerFromDB(uuid);
        }
        TBSyncAPI.loadPartyFromDB(data.getIslandUUID(), wrapper.getOwner(), wrapper.getPlayersWithoutOwner());
        String worldName = TechIslandsBukkit.getIslandWorldName(data.getIslandUUID());
        TBSyncAPI.loadPerWorldModDataFromDB(worldName);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onLoadIsland(loadEvent loadIsland) {
        TBConnector.logger().info("Loading island: " + loadIsland.getIslandData().getIslandUUID());

        islandData data = loadIsland.getIslandData();
        Wrapper wrapper = new Wrapper(loadIsland.getIslandData());
        for (UUID uuid : wrapper.getPlayersWithOwner()) {
            TBSyncAPI.loadPlayerFromDB(uuid);
        }
        TBSyncAPI.loadPartyFromDB(data.getIslandUUID(), wrapper.getOwner(), wrapper.getPlayersWithoutOwner());
        String worldName = TechIslandsBukkit.getIslandWorldName(data.getIslandUUID());
        TBSyncAPI.loadPerWorldModDataFromDB(worldName);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onSaveIsland(saveEvent saveIsland) {
        TBConnector.logger().info("Save island: " + saveIsland.getIslandData().getIslandUUID());

        islandData data = saveIsland.getIslandData();
        Wrapper wrapper = new Wrapper(saveIsland.getIslandData());
        for (UUID uuid : wrapper.getPlayersWithOwner()) {
            TBSyncAPI.savePlayerToDB(uuid);
        }
        TBSyncAPI.savePartyToDB(data.getIslandUUID(), wrapper.getOwner(), wrapper.getPlayersWithoutOwner());
        String worldName = TechIslandsBukkit.getIslandWorldName(data.getIslandUUID());
        TBSyncAPI.savePerWorldModDataToDB(worldName);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onCleanupIsland(unloadEvent unloadIsland) {
        TBConnector.logger().info("Cleaning Up island: " + unloadIsland.getIslandData().getIslandUUID());

        islandData data = unloadIsland.getIslandData();
        Wrapper wrapper = new Wrapper(unloadIsland.getIslandData());
        for (UUID uuid : wrapper.getPlayersWithOwner()) {
            TBSyncAPI.playerCleanUp(uuid);
        }
        TBSyncAPI.cleanUpParty(data.getIslandUUID(), wrapper.getOwner(), wrapper.getPlayersWithoutOwner());
        String worldName = TechIslandsBukkit.getIslandWorldName(data.getIslandUUID());
        TBSyncAPI.worldCleanUp(worldName);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onMemberAdded(memberAdded event) {
        TBConnector.logger().info("Adding member: " + event.getPlayerName() + " to island: " + event.getIslandUUID());
        TBSyncAPI.addMember(event.getIslandUUID(), new PartyPlayer(event.getPlayerUUID(), event.getPlayerName()));
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onMemberRemoved(memberRemoved event) {
        TBConnector.logger().info("Removing member: " + event.getPlayerName() + " from island: " + event.getIslandUUID());
        TBSyncAPI.removeMember(event.getIslandUUID(), new PartyPlayer(event.getPlayerUUID(), event.getPlayerName()));
    }
}

class Wrapper {

    @Nullable
    PartyPlayer owner = null;
    List<PartyPlayer> playersWithoutOwner = new ArrayList<PartyPlayer>();
    List<UUID> playersWithOwner = new ArrayList<UUID>();

    public Wrapper(islandData data) {
        for (Map.Entry<UUID, rolesType> uuiDrolesTypeEntry : data.getRolesManager().getPlayers().entrySet()) {
            String username = data.getRolesManager().getPlayersNames().get(uuiDrolesTypeEntry.getKey());

            if(uuiDrolesTypeEntry.getValue().getNumVal() == 4) {
                owner = new PartyPlayer(uuiDrolesTypeEntry.getKey(), username);
                playersWithOwner.add(uuiDrolesTypeEntry.getKey());
                continue;
            };
            playersWithoutOwner.add(new PartyPlayer(uuiDrolesTypeEntry.getKey(), username));
            playersWithOwner.add(uuiDrolesTypeEntry.getKey());
        }

        if(owner == null){
            Bukkit.getLogger().severe("For some reason island owner is null, won't load player data");
            throw new RuntimeException("For some reason island owner is null, won't load player data");
        }
    }

    public List<PartyPlayer> getPlayersWithoutOwner() {
        return playersWithoutOwner;
    }

    public List<UUID> getPlayersWithOwner() {
        return playersWithOwner;
    }

    public @Nullable PartyPlayer getOwner() {
        return owner;
    }
}