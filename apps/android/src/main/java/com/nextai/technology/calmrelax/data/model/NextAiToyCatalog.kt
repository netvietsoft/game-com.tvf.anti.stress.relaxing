package com.nextai.technology.calmrelax.data.model

data class ToyCategory(
    val categoryId: Int,
    val categoryCode: String,
    val displayNameVi: String,
    val displayNameEn: String,
    val iconEmoji: String,
    val sortOrder: Int
)

data class RelaxingToy(
    val toyId: Int,
    val toyCode: String,
    val titleVi: String,
    val titleEn: String,
    val categoryCode: String,
    val assetPackName: String = "nextai_pack_v1",
    val physicsMode: String,
    val asmrSoundBank: String,
    val hapticSupported: Boolean = true,
    val unlockType: String = "FREE",
    val rewardAdsRequired: Int = 0,
    val isFeatured: Boolean = false,
    val avgSessionSec: Float = 150f,
    val accentHex: Long = 0xFF6952F5
)

object NextAiToyCatalog {
    val categories: List<ToyCategory> = listOf(
        ToyCategory(0, "ALL", "Tất Cả (20)", "All Toys (20)", "✨", 0),
        ToyCategory(1, "FIDGET", "Bấm Xúc Giác", "Tactile Fidget", "🫧", 1),
        ToyCategory(2, "SLICING", "Cắt & Nghiền", "ASMR Slicing", "🔪", 2),
        ToyCategory(3, "SLIME", "Chất Lỏng & Slime", "Slime & Fluid", "💧", 3),
        ToyCategory(4, "ZEN", "Âm Thanh Thiền", "Sound Zen", "🔔", 4),
        ToyCategory(5, "MINI_2P", "2 Người & AI", "2P Mini Games", "🎮", 5)
    )

