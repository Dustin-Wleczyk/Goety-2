package com.Polarice3.Goety.init;

import com.Polarice3.Goety.Goety;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;

public class ModKeybindings {
    private static final KeyMapping.Category GENERAL = new KeyMapping.Category(Goety.location("general"));
    private static final KeyMapping.Category LICH = new KeyMapping.Category(Goety.location("lich"));
    private static final KeyMapping.Category WITCH = new KeyMapping.Category(Goety.location("witch"));
    private static final KeyMapping.Category MOUNT = new KeyMapping.Category(Goety.location("mount"));

    public static final KeyMapping[] keyBindings = new KeyMapping[16];

    public static void register(RegisterKeyMappingsEvent event) {
        event.registerCategory(GENERAL);
        event.registerCategory(LICH);
        event.registerCategory(WITCH);
        event.registerCategory(MOUNT);
        keyBindings[0] = new KeyMapping("key.goety.wand", InputConstants.KEY_Z, GENERAL);
        keyBindings[1] = new KeyMapping("key.goety.focusCircle", InputConstants.KEY_X, GENERAL);
        keyBindings[2] = new KeyMapping("key.goety.bag", InputConstants.KEY_C, GENERAL);
        keyBindings[3] = new KeyMapping("key.goety.witch.robe", InputConstants.KEY_V, WITCH);
        keyBindings[4] = new KeyMapping("key.goety.ceaseFire", InputConstants.KEY_B, GENERAL);
        keyBindings[5] = new KeyMapping("key.goety.lich.magnet", InputConstants.KEY_R, LICH);
        keyBindings[6] = new KeyMapping("key.goety.lich.nightVision", InputConstants.KEY_M, LICH);
        keyBindings[7] = new KeyMapping("key.goety.witch.extractPotions", InputConstants.KEY_G, WITCH);
        keyBindings[8] = new KeyMapping("key.goety.witch.brewBag", InputConstants.KEY_H, WITCH);
        keyBindings[9] = new KeyMapping("key.goety.witch.brewCircle", InputConstants.KEY_J, WITCH);
        keyBindings[10] = new KeyMapping("key.goety.mount.roar", InputConstants.KEY_R, MOUNT);
        keyBindings[11] = new KeyMapping("key.goety.mount.freeRoam", InputConstants.KEY_H, MOUNT);
        keyBindings[12] = new KeyMapping("key.goety.lich.lichForm", InputConstants.KEY_N, LICH);
        keyBindings[13] = new KeyMapping("key.goety.lich.laugh", InputConstants.KEY_K, LICH);
        keyBindings[14] = new KeyMapping("key.goety.activate_curio", InputConstants.KEY_G, GENERAL);
        keyBindings[15] = new KeyMapping("key.goety.dismiss", InputConstants.getKey("key.keyboard.keypad.decimal").getValue(), GENERAL);

        for (KeyMapping keyBinding : keyBindings) {
            event.register(keyBinding);
        }
    }

    public static KeyMapping wandSlot(){
        if (keyBindings[0] != null) {
            return keyBindings[0];
        } else {
            return null;
        }
    }

    public static KeyMapping wandCircle(){
        if (keyBindings[1] != null) {
            return keyBindings[1];
        } else {
            return null;
        }
    }

    public static KeyMapping brewCircle(){
        if (keyBindings[9] != null) {
            return keyBindings[9];
        } else {
            return null;
        }
    }

    public static KeyMapping useCurios(){
        if (keyBindings[14] != null) {
            return keyBindings[14];
        } else {
            return null;
        }
    }

}
