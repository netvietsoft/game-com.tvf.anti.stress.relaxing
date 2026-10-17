-- ============================================================================
-- NEXTAI CALM & RELAX: RELATIONAL (OLTP) & ANALYTICAL (OLAP) DATABASE SCHEMA
-- Namespace: com.nextai.technology.calmrelax (v1.0.0)
-- ============================================================================

PRAGMA foreign_keys = ON;

DROP VIEW IF EXISTS vw_olap_ad_revenue_waterfall;
DROP VIEW IF EXISTS vw_olap_category_engagement;
DROP VIEW IF EXISTS vw_olap_daily_telemetry_funnel;
DROP VIEW IF EXISTS vw_olap_iap_roas_summary;

DROP TABLE IF EXISTS nextai_telemetry_events;
DROP TABLE IF EXISTS nextai_ad_units;
DROP TABLE IF EXISTS ad_format_rules;
DROP TABLE IF EXISTS user_toy_sessions;
DROP TABLE IF EXISTS iap_transactions;
DROP TABLE IF EXISTS relaxing_toys;
DROP TABLE IF EXISTS toy_categories;
DROP TABLE IF EXISTS asset_packs;

-- 1. OLTP: Toy Sensory Categories
CREATE TABLE toy_categories (
    category_id INTEGER PRIMARY KEY,
    category_code TEXT NOT NULL UNIQUE,
    display_name_vi TEXT NOT NULL,
    display_name_en TEXT NOT NULL,
    icon_name TEXT NOT NULL,
    sort_order INTEGER NOT NULL
);

-- 2. OLTP: Dynamic Asset Packs (Replaces legacy split pack with nextai_pack_v1)
CREATE TABLE asset_packs (
    pack_name TEXT PRIMARY KEY,
    version_code INTEGER NOT NULL,
    total_toys INTEGER NOT NULL,
    bundle_size_mb REAL NOT NULL,
    cdn_base_url TEXT NOT NULL,
    status TEXT NOT NULL DEFAULT 'SYNCED_100_PERCENT'
);

-- 3. OLTP: Relaxing Toys & Mini-Games Catalog (20 Complete ASMR Toys)
CREATE TABLE relaxing_toys (
    toy_id INTEGER PRIMARY KEY,
    toy_code TEXT NOT NULL UNIQUE,
    title_vi TEXT NOT NULL,
    title_en TEXT NOT NULL,
    category_id INTEGER NOT NULL,
    asset_pack_name TEXT NOT NULL DEFAULT 'nextai_pack_v1',
    physics_mode TEXT NOT NULL,
    asmr_sound_bank TEXT NOT NULL,
    haptic_supported INTEGER NOT NULL DEFAULT 1,
    unlock_type TEXT NOT NULL,
    reward_ads_required INTEGER NOT NULL DEFAULT 0,
    is_featured INTEGER NOT NULL DEFAULT 0,
    avg_session_sec REAL NOT NULL,
    FOREIGN KEY (category_id) REFERENCES toy_categories(category_id),
    FOREIGN KEY (asset_pack_name) REFERENCES asset_packs(pack_name)
);

-- 4. OLTP: Sliding-Window Ad Format Rules (NextAI AdRules Engine)
CREATE TABLE ad_format_rules (
    ad_format TEXT PRIMARY KEY,
    enabled INTEGER NOT NULL DEFAULT 1,
    first_show_delay_sec INTEGER NOT NULL DEFAULT 0,
    limit_unit TEXT,
    limit_amount INTEGER,
    max_impressions INTEGER,
    fallback_enabled INTEGER NOT NULL DEFAULT 0,
    calm_break_warning_sec INTEGER NOT NULL DEFAULT 3
);

-- 5. OLTP: NextAI Dynamic eCPM Bid Floor Ad Units (Using Official Google Test IDs)
CREATE TABLE nextai_ad_units (
    ad_unit_id TEXT PRIMARY KEY,
    test_admob_unit_id TEXT NOT NULL,
    ad_format TEXT NOT NULL,
    tier_type TEXT NOT NULL,
    timeout_secs INTEGER NOT NULL,
    target_ecpm_usd REAL NOT NULL,
    in_holdout INTEGER NOT NULL DEFAULT 0,
    FOREIGN KEY (ad_format) REFERENCES ad_format_rules(ad_format)
);

