package com.Polarice3.Goety.utils;

import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;

public final class DummyTeam extends PlayerTeam {
    private static final Scoreboard UNREGISTERED = new Scoreboard();

    public DummyTeam() {
        super(UNREGISTERED, "goety:dummy");
        this.setSeeFriendlyInvisibles(false);
        this.setDeathMessageVisibility(Visibility.NEVER);
    }
}
