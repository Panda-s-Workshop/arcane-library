package com.panda.arcane.neoforge.client;

import com.panda.arcane.ArcaneMod;
import com.panda.arcane.client.ArcaneFeedback;
import com.panda.arcane.client.ArcaneLecternScreen;
import com.panda.arcane.client.ArcaneRenderers;
import com.panda.arcane.client.ArcaneTooltips;
import com.panda.arcane.client.ClientSinks;
import com.panda.arcane.client.CodexScreen;
import com.panda.arcane.client.DeconstructionScreen;
import com.panda.arcane.client.DevExit;
import com.panda.arcane.client.boss.ArchivistClient;
import com.panda.arcane.client.creatures.CreatureLayers;
import com.panda.arcane.client.mobsb.MobsBClient;
import com.panda.arcane.client.particle.ArcaneParticles;
import com.panda.arcane.lectern.ArcaneLecternMenu;
import com.panda.arcane.lectern.DeconstructionMenu;
import com.panda.arcane.registry.ModMenus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.particle.ParticleResources;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.Music;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterHudLayersEvent;
import net.neoforged.neoforge.client.event.SelectMusicEvent;
import net.neoforged.neoforge.client.gui.VanillaHudLayers;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.GameShuttingDownEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

/** The NeoForge client entry point: hands the common client registrations NeoForge's events. */
@Mod(value = ArcaneMod.MODID, dist = Dist.CLIENT)
public final class ArcaneClient {
    public ArcaneClient(IEventBus modBus, ModContainer container) {
        modBus.addListener(ArcaneClient::registerClientObjects);
        modBus.addListener((EntityRenderersEvent.RegisterLayerDefinitions e) -> {
            CreatureLayers.register(e::registerLayerDefinition);
            MobsBClient.registerLayers(e::registerLayerDefinition);
            ArchivistClient.registerLayers(e::registerLayerDefinition);
        });
        modBus.addListener((RegisterHudLayersEvent e) -> e.registerAbove(VanillaHudLayers.CROSSHAIR, ArcaneFeedback.STUDY_LAYER, ArcaneFeedback::studyBar));

        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post e) -> ArcaneFeedback.onClientTick());
        NeoForge.EVENT_BUS.addListener((GameShuttingDownEvent e) -> DevExit.onClientStopping());
        NeoForge.EVENT_BUS.addListener((ItemTooltipEvent e) -> ArcaneTooltips.onTooltip(e.getItemStack(), e.getEntity(), e.getFlags(), e.getToolTip()));
        NeoForge.EVENT_BUS.addListener((SelectMusicEvent e) -> {
            Music fight = ArchivistClient.music();
            if (fight != null) e.overrideMusic(fight);
        });
        ArcaneMod.openCodex = () -> Minecraft.getInstance().gui.setScreen(new CodexScreen());
    }

    /** Client registry entries carry the id of the menu, entity or particle they belong to; that is how vanilla pairs them. */
    private static void registerClientObjects(RegisterEvent event) {
        event.register(ClientRegistries.MENU_SCREEN, r -> {
            MenuScreens.ScreenConstructor<ArcaneLecternMenu, ArcaneLecternScreen> lectern = ArcaneLecternScreen::new;
            MenuScreens.ScreenConstructor<DeconstructionMenu, DeconstructionScreen> deconstruction = DeconstructionScreen::new;
            r.register(BuiltInRegistries.MENU.getKey(ModMenus.LECTERN.get()), lectern);
            r.register(BuiltInRegistries.MENU.getKey(ModMenus.DECONSTRUCTION.get()), deconstruction);
        });
        event.register(ClientRegistries.ENTITY_RENDERER, r -> ArcaneRenderers.register(new ClientSinks.Renderers() {
            @Override
            public <E extends Entity> void register(EntityType<? extends E> type, EntityRendererProvider<E> provider) {
                r.register(BuiltInRegistries.ENTITY_TYPE.getKey(type), provider);
            }
        }));
        event.register(ClientRegistries.PARTICLE_PROVIDER, r -> ArcaneParticles.register(new ClientSinks.Particles() {
            @Override
            public <T extends ParticleOptions> void sprites(ParticleType<T> type, ClientSinks.SpriteProvider<T> provider) {
                r.register(BuiltInRegistries.PARTICLE_TYPE.getKey(type), ParticleResources.instantiateSpriteParticleRegistration(type, provider::create));
            }
        }));
    }
}