-- 6. OLTP: Real-time Telemetry & Revenue Events
CREATE TABLE nextai_telemetry_events (
    event_id TEXT PRIMARY KEY,
    event_type TEXT NOT NULL,
    app_id TEXT NOT NULL,
    user_id TEXT NOT NULL,
    session_id TEXT NOT NULL,
    placement_tag TEXT,
    ad_format TEXT,
    cpm_floor_ad_unit_id TEXT,
    ad_source TEXT,
    is_filled INTEGER,
    unfilled_reason TEXT,
    winning_bid_value REAL,
    total_amount_usd REAL,
    currency_code TEXT DEFAULT 'USD',
    latency_millis INTEGER,
    event_time_epoch INTEGER NOT NULL
);

-- 7. OLTP: User Toy Play Sessions
CREATE TABLE user_toy_sessions (
    session_record_id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id TEXT NOT NULL,
    toy_code TEXT NOT NULL,
    duration_sec REAL NOT NULL,
    interactions_count INTEGER NOT NULL,
    calm_score INTEGER NOT NULL,
    device_gpu TEXT,
    created_at_epoch INTEGER NOT NULL,
    FOREIGN KEY (toy_code) REFERENCES relaxing_toys(toy_code)
);

-- 8. OLTP: In-App Purchases & VIP Unlocks
CREATE TABLE iap_transactions (
    order_id TEXT PRIMARY KEY,
    user_id TEXT NOT NULL,
    sku_id TEXT NOT NULL,
    price_usd REAL NOT NULL,
    currency TEXT NOT NULL DEFAULT 'USD',
    status TEXT NOT NULL DEFAULT 'VERIFIED',
    purchased_at_epoch INTEGER NOT NULL
);

-- ============================================================================
-- SEED DEMO DATA (100% COMPLETE 20 TOYS + DYNAMIC WATERFALL + TELEMETRY)
-- ============================================================================

INSERT INTO asset_packs VALUES
('nextai_pack_v1', 100, 45, 86.4, '/api/v1/asset-packs/nextai_pack_v1', 'SYNCED_100_PERCENT');

INSERT INTO toy_categories VALUES
(1, 'FIDGET', 'Đồ Chơi Bấm Xúc Giác (Tactile Fidget)', 'Tactile & Fidget Toys', 'bubble_pop', 1),
(2, 'SLICING', 'Cắt, Gọt & Nghiền ASMR (Slicing & Destruction)', 'ASMR Slicing & Crushing', 'knife_slice', 2),
(3, 'SLIME', 'Slime & Mô Phỏng Chất Lỏng (Slime & Fluid)', 'Slime & Fluid Simulation', 'slime_drop', 3),
(4, 'ZEN', 'Nhạc Cụ Thiền & Âm Thanh Tự Nhiên (Sound Zen)', 'Musical & Sound Zen', 'singing_bowl', 4),
(5, 'MINI_2P', 'Mini-Game Giải Trí Nhanh & 2 Người (Quick 2P)', 'Quick Casual & 2P Mini Games', 'gamepad_2p', 5);

