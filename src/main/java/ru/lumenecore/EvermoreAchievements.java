package ru.lumenecore;

import net.fabricmc.api.ModInitializer;

import net.minecraft.resources.ResourceLocation;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.lumenecore.achievement.AchievementEvents;
import ru.lumenecore.achievement.AdditionalAchievementEvents;
import ru.lumenecore.network.AdvancementSyncServer;

public class EvermoreAchievements implements ModInitializer {
	public static final String MOD_ID = "evermoreachievements";

	
	
	
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		
		
		


		AdvancementSyncServer.register();
		AchievementEvents.register();
		AdditionalAchievementEvents.register();
		LOGGER.info("Evermore Achievements initialized");
	}

	public static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}
}
