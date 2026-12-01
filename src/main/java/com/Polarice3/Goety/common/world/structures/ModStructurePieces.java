package com.Polarice3.Goety.common.world.structures;

import com.Polarice3.Goety.Goety;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.Locale;

public class ModStructurePieces {
    public static final DeferredRegister<StructurePieceType> STRUCTURE_PIECE = DeferredRegister.create(Registries.STRUCTURE_PIECE, Goety.MOD_ID);

    public static DeferredHolder<StructurePieceType, StructurePieceType> WRECKED_MANSION_PIECE = setTemplatePieceId(WreckedMansionPieces.MansionPiece::new, "wrecked_mansion_piece");

    private static DeferredHolder<StructurePieceType, StructurePieceType> setFullContextPieceId(StructurePieceType type, String name) {
        return STRUCTURE_PIECE.register(name.toLowerCase(Locale.ROOT), () -> type);
    }

    private static DeferredHolder<StructurePieceType, StructurePieceType> setPieceId(StructurePieceType.ContextlessType piece, String name) {
        return setFullContextPieceId(piece, name);
    }

    private static DeferredHolder<StructurePieceType, StructurePieceType> setTemplatePieceId(StructurePieceType.StructureTemplateType piece, String name) {
        return setFullContextPieceId(piece, name);
    }


}