INSERT INTO relaxing_toys VALUES
(1, 'popit_rainbow_3d', 'Pop It Fidget 3D Cầu Vồng', 'Rainbow Pop It Fidget 3D', 1, 'nextai_pack_v1', 'Mesh_BlendShape_Raycast', 'popit_pop.bank', 1, 'FREE', 0, 1, 145.5),
(2, 'soap_cutting_asmr', 'Cắt Xà Phòng ASMR', 'ASMR Soap Cutting 3D', 2, 'nextai_pack_v1', 'Voxel_Cube_Fracture', 'soap_slice.bank', 1, 'FREE', 0, 1, 182.0),
(3, 'super_slime_galaxy', 'Super Slime Ngân Hà', 'Galaxy Super Slime Simulator', 3, 'nextai_pack_v1', 'Fluid_RenderTexture_Shader', 'slime_stretch.bank', 1, 'FREE', 0, 1, 210.4),
(4, 'kalimba_zen_bowl', 'Đàn Kalimba & Chuông Xoay', 'Zen Kalimba & Singing Bowl', 4, 'nextai_pack_v1', 'Harmonic_Pentatonic_Synth', 'kalimba_chime.bank', 1, 'FREE', 0, 1, 195.0),
(5, 'bubble_wrap_pop', 'Bóp Màng Xốp Nổ', 'Infinite Bubble Wrap Pop', 1, 'nextai_pack_v1', 'Tactile_Grid_Collider', 'bubble_wrap_pop.bank', 1, 'FREE', 0, 0, 118.2),
(6, 'kinetic_sand_slice', 'Cắt Cát Động Lực', 'Kinetic Sand Slicing ASMR', 2, 'nextai_pack_v1', 'Procedural_Mesh_Slicer', 'sand_crunch.bank', 1, 'FREE', 0, 1, 164.8),
(7, 'zen_mech_switch', 'Công Tắc Cơ Học Thư Giãn', 'Mechanical Zen Switch', 1, 'nextai_pack_v1', 'HingeJoint_Rigidbody', 'mech_switch_click.bank', 1, 'FREE', 0, 0, 92.0),
(8, 'hydraulic_press_3d', 'Máy Ép Thủy Lực Nghiền Đồ', 'Hydraulic Press Crusher', 2, 'nextai_pack_v1', 'SoftBody_Deform_Mesh', 'hydraulic_crush.bank', 1, 'REWARDED_AD', 1, 1, 156.3),
(9, 'fidget_spinner_neon', 'Con Quay Fidget Neon', 'Neon Glow Fidget Spinner', 1, 'nextai_pack_v1', 'Angular_Velocity_Torque', 'spinner_whir.bank', 1, 'FREE', 0, 0, 104.7),
(10, 'magic_fluid_pond', 'Hồ Chất Lỏng Phản Quang', 'Magic Fluid Ripple Pond', 3, 'nextai_pack_v1', 'Navier_Stokes_2D_Shader', 'water_ripple.bank', 0, 'FREE', 0, 1, 175.6),
(11, 'bamboo_xylophone', 'Đàn Gỗ & Ống Tre Nước', 'Bamboo Xylophone & Shishi-Odoshi', 4, 'nextai_pack_v1', 'MultiTrack_Acoustic_Stream', 'bamboo_clack.bank', 1, 'REWARDED_AD', 1, 0, 205.1),
(12, 'crocodile_dentist', 'Khám Răng Cá Sấu', 'Crocodile Dentist Roulette', 5, 'nextai_pack_v1', 'Random_Index_Trigger', 'croc_snap.bank', 1, 'FREE', 0, 0, 130.0),
(13, 'simple_dimple_keychain', 'Móc Khóa Simple Dimple', 'Simple Dimple Keychain', 1, 'nextai_pack_v1', 'Dual_Membrane_Flip', 'dimple_pop.bank', 1, 'FREE', 0, 0, 88.5),
(14, 'shredder_machine_asmr', 'Máy Nghiền Tài Liệu & Đồ Vật', 'ASMR Industrial Shredder', 2, 'nextai_pack_v1', 'Strip_Mesh_Generator', 'shredder_grind.bank', 1, 'REWARDED_AD', 1, 0, 148.9),
(15, 'tic_tac_toe_wooden', 'Cờ Caro Gỗ 2 Người', 'Wooden Tic Tac Toe 2P', 5, 'nextai_pack_v1', 'Minimax_AI_Or_2P', 'wood_tap.bank', 1, 'FREE', 0, 0, 140.2),
(16, 'air_hockey_glow', 'Khúc Côn Cầu Trên Không', 'Glow Air Hockey 2P', 5, 'nextai_pack_v1', '2D_Circle_Elastic_Physics', 'puck_hit.bank', 1, 'FREE', 0, 1, 188.4),
(17, 'rain_thunder_soundboard', 'Bàn Trộn Mưa & Sấm Thiền', 'Rain & Thunder Sleep Mixer', 4, 'nextai_pack_v1', 'Ambient_4Track_Loop_Mixer', 'rain_thunder_loop.bank', 0, 'FREE', 0, 0, 320.0),
(18, 'bean_squeeze_toy', 'Bóp Hạt Đậu Edamame', 'Edamame Bean Squeeze Toy', 1, 'nextai_pack_v1', 'SpringJoint_Extrusion', 'bean_pop.bank', 1, 'FREE', 0, 0, 76.4),
(19, 'glass_bulb_smash', 'Đập Bóng Đèn Thủy Tinh', 'Glass Bulb Smash ASMR', 2, 'nextai_pack_v1', 'PreFractured_Voronoi_Cells', 'glass_shatter.bank', 1, 'REWARDED_AD', 1, 0, 122.7),
(20, 'claw_machine_plush', 'Máy Gắp Thú Bông 3D', '3D Plush Claw Machine', 5, 'nextai_pack_v1', 'ArticulationBody_Claw', 'claw_servo.bank', 1, 'VIP_OR_AD', 2, 1, 198.5),
(21, 'dalgona_cookie_carve', 'Tách Kẹo Đường Dalgona', 'Dalgona Candy Honeycomb Carve', 2, 'nextai_pack_v1', 'Contour_Fracture_Needle', 'dalgona_crack.bank', 1, 'FREE', 0, 1, 178.0),
(22, 'wood_bark_peeler', 'Bào Vỏ Gỗ Tròn ASMR', 'ASMR Wood Turning & Bark Peeler', 2, 'nextai_pack_v1', 'Cylindrical_Lathe_Shaving', 'wood_scrape.bank', 1, 'FREE', 0, 1, 165.4),
(23, 'watermelon_sword_slice', 'Chém Dưa Hấu & Hoa Quả', 'Watermelon & Fruit Katana Slice', 2, 'nextai_pack_v1', 'Ballistic_Arc_Blade_Cut', 'fruit_slash.bank', 1, 'FREE', 0, 1, 152.0),
(24, 'knife_hit_wood_target', 'Phóng Dao Gỗ', 'Spinning Wood Log Knife Hit', 5, 'nextai_pack_v1', 'Angular_Target_Pin_Collision', 'knife_thud.bank', 1, 'FREE', 0, 1, 144.6),
(25, 'mini_piano_keyboard', 'Đàn Piano Mini Đa Sắc', 'Rainbow Mini Piano Synthesizer', 4, 'nextai_pack_v1', 'Polyphonic_Envelope_Synth', 'piano_chord.bank', 1, 'FREE', 0, 1, 208.0),
(26, 'mr_bullet_ricochet', 'Đạn Phản Xạ Siêu Anh Hùng', 'Laser Ricochet Target Puzzle', 5, 'nextai_pack_v1', 'Ray_Reflection_Bounce_2D', 'laser_ricochet.bank', 1, 'FREE', 0, 0, 138.5),
(27, 'block_puzzle_jewel', 'Xếp Gạch Khối Màu', 'Color Block Jewel Board', 5, 'nextai_pack_v1', 'Grid_Tetromino_Clear_8x8', 'block_snap.bank', 1, 'FREE', 0, 0, 192.0),
(28, 'draw_save_stickman', 'Vẽ Đường Cứu Người', 'Draw Line Shield Stickman', 5, 'nextai_pack_v1', 'Ink_Barrier_Particle_Shield', 'pencil_sketch.bank', 1, 'FREE', 0, 0, 134.0),
(29, 'ice_cream_swirl_diy', 'Làm Kem Xoắn Cầu Vồng', 'DIY Soft Serve Ice Cream Swirl', 3, 'nextai_pack_v1', 'Helical_Ribbon_Extrusion', 'cream_swirl.bank', 1, 'FREE', 0, 1, 162.5),
(30, 'one_line_glow_puzzle', 'Nối Ô Một Nét Phát Sáng', 'Eulerian One-Stroke Glow Graph', 4, 'nextai_pack_v1', 'Graph_Edge_Traversal_Check', 'glow_node.bank', 1, 'FREE', 0, 0, 149.0),
(31, 'cup_pong_trickshot', 'Ném Bóng Bàn Vào Cốc', 'Cup Pong Parabola Trickshot', 5, 'nextai_pack_v1', 'Parabolic_Projectile_Cup_Rim', 'pingpong_bounce.bank', 1, 'FREE', 0, 0, 128.4),
(32, 'merge_2048_cubes', 'Ghép Số 2048 Phát Sáng', 'Neon 2048 Number Cube Merge', 5, 'nextai_pack_v1', 'Matrix_Slide_PowerOfTwo_Merge', 'cube_merge.bank', 1, 'FREE', 0, 1, 215.0),
(33, 'newtons_cradle_balls', 'Con Lắc Newton 5 Bi Thép', 'Newton Cradle Momentum Pendulum', 4, 'nextai_pack_v1', 'Conservation_Momentum_Chain', 'steel_clack.bank', 1, 'FREE', 0, 1, 142.0),
(34, 'carrot_veggie_chop', 'Thái Cà Rốt & Rau Củ ASMR', 'Rapid Veggie Cleaver Chopping', 2, 'nextai_pack_v1', 'Conveyor_CrossSection_Slice', 'veggie_chop.bank', 1, 'FREE', 0, 0, 136.8),
(35, 'draw_one_part_puzzle', 'Vẽ Thêm Một Phần DOP', 'Draw One Part Missing Shape', 4, 'nextai_pack_v1', 'Waypoint_Contour_Recognition', 'magic_chime.bank', 1, 'FREE', 0, 0, 141.2),
(36, 'broken_screen_crack', 'Đập Nứt Màn Hình Điện Thoại', 'Realistic Screen Crack & Lightning', 2, 'nextai_pack_v1', 'Radial_Spiderweb_Glass_Crack', 'screen_zap.bank', 1, 'FREE', 0, 1, 119.5),
(37, 'bowling_3d_strike', 'Ném Bóng Bowling 3D', '10-Pin Bowling Alley Strike', 5, 'nextai_pack_v1', 'RigidPin_Cascade_Knockdown', 'bowling_strike.bank', 1, 'FREE', 0, 0, 158.0),
(38, 'sequin_heart_flip', 'Vuốt Kim Sa Trái Tim Cầu Vồng', 'Reversible Sequin Heart Pillow', 1, 'nextai_pack_v1', 'Directional_Scale_Matrix_Flip', 'sequin_shimmer.bank', 1, 'FREE', 0, 1, 168.0),
(39, 'money_gun_shooter', 'Súng Bắn Tiền Đô La', 'Rapid Fire Cash Money Rain Gun', 1, 'nextai_pack_v1', 'Aerodynamic_Bill_Flutter_Emitter', 'cash_flutter.bank', 1, 'REWARDED_AD', 1, 1, 126.0),
(40, 'water_sort_tubes', 'Rót Nước Phân Màu Ống Nghiệm', 'Color Water Sort Test Tubes', 3, 'nextai_pack_v1', 'LIFO_Liquid_Column_Transfer', 'water_pour.bank', 1, 'FREE', 0, 1, 224.0),
(41, 'chalkboard_neon_draw', 'Vẽ Phấn Phát Sáng Bảng Đen', 'ASMR Dusty Chalkboard & Sponge', 4, 'nextai_pack_v1', 'Granular_Chalk_Stroke_Eraser', 'chalk_stroke.bank', 1, 'FREE', 0, 0, 172.0),
(42, 'billiards_8ball_pool', 'Bi-a Lỗ 8 Bóng Snooker', '8-Ball Pool Table Physics', 5, 'nextai_pack_v1', 'MultiBall_Cue_Pocket_Physics', 'billiard_clack.bank', 1, 'FREE', 0, 1, 196.0),
(43, 'pottery_clay_wheel', 'Chuốt Gốm & Tô Màu Bình Hoa', '3D Ceramic Pottery Wheel Sculpt', 3, 'nextai_pack_v1', 'Symmetric_Radial_Profile_Lathe', 'clay_spin.bank', 1, 'REWARDED_AD', 1, 1, 189.0),
(44, 'dunk_basketball_shot', 'Ném Bóng Rổ Lửa Dunk', 'Flaming Basketball Swish Hoop', 5, 'nextai_pack_v1', 'Slingshot_Rim_Backboard_Physics', 'net_swish.bank', 1, 'FREE', 0, 0, 154.0),
(45, 'time_bomb_defuse', 'Gỡ Bom Hẹn Giờ & Bàn Phím Cơ', 'Wire Cut Time Bomb & Mech Keys', 1, 'nextai_pack_v1', 'Logic_Wire_Circuit_Countdown', 'bomb_tick.bank', 1, 'FREE', 0, 1, 146.5);

