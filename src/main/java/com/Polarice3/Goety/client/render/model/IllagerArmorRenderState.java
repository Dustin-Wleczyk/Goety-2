package com.Polarice3.Goety.client.render.model;

import com.Polarice3.Goety.utils.ItemHelper;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.monster.illager.AbstractIllager;

public class IllagerArmorRenderState extends HumanoidRenderState {
    public AbstractIllager.IllagerArmPose armPose;
    public boolean aggressive;
    public boolean armoredHead;
    public boolean armoredChest;
    public boolean armoredLegs;
    public float swimPitch;
    public Identifier texture;

    public void extractIllager(AbstractIllager entity) {
        this.armPose = entity.getArmPose();
        this.aggressive = entity.isAggressive();
        this.armoredHead = ItemHelper.isArmor(entity.getItemBySlot(EquipmentSlot.HEAD));
        this.armoredChest = ItemHelper.isArmor(entity.getItemBySlot(EquipmentSlot.CHEST));
        this.armoredLegs = ItemHelper.isArmor(entity.getItemBySlot(EquipmentSlot.LEGS));
        this.swimPitch = entity.getXRot();
    }
}
