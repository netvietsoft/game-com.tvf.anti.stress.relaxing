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
    val accentHex: Long = 0xFF6952F5,
    val thumbAsset: String = "nextai_pack_v1/thumbs/thumb_${toyId.toString().padStart(2, '0')}.png",
    val wavAsset: String = "nextai_pack_v1/${asmrSoundBank.removeSuffix(".bank")}.wav",
    val iconSvgAsset: String = "nextai_pack_v1/icons/$toyCode.svg"
)

object NextAiToyCatalog {
    val categories: List<ToyCategory> = listOf(
        ToyCategory(0, "ALL", "Kệ Gỗ (45)", "Wooden Shelf (45)", "🪵", 0),
        ToyCategory(1, "FIDGET", "Bấm Xúc Giác (9)", "Tactile Fidget", "🫧", 1),
        ToyCategory(2, "SLICING", "Cắt & Nghiền (10)", "ASMR Slicing", "🔪", 2),
        ToyCategory(3, "SLIME", "Slime & DIY (5)", "Slime & DIY", "💧", 3),
        ToyCategory(4, "ZEN", "Nhạc & Vẽ Zen (8)", "Sound & Draw Zen", "🔔", 4),
        ToyCategory(5, "MINI_2P", "Arcade & 2P (13)", "Arcade & 2P", "🎮", 5)
    )