INSERT INTO ad_format_rules VALUES
('INTERSTITIAL', 1, 30, 'SECOND', 45, 1, 1, 3),
('REWARDED', 1, 0, 'HOUR', 1, 99, 1, 0),
('BANNER', 1, 0, 'SECOND', 15, 1, 0, 0),
('APP_OPEN', 1, 10, 'MINUTE', 5, 1, 0, 0),
('MREC', 1, 0, 'SECOND', 30, 1, 0, 0),
('IN_GAME_3D_BILLBOARD', 1, 5, 'SECOND', 60, 2, 0, 0);

INSERT INTO nextai_ad_units VALUES
('nextai_floor_inter_high', 'ca-app-pub-3940256099942544/1033173712', 'INTERSTITIAL', 'NEXTAI_DYNAMIC_HIGH', 35000, 18.50, 0),
('nextai_floor_inter_med', 'ca-app-pub-3940256099942544/1033173712', 'INTERSTITIAL', 'NEXTAI_DYNAMIC_MEDIUM', 35000, 11.20, 0),
('nextai_floor_inter_primary', 'ca-app-pub-3940256099942544/1033173712', 'INTERSTITIAL', 'FALLBACK_PRIMARY', 10000, 6.80, 0),
('nextai_floor_inter_backfill', 'ca-app-pub-3940256099942544/1033173712', 'INTERSTITIAL', 'FALLBACK_BACKFILL', 10000, 2.40, 0),
('nextai_floor_reward_primary', 'ca-app-pub-3940256099942544/5224354917', 'REWARDED', 'FALLBACK_PRIMARY', 10000, 22.00, 0),
('nextai_floor_reward_backfill', 'ca-app-pub-3940256099942544/5224354917', 'REWARDED', 'FALLBACK_BACKFILL', 10000, 9.50, 0),
('nextai_floor_banner_default', 'ca-app-pub-3940256099942544/6300978111', 'BANNER', 'FALLBACK_PRIMARY', 10000, 0.85, 0),
('nextai_3d_billboard_01', 'ca-app-pub-3940256099942544/2247696110', 'IN_GAME_3D_BILLBOARD', 'NEXTAI_NATIVE_SURFACE', 15000, 4.20, 0);

