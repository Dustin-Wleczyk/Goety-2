package com.Polarice3.Goety.common.research;

import com.Polarice3.Goety.Goety;
import net.minecraft.resources.Identifier;

public class Research {
    public String id;

    public Research(String id){
        this.id = id;
    }

    public Identifier getLocation(){
        return Goety.location(this.id);
    }

    public String getId(){
        return this.id;
    }
}