    val toys: List<RelaxingToy> = listOf(
        RelaxingToy(
            1, "popit_rainbow_3d", "Pop It Fidget 3D Cầu Vồng", "Rainbow Pop It Fidget 3D",
            "FIDGET", "nextai_pack_v1", "Mesh_BlendShape_Raycast", "nextai_popit_silicone.bank",
            true, "FREE", 0, true, 145.5f, 0xFFFF5E97
        ),
        RelaxingToy(
            2, "soap_cutting_asmr", "Cắt Xà Phòng ASMR", "ASMR Soap Cutting 3D",
            "SLICING", "nextai_pack_v1", "Voxel_Cube_Fracture", "nextai_soap_crunch.bank",
            true, "FREE", 0, true, 182.0f, 0xFF00D2B8
        ),
        RelaxingToy(
            3, "super_slime_galaxy", "Super Slime Ngân Hà", "Galaxy Super Slime Simulator",
            "SLIME", "nextai_pack_v1", "Fluid_RenderTexture_Shader", "nextai_slime_squish.bank",
            true, "FREE", 0, true, 210.4f, 0xFF9B59B6
        ),
        RelaxingToy(
            4, "kalimba_zen_bowl", "Đàn Kalimba & Chuông Xoay", "Zen Kalimba & Singing Bowl",
            "ZEN", "nextai_pack_v1", "Harmonic_Pentatonic_Synth", "nextai_zen_instruments.bank",
            true, "FREE", 0, true, 195.0f, 0xFFFFCC00
        ),
        RelaxingToy(
            5, "bubble_wrap_pop", "Bóp Màng Xốp Nổ", "Infinite Bubble Wrap Pop",
            "FIDGET", "nextai_pack_v1", "Tactile_Grid_Collider", "nextai_bubble_snap.bank",
            true, "FREE", 0, false, 118.2f, 0xFF48DBFB
        ),
        RelaxingToy(
            6, "kinetic_sand_slice", "Cắt Cát Động Lực", "Kinetic Sand Slicing ASMR",
            "SLICING", "nextai_pack_v1", "Procedural_Mesh_Slicer", "nextai_kinetic_sand.bank",
            true, "FREE", 0, true, 164.8f, 0xFFFF9F43
        ),
        RelaxingToy(
            7, "zen_mech_switch", "Công Tắc Cơ Học Thư Giãn", "Mechanical Zen Switch",
            "FIDGET", "nextai_pack_v1", "HingeJoint_Rigidbody", "nextai_switch_click.bank",
            true, "FREE", 0, false, 92.0f, 0xFF24CA62
        ),
        RelaxingToy(
            8, "hydraulic_press_3d", "Máy Ép Thủy Lực Nghiền Đồ", "Hydraulic Press Crusher",
            "SLICING", "nextai_pack_v1", "SoftBody_Deform_Mesh", "nextai_hydraulic_crush.bank",
            true, "REWARDED_AD", 1, true, 156.3f, 0xFFFF4D6D
        ),
        RelaxingToy(
            9, "fidget_spinner_neon", "Con Quay Fidget Neon", "Neon Glow Fidget Spinner",
            "FIDGET", "nextai_pack_v1", "Angular_Velocity_Torque", "nextai_spinner_whir.bank",
            true, "FREE", 0, false, 104.7f, 0xFF6952F5
        ),
        RelaxingToy(
            10, "magic_fluid_pond", "Hồ Chất Lỏng Phản Quang", "Magic Fluid Ripple Pond",
            "SLIME", "nextai_pack_v1", "Navier_Stokes_2D_Shader", "nextai_water_ripple.bank",
            false, "FREE", 0, true, 175.6f, 0xFF1DD1A1
        ),
        RelaxingToy(
            11, "bamboo_xylophone", "Đàn Gỗ & Ống Tre Nước", "Bamboo Xylophone & Shishi-Odoshi",
            "ZEN", "nextai_pack_v1", "MultiTrack_Acoustic_Stream", "nextai_bamboo_water.bank",
            true, "REWARDED_AD", 1, false, 205.1f, 0xFF24CA62
        ),
        RelaxingToy(
            12, "crocodile_dentist", "Khám Răng Cá Sấu", "Crocodile Dentist Roulette",
            "MINI_2P", "nextai_pack_v1", "Random_Index_Trigger", "nextai_croc_snap.bank",
            true, "FREE", 0, false, 130.0f, 0xFF1DD1A1
        ),
        RelaxingToy(
            13, "simple_dimple_keychain", "Móc Khóa Simple Dimple", "Simple Dimple Keychain",
            "FIDGET", "nextai_pack_v1", "Dual_Membrane_Flip", "nextai_dimple_pop.bank",
            true, "FREE", 0, false, 88.5f, 0xFFFF5E97
        ),
        RelaxingToy(
            14, "shredder_machine_asmr", "Máy Nghiền Tài Liệu & Đồ Vật", "ASMR Industrial Shredder",
            "SLICING", "nextai_pack_v1", "Strip_Mesh_Generator", "nextai_shredder_grind.bank",
            true, "REWARDED_AD", 1, false, 148.9f, 0xFFFF9F43
        ),
        RelaxingToy(
            15, "tic_tac_toe_wooden", "Cờ Caro Gỗ 2 Người", "Wooden Tic Tac Toe 2P",
            "MINI_2P", "nextai_pack_v1", "Minimax_AI_Or_2P", "nextai_wood_place.bank",
            true, "FREE", 0, false, 140.2f, 0xFFFECA57
        ),
        RelaxingToy(
            16, "air_hockey_glow", "Khúc Côn Cầu Trên Không", "Glow Air Hockey 2P",
            "MINI_2P", "nextai_pack_v1", "2D_Circle_Elastic_Physics", "nextai_puck_hit.bank",
            true, "FREE", 0, true, 188.4f, 0xFF48DBFB
        ),
        RelaxingToy(
            17, "rain_thunder_soundboard", "Bàn Trộn Mưa & Sấm Thiền", "Rain & Thunder Sleep Mixer",
            "ZEN", "nextai_pack_v1", "Ambient_4Track_Loop_Mixer", "nextai_rain_storm.bank",
            false, "FREE", 0, false, 320.0f, 0xFF6952F5
        ),
        RelaxingToy(
            18, "bean_squeeze_toy", "Bóp Hạt Đậu Edamame", "Edamame Bean Squeeze Toy",
            "FIDGET", "nextai_pack_v1", "SpringJoint_Extrusion", "nextai_bean_squeak.bank",
            true, "FREE", 0, false, 76.4f, 0xFF24CA62
        ),
        RelaxingToy(
            19, "glass_bulb_smash", "Đập Bóng Đèn Thủy Tinh", "Glass Bulb Smash ASMR",
            "SLICING", "nextai_pack_v1", "PreFractured_Voronoi_Cells", "nextai_glass_shatter.bank",
            true, "REWARDED_AD", 1, false, 122.7f, 0xFFFF4D6D
        ),
        RelaxingToy(
            20, "claw_machine_plush", "Máy Gắp Thú Bông 3D", "3D Plush Claw Machine",
            "MINI_2P", "nextai_pack_v1", "ArticulationBody_Claw", "nextai_arcade_claw.bank",
            true, "VIP_OR_AD", 2, true, 198.5f, 0xFF9B59B6
        )
    )
}