INSERT INTO nextai_telemetry_events VALUES
('evt-001', 'sdkInitializeAttempt', 'com.nextai.technology.calmrelax', 'usr-nextai-01', 'sess-101', 'startup', NULL, NULL, 'NextAiAdSdk', 1, NULL, 0.0, 0.0, 'USD', 85, 1760600010),
('evt-002', 'nextaiBidFloor', 'com.nextai.technology.calmrelax', 'usr-nextai-01', 'sess-101', 'toy_switch_popit', 'INTERSTITIAL', 'nextai_floor_inter_high', 'AdMob_Test_Bidding', 1, NULL, 18.50, 0.0185, 'USD', 310, 1760600065),
('evt-003', 'estimatedAdRevenue', 'com.nextai.technology.calmrelax', 'usr-nextai-01', 'sess-101', 'toy_switch_popit', 'INTERSTITIAL', 'nextai_floor_inter_high', 'AdMob_Test_Bidding', 1, NULL, 18.50, 0.0185, 'USD', 28, 1760600066),
('evt-004', 'nextaiBidFloor', 'com.nextai.technology.calmrelax', 'usr-nextai-01', 'sess-101', 'toy_switch_soap', 'INTERSTITIAL', 'nextai_floor_inter_high', 'NextAi_Exchange', 0, 'NO_FILL_HIGH_FLOOR', 0.0, 0.0, 'USD', 620, 1760600140),
('evt-005', 'nextaiBidFloor', 'com.nextai.technology.calmrelax', 'usr-nextai-01', 'sess-101', 'toy_switch_soap', 'INTERSTITIAL', 'nextai_floor_inter_med', 'AdMob_Test_Mediation', 1, NULL, 11.20, 0.0112, 'USD', 410, 1760600142),
('evt-006', 'estimatedAdRevenue', 'com.nextai.technology.calmrelax', 'usr-nextai-01', 'sess-101', 'unlock_hydraulic_press', 'REWARDED', 'nextai_floor_reward_primary', 'AdMob_Test_Rewarded', 1, NULL, 22.00, 0.0220, 'USD', 490, 1760600220),
('evt-007', 'estimatedAdRevenue', 'com.nextai.technology.calmrelax', 'usr-nextai-01', 'sess-101', 'in_game_table_banner', 'IN_GAME_3D_BILLBOARD', 'nextai_3d_billboard_01', 'NextAi_3D_Surface', 1, NULL, 4.20, 0.0042, 'USD', 150, 1760600280);