    val toys: List<RelaxingToy> = listOf(
        RelaxingToy(
            1, "popit_rainbow_3d", "Pop It Fidget 3D Cầu Vồng", "Rainbow Pop It Fidget 3D",
            "FIDGET", "nextai_pack_v1", "Mesh_BlendShape_Raycast", "popit_pop.bank",
            true, "FREE", 0, true, 145.5f, 0xFFFF5E97
        ),
        RelaxingToy(
            2, "soap_cutting_asmr", "Cắt Xà Phòng ASMR", "ASMR Soap Cutting 3D",
            "SLICING", "nextai_pack_v1", "Voxel_Cube_Fracture", "soap_slice.bank",
            true, "FREE", 0, true, 182.0f, 0xFF00D2B8
        ),
        RelaxingToy(
            3, "super_slime_galaxy", "Super Slime Ngân Hà", "Galaxy Super Slime Simulator",
            "SLIME", "nextai_pack_v1", "Fluid_RenderTexture_Shader", "slime_stretch.bank",
            true, "FREE", 0, true, 210.4f, 0xFF9B59B6
        ),
        RelaxingToy(
            4, "kalimba_zen_bowl", "Đàn Kalimba & Chuông Xoay", "Zen Kalimba & Singing Bowl",
            "ZEN", "nextai_pack_v1", "Harmonic_Pentatonic_Synth", "kalimba_chime.bank",
            true, "FREE", 0, true, 195.0f, 0xFFFFCC00
        ),
        RelaxingToy(
            5, "bubble_wrap_pop", "Bóp Màng Xốp Nổ", "Infinite Bubble Wrap Pop",
            "FIDGET", "nextai_pack_v1", "Tactile_Grid_Collider", "bubble_wrap_pop.bank",
            true, "FREE", 0, false, 118.2f, 0xFF48DBFB
        ),
        RelaxingToy(
            6, "kinetic_sand_slice", "Cắt Cát Động Lực", "Kinetic Sand Slicing ASMR",
            "SLICING", "nextai_pack_v1", "Procedural_Mesh_Slicer", "sand_crunch.bank",
            true, "FREE", 0, true, 164.8f, 0xFFFF9F43
        ),
        RelaxingToy(
            7, "zen_mech_switch", "Công Tắc Cơ Học Thư Giãn", "Mechanical Zen Switch",
            "FIDGET", "nextai_pack_v1", "HingeJoint_Rigidbody", "mech_switch_click.bank",
            true, "FREE", 0, false, 92.0f, 0xFF24CA62
        ),
        RelaxingToy(
            8, "hydraulic_press_3d", "Máy Ép Thủy Lực Nghiền Đồ", "Hydraulic Press Crusher",
            "SLICING", "nextai_pack_v1", "SoftBody_Deform_Mesh", "hydraulic_crush.bank",
            true, "REWARDED_AD", 1, true, 156.3f, 0xFFFF4D6D
        ),
        RelaxingToy(
            9, "fidget_spinner_neon", "Con Quay Fidget Neon", "Neon Glow Fidget Spinner",
            "FIDGET", "nextai_pack_v1", "Angular_Velocity_Torque", "spinner_whir.bank",
            true, "FREE", 0, false, 104.7f, 0xFF6952F5
        ),
        RelaxingToy(
            10, "magic_fluid_pond", "Hồ Chất Lỏng Phản Quang", "Magic Fluid Ripple Pond",
            "SLIME", "nextai_pack_v1", "Navier_Stokes_2D_Shader", "water_ripple.bank",
            false, "FREE", 0, true, 175.6f, 0xFF1DD1A1
        ),
        RelaxingToy(
            11, "bamboo_xylophone", "Đàn Gỗ & Ống Tre Nước", "Bamboo Xylophone & Shishi-Odoshi",
            "ZEN", "nextai_pack_v1", "MultiTrack_Acoustic_Stream", "bamboo_clack.bank",
            true, "REWARDED_AD", 1, false, 205.1f, 0xFF24CA62
        ),
        RelaxingToy(
            12, "crocodile_dentist", "Khám Răng Cá Sấu", "Crocodile Dentist Roulette",
            "MINI_2P", "nextai_pack_v1", "Random_Index_Trigger", "croc_snap.bank",
            true, "FREE", 0, false, 130.0f, 0xFF1DD1A1
        ),
        RelaxingToy(
            13, "simple_dimple_keychain", "Móc Khóa Simple Dimple", "Simple Dimple Keychain",
            "FIDGET", "nextai_pack_v1", "Dual_Membrane_Flip", "dimple_pop.bank",
            true, "FREE", 0, false, 88.5f, 0xFFFF5E97
        ),
        RelaxingToy(
            14, "shredder_machine_asmr", "Máy Nghiền Tài Liệu & Đồ Vật", "ASMR Industrial Shredder",
            "SLICING", "nextai_pack_v1", "Strip_Mesh_Generator", "shredder_grind.bank",
            true, "REWARDED_AD", 1, false, 148.9f, 0xFFFF9F43
        ),
        RelaxingToy(
            15, "tic_tac_toe_wooden", "Cờ Caro Gỗ 2 Người", "Wooden Tic Tac Toe 2P",
            "MINI_2P", "nextai_pack_v1", "Minimax_AI_Or_2P", "wood_tap.bank",
            true, "FREE", 0, false, 140.2f, 0xFFFECA57
        ),
        RelaxingToy(
            16, "air_hockey_glow", "Khúc Côn Cầu Trên Không", "Glow Air Hockey 2P",
            "MINI_2P", "nextai_pack_v1", "2D_Circle_Elastic_Physics", "puck_hit.bank",
            true, "FREE", 0, true, 188.4f, 0xFF48DBFB
        ),
        RelaxingToy(
            17, "rain_thunder_soundboard", "Bàn Trộn Mưa & Sấm Thiền", "Rain & Thunder Sleep Mixer",
            "ZEN", "nextai_pack_v1", "Ambient_4Track_Loop_Mixer", "rain_thunder_loop.bank",
            false, "FREE", 0, false, 320.0f, 0xFF6952F5
        ),
        RelaxingToy(
            18, "bean_squeeze_toy", "Bóp Hạt Đậu Edamame", "Edamame Bean Squeeze Toy",
            "FIDGET", "nextai_pack_v1", "SpringJoint_Extrusion", "bean_pop.bank",
            true, "FREE", 0, false, 76.4f, 0xFF24CA62
        ),
        RelaxingToy(
            19, "glass_bulb_smash", "Đập Bóng Đèn Thủy Tinh", "Glass Bulb Smash ASMR",
            "SLICING", "nextai_pack_v1", "PreFractured_Voronoi_Cells", "glass_shatter.bank",
            true, "REWARDED_AD", 1, false, 122.7f, 0xFFFF4D6D
        ),
        RelaxingToy(
            20, "claw_machine_plush", "Máy Gắp Thú Bông 3D", "3D Plush Claw Machine",
            "MINI_2P", "nextai_pack_v1", "ArticulationBody_Claw", "claw_servo.bank",
            true, "VIP_OR_AD", 2, true, 198.5f, 0xFF9B59B6
        ),
        RelaxingToy(
            21, "dalgona_cookie_carve", "Tách Kẹo Đường Dalgona", "Dalgona Candy Honeycomb Carve",
            "SLICING", "nextai_pack_v1", "Contour_Fracture_Needle", "dalgona_crack.bank",
            true, "FREE", 0, true, 178.0f, 0xFFFFB300
        ),
        RelaxingToy(
            22, "wood_bark_peeler", "Bào Vỏ Gỗ Tròn ASMR", "ASMR Wood Turning & Bark Peeler",
            "SLICING", "nextai_pack_v1", "Cylindrical_Lathe_Shaving", "wood_scrape.bank",
            true, "FREE", 0, true, 165.4f, 0xFFA1887F
        ),
        RelaxingToy(
            23, "watermelon_sword_slice", "Chém Dưa Hấu & Hoa Quả", "Watermelon & Fruit Katana Slice",
            "SLICING", "nextai_pack_v1", "Ballistic_Arc_Blade_Cut", "fruit_slash.bank",
            true, "FREE", 0, true, 152.0f, 0xFFFF5252
        ),
        RelaxingToy(
            24, "knife_hit_wood_target", "Phóng Dao Gỗ", "Spinning Wood Log Knife Hit",
            "MINI_2P", "nextai_pack_v1", "Angular_Target_Pin_Collision", "knife_thud.bank",
            true, "FREE", 0, true, 144.6f, 0xFF8D6E63
        ),
        RelaxingToy(
            25, "mini_piano_keyboard", "Đàn Piano Mini Đa Sắc", "Rainbow Mini Piano Synthesizer",
            "ZEN", "nextai_pack_v1", "Polyphonic_Envelope_Synth", "piano_chord.bank",
            true, "FREE", 0, true, 208.0f, 0xFFFF80AB
        ),
        RelaxingToy(
            26, "mr_bullet_ricochet", "Đạn Phản Xạ Siêu Anh Hùng", "Laser Ricochet Target Puzzle",
            "MINI_2P", "nextai_pack_v1", "Ray_Reflection_Bounce_2D", "laser_ricochet.bank",
            true, "FREE", 0, false, 138.5f, 0xFFFFD740
        ),
        RelaxingToy(
            27, "block_puzzle_jewel", "Xếp Gạch Khối Màu", "Color Block Jewel Board",
            "MINI_2P", "nextai_pack_v1", "Grid_Tetromino_Clear_8x8", "block_snap.bank",
            true, "FREE", 0, false, 192.0f, 0xFFE040FB
        ),
        RelaxingToy(
            28, "draw_save_stickman", "Vẽ Đường Cứu Người", "Draw Line Shield Stickman",
            "MINI_2P", "nextai_pack_v1", "Ink_Barrier_Particle_Shield", "pencil_sketch.bank",
            true, "FREE", 0, false, 134.0f, 0xFF69F0AE
        ),
        RelaxingToy(
            29, "ice_cream_swirl_diy", "Làm Kem Xoắn Cầu Vồng", "DIY Soft Serve Ice Cream Swirl",
            "SLIME", "nextai_pack_v1", "Helical_Ribbon_Extrusion", "cream_swirl.bank",
            true, "FREE", 0, true, 162.5f, 0xFFFF80AB
        ),
        RelaxingToy(
            30, "one_line_glow_puzzle", "Nối Ô Một Nét Phát Sáng", "Eulerian One-Stroke Glow Graph",
            "ZEN", "nextai_pack_v1", "Graph_Edge_Traversal_Check", "glow_node.bank",
            true, "FREE", 0, false, 149.0f, 0xFF80D8FF
        ),
        RelaxingToy(
            31, "cup_pong_trickshot", "Ném Bóng Bàn Vào Cốc", "Cup Pong Parabola Trickshot",
            "MINI_2P", "nextai_pack_v1", "Parabolic_Projectile_Cup_Rim", "pingpong_bounce.bank",
            true, "FREE", 0, false, 128.4f, 0xFFFF5252
        ),
        RelaxingToy(
            32, "merge_2048_cubes", "Ghép Số 2048 Phát Sáng", "Neon 2048 Number Cube Merge",
            "MINI_2P", "nextai_pack_v1", "Matrix_Slide_PowerOfTwo_Merge", "cube_merge.bank",
            true, "FREE", 0, true, 215.0f, 0xFFFFAB40
        ),
        RelaxingToy(
            33, "newtons_cradle_balls", "Con Lắc Newton 5 Bi Thép", "Newton Cradle Momentum Pendulum",
            "ZEN", "nextai_pack_v1", "Conservation_Momentum_Chain", "steel_clack.bank",
            true, "FREE", 0, true, 142.0f, 0xFFB0BEC5
        ),
        RelaxingToy(
            34, "carrot_veggie_chop", "Thái Cà Rốt & Rau Củ ASMR", "Rapid Veggie Cleaver Chopping",
            "SLICING", "nextai_pack_v1", "Conveyor_CrossSection_Slice", "veggie_chop.bank",
            true, "FREE", 0, false, 136.8f, 0xFFFF7043
        ),
        RelaxingToy(
            35, "draw_one_part_puzzle", "Vẽ Thêm Một Phần DOP", "Draw One Part Missing Shape",
            "ZEN", "nextai_pack_v1", "Waypoint_Contour_Recognition", "magic_chime.bank",
            true, "FREE", 0, false, 141.2f, 0xFFFFD54F
        ),
        RelaxingToy(
            36, "broken_screen_crack", "Đập Nứt Màn Hình Điện Thoại", "Realistic Screen Crack & Lightning",
            "SLICING", "nextai_pack_v1", "Radial_Spiderweb_Glass_Crack", "screen_zap.bank",
            true, "FREE", 0, true, 119.5f, 0xFF40C4FF
        ),
        RelaxingToy(
            37, "bowling_3d_strike", "Ném Bóng Bowling 3D", "10-Pin Bowling Alley Strike",
            "MINI_2P", "nextai_pack_v1", "RigidPin_Cascade_Knockdown", "bowling_strike.bank",
            true, "FREE", 0, false, 158.0f, 0xFFFF1744
        ),
        RelaxingToy(
            38, "sequin_heart_flip", "Vuốt Kim Sa Trái Tim Cầu Vồng", "Reversible Sequin Heart Pillow",
            "FIDGET", "nextai_pack_v1", "Directional_Scale_Matrix_Flip", "sequin_shimmer.bank",
            true, "FREE", 0, true, 168.0f, 0xFFFF4081
        ),
        RelaxingToy(
            39, "money_gun_shooter", "Súng Bắn Tiền Đô La", "Rapid Fire Cash Money Rain Gun",
            "FIDGET", "nextai_pack_v1", "Aerodynamic_Bill_Flutter_Emitter", "cash_flutter.bank",
            true, "REWARDED_AD", 1, true, 126.0f, 0xFF00C853
        ),
        RelaxingToy(
            40, "water_sort_tubes", "Rót Nước Phân Màu Ống Nghiệm", "Color Water Sort Test Tubes",
            "SLIME", "nextai_pack_v1", "LIFO_Liquid_Column_Transfer", "water_pour.bank",
            true, "FREE", 0, true, 224.0f, 0xFF00B0FF
        ),
        RelaxingToy(
            41, "chalkboard_neon_draw", "Vẽ Phấn Phát Sáng Bảng Đen", "ASMR Dusty Chalkboard & Sponge",
            "ZEN", "nextai_pack_v1", "Granular_Chalk_Stroke_Eraser", "chalk_stroke.bank",
            true, "FREE", 0, false, 172.0f, 0xFF26A69A
        ),
        RelaxingToy(
            42, "billiards_8ball_pool", "Bi-a Lỗ 8 Bóng Snooker", "8-Ball Pool Table Physics",
            "MINI_2P", "nextai_pack_v1", "MultiBall_Cue_Pocket_Physics", "billiard_clack.bank",
            true, "FREE", 0, true, 196.0f, 0xFF2E7D32
        ),
        RelaxingToy(
            43, "pottery_clay_wheel", "Chuốt Gốm & Tô Màu Bình Hoa", "3D Ceramic Pottery Wheel Sculpt",
            "SLIME", "nextai_pack_v1", "Symmetric_Radial_Profile_Lathe", "clay_spin.bank",
            true, "REWARDED_AD", 1, true, 189.0f, 0xFFD84315
        ),
        RelaxingToy(
            44, "dunk_basketball_shot", "Ném Bóng Rổ Lửa Dunk", "Flaming Basketball Swish Hoop",
            "MINI_2P", "nextai_pack_v1", "Slingshot_Rim_Backboard_Physics", "net_swish.bank",
            true, "FREE", 0, false, 154.0f, 0xFFFF6D00
        ),
        RelaxingToy(
            45, "time_bomb_defuse", "Gỡ Bom Hẹn Giờ & Bàn Phím Cơ", "Wire Cut Time Bomb & Mech Keys",
            "FIDGET", "nextai_pack_v1", "Logic_Wire_Circuit_Countdown", "bomb_tick.bank",
            true, "FREE", 0, true, 146.5f, 0xFFFF1744
        )
    )
}
