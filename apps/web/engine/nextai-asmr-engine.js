/**
 * Original Game UI & Procedural WebAudio ASMR Engine (Zero-Clutter Authentic Edition)
 * Package: com.tvf.anti.stress.relaxing.mini.games / com.nextai.technology.calmrelax
 */
(function (global) {
  'use strict';

  const NOTES_FREQ = [261.63, 293.66, 329.63, 349.23, 392.00, 440.00, 493.88, 523.25, 587.33, 659.25];

  class NextAiAsmrAudio {
    constructor() {
      this.ctx = null;
      this.enabled = true;
      this.musicEnabled = true;
      this.hapticEnabled = true;
      this.pitchScale = 1.0;
      this.masterVolume = 0.85;
      this.lastContinuousSound = 0;
    }

    init() {
      if (!this.ctx) {
        const AudioCtx = window.AudioContext || window.webkitAudioContext;
        if (AudioCtx) {
          try { this.ctx = new AudioCtx(); } catch (_) {}
        }
      }
      if (this.ctx && this.ctx.state === 'suspended') {
        this.ctx.resume().catch(() => {});
      }
    }

    vibrate(ms = 14) {
      if (!this.hapticEnabled) return;
      try {
        if (navigator && typeof navigator.vibrate === 'function') navigator.vibrate(ms);
      } catch (_) {}
    }

    randomVariation() {
      return (0.94 + Math.random() * 0.14) * this.pitchScale;
    }

    playPop(baseFreq = 260) {
      this.playPopIt(Math.max(0, Math.round((baseFreq - 175) / 16)));
    }

    playPopIt(row = 0) {
      this.vibrate(14);
      if (!this.enabled) return;
      this.init();
      if (!this.ctx) return;
      const now = this.ctx.currentTime;
      const osc = this.ctx.createOscillator();
      const gain = this.ctx.createGain();
      const base = (180 + (row % 8) * 18) * this.randomVariation();
      osc.type = 'sine';
      osc.frequency.setValueAtTime(base, now);
      osc.frequency.exponentialRampToValueAtTime(base * 2.4, now + 0.06);
      osc.frequency.exponentialRampToValueAtTime(base * 0.85, now + 0.11);
      gain.gain.setValueAtTime(0.001, now);
      gain.gain.linearRampToValueAtTime(0.32 * this.masterVolume, now + 0.01);
      gain.gain.exponentialRampToValueAtTime(0.001, now + 0.12);
      osc.connect(gain);
      gain.connect(this.ctx.destination);
      osc.start(now);
      osc.stop(now + 0.125);
    }

    playSoapTick(intensity = 1.0) {
      this.vibrate(10);
      if (!this.enabled) return;
      this.init();
      if (!this.ctx) return;
      const now = this.ctx.currentTime;
      const osc = this.ctx.createOscillator();
      const gain = this.ctx.createGain();
      osc.type = 'triangle';
      osc.frequency.setValueAtTime((780 + Math.random() * 480) * this.pitchScale, now);
      osc.frequency.exponentialRampToValueAtTime(200, now + 0.045);
      gain.gain.setValueAtTime(0.22 * intensity * this.masterVolume, now);
      gain.gain.exponentialRampToValueAtTime(0.001, now + 0.048);
      osc.connect(gain);
      gain.connect(this.ctx.destination);
      osc.start(now);
      osc.stop(now + 0.05);
    }

    playSlimeSquish() {
      const nowMs = performance.now();
      if (nowMs - this.lastContinuousSound < 55) return;
      this.lastContinuousSound = nowMs;
      this.vibrate(12);
      if (!this.enabled) return;
      this.init();
      if (!this.ctx) return;
      const now = this.ctx.currentTime;
      const osc = this.ctx.createOscillator();
      const gain = this.ctx.createGain();
      const f = (130 + Math.random() * 150) * this.randomVariation();
      osc.type = 'sine';
      osc.frequency.setValueAtTime(f, now);
      osc.frequency.exponentialRampToValueAtTime(f * 1.85, now + 0.085);
      gain.gain.setValueAtTime(0.18 * this.masterVolume, now);
      gain.gain.exponentialRampToValueAtTime(0.001, now + 0.09);
      osc.connect(gain);
      gain.connect(this.ctx.destination);
      osc.start(now);
      osc.stop(now + 0.095);
    }

    playKalimbaNote(freq = 440) {
      this.vibrate(16);
      if (!this.enabled) return;
      this.init();
      if (!this.ctx) return;
      const now = this.ctx.currentTime;
      const osc = this.ctx.createOscillator();
      const gain = this.ctx.createGain();
      osc.type = 'sine';
      osc.frequency.setValueAtTime(freq * this.pitchScale, now);
      gain.gain.setValueAtTime(0.001, now);
      gain.gain.linearRampToValueAtTime(0.30 * this.masterVolume, now + 0.008);
      gain.gain.exponentialRampToValueAtTime(0.0008, now + 0.85);
      osc.connect(gain);
      gain.connect(this.ctx.destination);
      osc.start(now);
      osc.stop(now + 0.9);
    }

    playZenBowl() {
      this.playKalimbaNote(432);
    }

    playBubbleSnap() {
      this.playPopIt(3);
    }

    playMechClick(pitchOffset = 1.0) {
      this.vibrate(18);
      if (!this.enabled) return;
      this.init();
      if (!this.ctx) return;
      const now = this.ctx.currentTime;
      const osc = this.ctx.createOscillator();
      const gain = this.ctx.createGain();
      osc.type = 'square';
      osc.frequency.setValueAtTime(1250 * pitchOffset * this.pitchScale, now);
      osc.frequency.exponentialRampToValueAtTime(280 * pitchOffset, now + 0.03);
      gain.gain.setValueAtTime(0.22 * this.masterVolume, now);
      gain.gain.exponentialRampToValueAtTime(0.001, now + 0.034);
      osc.connect(gain);
      gain.connect(this.ctx.destination);
      osc.start(now);
      osc.stop(now + 0.036);
    }

    playGlassShatter() {
      this.playSoapTick(1.2);
      this.playMechClick(1.5);
    }
  }

  class NextAiMiniGameEngine {
    constructor(canvas, audio, optionsOrCallback = {}) {
      this.canvas = canvas;
      this.ctx = canvas.getContext('2d');
      this.audio = audio || new NextAiAsmrAudio();

      if (typeof optionsOrCallback === 'function') {
        this.onStatsUpdate = optionsOrCallback;
        this.transparentStage = true;
        this.activeGameId = 'popit_rainbow_3d';
      } else {
        const opts = optionsOrCallback || {};
        this.onStatsUpdate = opts.onStatsUpdate || function () {};
        this.transparentStage = opts.transparentStage !== false;
        this.activeGameId = opts.initialGameId || 'popit_rainbow_3d';
      }

      this.pointer = { x: canvas.width * 0.5, y: canvas.height * 0.5, down: false };
      this.ripples = [];
      this.totalInteractions = 0;
      this.sessionScore = 12;
      this.level = 1;
      this.progressPct = 28;
      this.state = { wins: 12, loses: 5 };
      this.rafId = null;
      this.variantIndex = 0;

      this._bindEvents();
      this.loadGame(this.activeGameId);
      this.startLoop();
    }

    start() {
      if (!this.rafId) this.startLoop();
    }

    startLoop() {
      if (this.rafId) cancelAnimationFrame(this.rafId);
      const step = () => {
        this.updateAndRender();
        this.rafId = requestAnimationFrame(step);
      };
      this.rafId = requestAnimationFrame(step);
    }

    triggerPrimaryAction() {
      const w = this.canvas.width;
      const h = this.canvas.height;
      this.handlePointerDown(w * 0.5, h * 0.52);
      this.handlePointerUp();
    }

    selectVariant(slotIdx) {
      this.variantIndex = slotIdx;
      this.audio.playPopIt(slotIdx);
      this.incrementInteraction(1);
    }

    _bindEvents() {
      const getPos = (e) => {
        const rect = this.canvas.getBoundingClientRect();
        const touch = (e.touches && e.touches[0]) || (e.changedTouches && e.changedTouches[0]);
        const clientX = touch ? touch.clientX : e.clientX;
        const clientY = touch ? touch.clientY : e.clientY;
        const scaleX = this.canvas.width / Math.max(1, rect.width);
        const scaleY = this.canvas.height / Math.max(1, rect.height);
        return {
          x: (clientX - rect.left) * scaleX,
          y: (clientY - rect.top) * scaleY
        };
      };

      const onDown = (e) => {
        if (e.cancelable && e.type === 'touchstart') e.preventDefault();
        const pos = getPos(e);
        this.pointer.x = pos.x;
        this.pointer.y = pos.y;
        this.pointer.down = true;
        this.handlePointerDown(pos.x, pos.y);
      };

      const onMove = (e) => {
        const pos = getPos(e);
        this.pointer.x = pos.x;
        this.pointer.y = pos.y;
        if (this.pointer.down) {
          this.handlePointerMove(pos.x, pos.y);
        }
      };

      const onUp = () => {
        if (this.pointer.down) {
          this.pointer.down = false;
          this.handlePointerUp();
        }
      };

      this.canvas.addEventListener('pointerdown', onDown);
      this.canvas.addEventListener('pointermove', onMove);
      window.addEventListener('pointerup', onUp);
    }

    incrementInteraction(points = 1) {
      this.totalInteractions += 1;
      this.sessionScore += points;
      this.progressPct = (this.progressPct + 8) % 100;
      if (this.progressPct < 8) this.level += 1;
      this.onStatsUpdate({
        gameId: this.activeGameId,
        interactions: this.totalInteractions,
        score: this.sessionScore,
        level: this.level,
        progressPct: this.progressPct,
        state: this.state
      });
    }

    _normalizeCode(gameId) {
      return String(gameId || 'popit_rainbow_3d').replace(/^\d+_/, '');
    }

    loadGame(gameId) {
      this.activeGameId = this._normalizeCode(gameId);
      this.ripples = [];
    }

    handlePointerDown(x, y) {
      const w = this.canvas.width;
      const h = this.canvas.height;
      const code = this.activeGameId;

      // Subtle, transient touch feedback ring (fades out completely in ~220ms)
      this.ripples.push({ x, y, r: 10, alpha: 0.55 });
      if (this.ripples.length > 5) this.ripples.shift();

      if (['kalimba_zen_bowl', 'bamboo_xylophone', 'mini_piano_keyboard'].includes(code)) {
        const noteIdx = Math.min(NOTES_FREQ.length - 1, Math.max(0, Math.floor((x / w) * NOTES_FREQ.length)));
        this.audio.playKalimbaNote(NOTES_FREQ[noteIdx]);
      } else if (['soap_cutting_asmr', 'kinetic_sand_slice', 'shredder_machine_asmr', 'dalgona_cookie_carve', 'wood_bark_peeler', 'watermelon_sword_slice', 'carrot_veggie_chop'].includes(code)) {
        this.audio.playSoapTick(1.0);
      } else if (['super_slime_galaxy', 'magic_fluid_pond', 'water_sort_tubes', 'ice_cream_swirl_diy'].includes(code)) {
        this.audio.playSlimeSquish();
      } else if (['zen_mech_switch', 'crocodile_dentist', 'tic_tac_toe_wooden', 'billiards_8ball_pool'].includes(code)) {
        this.audio.playMechClick(1.1);
      } else {
        this.audio.playPopIt(Math.floor((y / h) * 6));
      }

      this.incrementInteraction(1);
    }

    handlePointerMove(x, y) {
      const code = this.activeGameId;
      if (['super_slime_galaxy', 'magic_fluid_pond', 'soap_cutting_asmr', 'wood_bark_peeler', 'watermelon_sword_slice', 'dalgona_cookie_carve'].includes(code)) {
        this.audio.playSlimeSquish();
      }
    }

    handlePointerUp() {}

    updateAndRender() {
      const ctx = this.ctx;
      const w = this.canvas.width;
      const h = this.canvas.height;

      ctx.clearRect(0, 0, w, h);

      for (let i = this.ripples.length - 1; i >= 0; i--) {
        const rp = this.ripples[i];
        rp.r += 4.2;
        rp.alpha -= 0.045;
        if (rp.alpha <= 0) {
          this.ripples.splice(i, 1);
          continue;
        }
        ctx.save();
        ctx.globalAlpha = Math.max(0, rp.alpha);
        ctx.strokeStyle = 'rgba(255, 248, 225, 0.85)';
        ctx.lineWidth = 3;
        ctx.beginPath();
        ctx.arc(rp.x, rp.y, rp.r, 0, Math.PI * 2);
        ctx.stroke();
        ctx.restore();
      }
    }
  }

  global.NextAiAsmrAudio = NextAiAsmrAudio;
  global.NextAiMiniGameEngine = NextAiMiniGameEngine;
})(window);
