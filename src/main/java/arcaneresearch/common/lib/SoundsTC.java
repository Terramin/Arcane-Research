package arcaneresearch.common.lib;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import arcaneresearch.init.ModSounds;

public class SoundsTC {
    public static SoundEvent zap;
    public static SoundEvent heartbeat;
    public static SoundEvent spill;
    public static SoundEvent bubble;
    public static SoundEvent creak;
    public static SoundEvent squeek;
    public static SoundEvent jar;
    public static SoundEvent swarm;
    public static SoundEvent swarmattack;
    public static SoundEvent fly;
    public static SoundEvent key;
    public static SoundEvent ticks;
    public static SoundEvent clack;
    public static SoundEvent pump;
    public static SoundEvent poof;
    public static SoundEvent page;
    public static SoundEvent learn;
    public static SoundEvent write;
    public static SoundEvent erase;
    public static SoundEvent brain;
    public static SoundEvent crystal;
    public static SoundEvent wispdead;
    public static SoundEvent wisplive;
    public static SoundEvent wand;
    public static SoundEvent wandfail;
    public static SoundEvent rumble;
    public static SoundEvent ice;
    public static SoundEvent jacobs;
    public static SoundEvent hhoff;
    public static SoundEvent hhon;
    public static SoundEvent pech_idle;
    public static SoundEvent pech_trade;
    public static SoundEvent pech_dice;
    public static SoundEvent pech_hit;
    public static SoundEvent pech_death;
    public static SoundEvent pech_charge;
    public static SoundEvent shock;
    public static SoundEvent craftfail;
    public static SoundEvent scan;
    public static SoundEvent craftstart;
    public static SoundEvent runicShieldEffect;
    public static SoundEvent runicShieldCharge;
    public static SoundEvent wind;
    public static SoundEvent tool;
    public static SoundEvent gore;
    public static SoundEvent tentacle;
    public static SoundEvent upgrade;
    public static SoundEvent whispers;
    public static SoundEvent monolith;
    public static SoundEvent infuser;
    public static SoundEvent infuserstart;
    public static SoundEvent egidle;
    public static SoundEvent egattack;
    public static SoundEvent egdeath;
    public static SoundEvent egscreech;
    public static SoundEvent crabclaw;
    public static SoundEvent crabdeath;
    public static SoundEvent crabtalk;
    public static SoundEvent chant;
    public static SoundEvent coins;
    public static SoundEvent urnbreak;
    public static SoundEvent evilportal;
    public static SoundEvent grind;
    public static SoundEvent dust;
    public static SoundEvent pageturn;
    public static ResourceKey<BlockSoundSet> GORE;
    public static ResourceKey<BlockSoundSet> CRYSTAL;
    public static ResourceKey<BlockSoundSet> JAR;
    public static ResourceKey<BlockSoundSet> URN;

    public static void init() {
        try {
            zap = ModSounds.ZAP.get();
            heartbeat = ModSounds.HEARTBEAT.get();
            spill = ModSounds.SPILL.get();
            bubble = ModSounds.BUBBLE.get();
            creak = ModSounds.CREAK.get();
            squeek = ModSounds.SQUEEK.get();
            jar = ModSounds.JAR.get();
            swarm = ModSounds.SWARM.get();
            swarmattack = ModSounds.SWARM_ATTACK.get();
            fly = ModSounds.FLY.get();
            key = ModSounds.KEY.get();
            ticks = ModSounds.TICKS.get();
            clack = ModSounds.CLACK.get();
            pump = ModSounds.PUMP.get();
            poof = ModSounds.POOF.get();
            page = ModSounds.PAGE.get();
            pageturn = ModSounds.PAGE_TURN.get();
            learn = ModSounds.LEARN.get();
            write = ModSounds.WRITE.get();
            erase = ModSounds.ERASE.get();
            brain = ModSounds.BRAIN.get();
            crystal = ModSounds.CRYSTAL.get();
            wispdead = ModSounds.WISP_DEAD.get();
            wisplive = ModSounds.WISP_LIVE.get();
            wand = ModSounds.WAND.get();
            wandfail = ModSounds.WAND_FAIL.get();
            rumble = ModSounds.RUMBLE.get();
            ice = ModSounds.ICE.get();
            jacobs = ModSounds.JACOBS.get();
            hhoff = ModSounds.HH_OFF.get();
            hhon = ModSounds.HH_ON.get();
            pech_idle = ModSounds.PECH_IDLE.get();
            pech_trade = ModSounds.PECH_TRADE.get();
            pech_dice = ModSounds.PECH_DICE.get();
            pech_hit = ModSounds.PECH_HIT.get();
            pech_death = ModSounds.PECH_DEATH.get();
            pech_charge = ModSounds.PECH_CHARGE.get();
            shock = ModSounds.SHOCK.get();
            craftfail = ModSounds.CRAFT_FAIL.get();
            scan = ModSounds.SCAN.get();
            craftstart = ModSounds.CRAFT_START.get();
            runicShieldEffect = ModSounds.RUNIC_SHIELD_EFFECT.get();
            runicShieldCharge = ModSounds.RUNIC_SHIELD_CHARGE.get();
            wind = ModSounds.WIND.get();
            tool = ModSounds.TOOL.get();
            gore = ModSounds.GORE.get();
            tentacle = ModSounds.TENTACLE.get();
            upgrade = ModSounds.UPGRADE.get();
            whispers = ModSounds.WHISPERS.get();
            monolith = ModSounds.MONOLITH.get();
            infuser = ModSounds.INFUSER.get();
            infuserstart = ModSounds.INFUSER_START.get();
            egidle = ModSounds.EG_IDLE.get();
            egattack = ModSounds.EG_ATTACK.get();
            egdeath = ModSounds.EG_DEATH.get();
            egscreech = ModSounds.EG_SCREECH.get();
            crabclaw = ModSounds.CRAB_CLAW.get();
            crabdeath = ModSounds.CRAB_DEATH.get();
            crabtalk = ModSounds.CRAB_TALK.get();
            chant = ModSounds.CHANT.get();
            coins = ModSounds.COINS.get();
            urnbreak = ModSounds.URN_BREAK.get();
            evilportal = ModSounds.EVIL_PORTAL.get();
            grind = ModSounds.GRIND.get();
            dust = ModSounds.DUST.get();
        } catch (Exception ignored) {
        }
        registerSoundTypes();
    }

    public static void registerSoundTypes() {
        try {
            GORE = ModSounds.GORE_TYPE.getKey();
            CRYSTAL = ModSounds.CRYSTAL_TYPE.getKey();
            JAR = ModSounds.JAR_TYPE.getKey();
            URN = ModSounds.URN_TYPE.getKey();
        } catch (Exception ignored) {
        }
    }
}