INSERT INTO user_toy_sessions (user_id, toy_code, duration_sec, interactions_count, calm_score, device_gpu, created_at_epoch) VALUES
('usr-nextai-01', 'popit_rainbow_3d', 165.0, 144, 96, 'Mali-G72 MP3', 1760600100),
('usr-nextai-01', 'soap_cutting_asmr', 190.5, 280, 94, 'Mali-G72 MP3', 1760600300),
('usr-nextai-01', 'super_slime_galaxy', 225.0, 310, 98, 'Mali-G72 MP3', 1760600550),
('usr-nextai-02', 'kalimba_zen_bowl', 210.0, 95, 99, 'Adreno (TM) 740', 1760600800),
('usr-nextai-02', 'air_hockey_glow', 195.0, 160, 92, 'Adreno (TM) 740', 1760601050);

INSERT INTO iap_transactions VALUES
('ORD-NEXTAI-2026-001', 'usr-nextai-02', 'nextai.calm.remove_ads', 2.99, 'USD', 'VERIFIED', 1760600900),
('ORD-NEXTAI-2026-002', 'usr-nextai-03', 'nextai.calm.vip_all_toys', 4.99, 'USD', 'VERIFIED', 1760601200);

-- ============================================================================
-- OLAP ANALYTICAL VIEWS
-- ============================================================================

