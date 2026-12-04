package ru.lumenecore.client;

import net.fabricmc.api.ClientModInitializer;
import ru.lumenecore.client.network.AdvancementSyncClient;

public class EvermoreAchievementsClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		AdvancementSyncClient.register();
	}
}