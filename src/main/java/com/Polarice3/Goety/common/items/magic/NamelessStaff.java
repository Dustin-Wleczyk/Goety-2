package com.Polarice3.Goety.common.items.magic;

import com.Polarice3.Goety.api.items.INamelessDyeable;
import com.Polarice3.Goety.api.magic.SpellType;
import com.Polarice3.Goety.config.ItemConfig;


public class NamelessStaff extends DarkStaff implements INamelessDyeable {

    public NamelessStaff(Properties properties) {
        super(properties, ItemConfig.NamelessStaffDamage.get(), SpellType.NECROMANCY);
    }
}