CREATE VIEW vw_olap_ad_revenue_waterfall AS
SELECT
    u.ad_unit_id,
    u.test_admob_unit_id,
    u.ad_format,
    u.tier_type,
    u.target_ecpm_usd,
    COUNT(e.event_id) AS total_events,
    SUM(CASE WHEN e.is_filled = 1 THEN 1 ELSE 0 END) AS filled_count,
    ROUND(SUM(COALESCE(e.total_amount_usd, 0)), 4) AS total_revenue_usd,
    ROUND(AVG(e.latency_millis), 1) AS avg_latency_ms
FROM nextai_ad_units u
LEFT JOIN nextai_telemetry_events e ON u.ad_unit_id = e.cpm_floor_ad_unit_id
GROUP BY u.ad_unit_id, u.test_admob_unit_id, u.ad_format, u.tier_type, u.target_ecpm_usd
ORDER BY u.target_ecpm_usd DESC;

CREATE VIEW vw_olap_category_engagement AS
SELECT
    c.category_code,
    c.display_name_vi,
    c.display_name_en,
    COUNT(t.toy_id) AS total_toys,
    SUM(CASE WHEN t.unlock_type = 'FREE' THEN 1 ELSE 0 END) AS free_toys,
    SUM(CASE WHEN t.unlock_type != 'FREE' THEN 1 ELSE 0 END) AS ad_gated_toys,
    ROUND(AVG(t.avg_session_sec), 1) AS avg_session_duration_sec
FROM toy_categories c
JOIN relaxing_toys t ON c.category_id = t.category_id
GROUP BY c.category_code, c.display_name_vi, c.display_name_en
ORDER BY avg_session_duration_sec DESC;

CREATE VIEW vw_olap_daily_telemetry_funnel AS
SELECT
    event_type,
    COUNT(*) AS event_count,
    SUM(CASE WHEN is_filled = 1 THEN 1 ELSE 0 END) AS filled_events,
    ROUND(SUM(COALESCE(total_amount_usd, 0)), 4) AS cumulative_revenue_usd,
    ROUND(AVG(COALESCE(latency_millis, 0)), 1) AS avg_latency_ms
FROM nextai_telemetry_events
GROUP BY event_type
ORDER BY event_count DESC;

CREATE VIEW vw_olap_iap_roas_summary AS
SELECT
    sku_id,
    COUNT(order_id) AS total_orders,
    ROUND(SUM(price_usd), 2) AS gross_revenue_usd,
    status
FROM iap_transactions
GROUP BY sku_id, status;
