/**
 * NextAI Tactile Physics & Procedural WebAudio ASMR Engine v2.1
 * Package: com.nextai.technology.calmrelax
 * Asset Pack: nextai_pack_v1
 * Brand Ecosystem: NextAI | nextai.technology | nextai.solution | nextai.global
 *
 * Implements:
 * 1. NextAiAsmrAudio: Real-time WebAudio procedural synthesizer for all 20 relaxing toys
 * 2. NextAiMiniGameEngine: Interactive 60-FPS HTML5 Canvas physics & 2P/Minimax AI engine for all 20 games
 */
(function (global) {
  'use strict';

  const RAINBOW_COLORS = ['#FF5E97', '#FF9F43', '#FECA57', '#1DD1A1', '#48DBFB', '#9B59B6'];
  const KALIMBA_NOTES = [
    { name: 'C4', freq: 261.63 },
    { name: 'D4', freq: 293.66 },
    { name: 'E4', freq: 329.63 },
    { name: 'G4', freq: 392.00 },
    { name: 'A4', freq: 440.00 },
    { name: 'C5', freq: 523.25 },
    { name: 'D5', freq: 587.33 },
    { name: 'E5', freq: 659.25 }
  ];
  const BAMBOO_NOTES = [
    { name: 'F4', freq: 349.23 },
    { name: 'G4', freq: 392.00 },
    { name: 'A4', freq: 440.00 },
    { name: 'C5', freq: 523.25 },
    { name: 'D5', freq: 587.33 },
    { name: 'F5', freq: 698.46 },
    { name: 'G5', freq: 783.99 },
    { name: 'A5', freq: 880.00 }
  ];

  class NextAiAsmrAudio {
    constructor() {
      this.ctx = null;
      this.enabled = true;
      this.hapticEnabled = true;
      this.pitchScale = 1.0;
      this.masterVolume = 0.85;
      this.lastContinuousSound = 0;
    }

    init() {
      if (!this.ctx) {
        const AudioCtx = window.AudioContext || window.webkitAudioContext;
        if (AudioCtx) {
          this.ctx = new AudioCtx();
        }
      }
      if (this.ctx && this.ctx.state === 'suspended') {
        this.ctx.resume().catch(() => {});
      }
    }

    vibrate(ms = 18) {
      if (!this.hapticEnabled) return;
      try {
        if (navigator && typeof navigator.vibrate === 'function') {
          navigator.vibrate(ms);
        }
      } catch (_) {}
    }

    randomVariation() {
      return (0.94 + Math.random() * 0.14) * this.pitchScale;
    }

    playPopIt(row = 0) {
      this.vibrate(18);
      if (!this.enabled) return;
      this.init();
      if (!this.ctx) return;
      const now = this.ctx.currentTime;
      const osc = this.ctx.createOscillator();
      const gain = this.ctx.createGain();
      const filter = this.ctx.createBiquadFilter();

      const base = (175 + row * 16) * this.randomVariation();
      osc.type = 'sine';
      osc.frequency.setValueAtTime(base, now);
      osc.frequency.exponentialRampToValueAtTime(base * 2.55, now + 0.065);
      osc.frequency.exponentialRampToValueAtTime(base * 0.85, now + 0.12);

      filter.type = 'lowpass';
      filter.frequency.setValueAtTime(1100, now);

      gain.gain.setValueAtTime(0.001, now);
      gain.gain.linearRampToValueAtTime(0.36 * this.masterVolume, now + 0.012);
      gain.gain.exponentialRampToValueAtTime(0.001, now + 0.125);

      osc.connect(filter);
      filter.connect(gain);
      gain.connect(this.ctx.destination);
      osc.start(now);
      osc.stop(now + 0.13);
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
      const freq = (820 + Math.random() * 520) * this.pitchScale;
      osc.frequency.setValueAtTime(freq, now);
      osc.frequency.exponentialRampToValueAtTime(210, now + 0.042);

      gain.gain.setValueAtTime(0.22 * intensity * this.masterVolume, now);
      gain.gain.exponentialRampToValueAtTime(0.001, now + 0.045);

      osc.connect(gain);
      gain.connect(this.ctx.destination);
      osc.start(now);
      osc.stop(now + 0.048);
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
      const filter = this.ctx.createBiquadFilter();
      const gain = this.ctx.createGain();

      osc.type = 'sine';
      const f = (120 + Math.random() * 160) * this.randomVariation();
      osc.frequency.setValueAtTime(f, now);
      osc.frequency.exponentialRampToValueAtTime(f * 1.9, now + 0.09);

      filter.type = 'bandpass';
      filter.frequency.setValueAtTime(550, now);
      filter.Q.setValueAtTime(4.0, now);

      gain.gain.setValueAtTime(0.16 * this.masterVolume, now);
      gain.gain.exponentialRampToValueAtTime(0.001, now + 0.095);

      osc.connect(filter);
      filter.connect(gain);
      gain.connect(this.ctx.destination);
      osc.start(now);
      osc.stop(now + 0.1);
    }

    playKalimbaNote(freq) {
      this.vibrate(22);
      if (!this.enabled) return;
      this.init();
      if (!this.ctx) return;
      const now = this.ctx.currentTime;
      const osc = this.ctx.createOscillator();
      const overtone = this.ctx.createOscillator();
      const gain = this.ctx.createGain();
      const overGain = this.ctx.createGain();

      const targetFreq = freq * this.pitchScale;
      osc.type = 'sine';
      osc.frequency.setValueAtTime(targetFreq, now);

      overtone.type = 'triangle';
      overtone.frequency.setValueAtTime(targetFreq * 3.0, now);

      gain.gain.setValueAtTime(0.001, now);
      gain.gain.linearRampToValueAtTime(0.32 * this.masterVolume, now + 0.008);
      gain.gain.exponentialRampToValueAtTime(0.0008, now + 1.45);

      overGain.gain.setValueAtTime(0.08 * this.masterVolume, now);
      overGain.gain.exponentialRampToValueAtTime(0.0005, now + 0.25);

      osc.connect(gain);
      overtone.connect(overGain);
      overGain.connect(gain);
      gain.connect(this.ctx.destination);

      osc.start(now);
      overtone.start(now);
      osc.stop(now + 1.5);
      overtone.stop(now + 0.28);
    }

    playZenBowl() {
      this.vibrate(45);
      if (!this.enabled) return;
      this.init();
      if (!this.ctx) return;
      const now = this.ctx.currentTime;
      const baseFreq = 432 * this.pitchScale;
      [1, 2.01, 2.98].forEach((mult, idx) => {
        const osc = this.ctx.createOscillator();
        const gain = this.ctx.createGain();
        osc.type = 'sine';
        osc.frequency.setValueAtTime(baseFreq * mult, now);

        const amp = (0.28 / (idx + 1)) * this.masterVolume;
        const dur = 3.2 - idx * 0.6;
        gain.gain.setValueAtTime(0.001, now);
        gain.gain.linearRampToValueAtTime(amp, now + 0.04);
        gain.gain.exponentialRampToValueAtTime(0.0005, now + dur);

        osc.connect(gain);
        gain.connect(this.ctx.destination);
        osc.start(now);
        osc.stop(now + dur + 0.05);
      });
    }

    playBubbleSnap() {
      this.vibrate(14);
      if (!this.enabled) return;
      this.init();
      if (!this.ctx) return;
      const now = this.ctx.currentTime;
      const bufferSize = Math.floor(this.ctx.sampleRate * 0.055);
      const buffer = this.ctx.createBuffer(1, bufferSize, this.ctx.sampleRate);
      const data = buffer.getChannelData(0);
      for (let i = 0; i < bufferSize; i++) {
        data[i] = (Math.random() * 2 - 1) * Math.exp(-i / (bufferSize * 0.18));
      }
      const noise = this.ctx.createBufferSource();
      noise.buffer = buffer;

      const filter = this.ctx.createBiquadFilter();
      filter.type = 'bandpass';
      filter.frequency.setValueAtTime((1600 + Math.random() * 700) * this.pitchScale, now);
      filter.Q.setValueAtTime(2.5, now);

      const gain = this.ctx.createGain();
      gain.gain.setValueAtTime(0.45 * this.masterVolume, now);
      gain.gain.exponentialRampToValueAtTime(0.005, now + 0.055);

      noise.connect(filter);
      filter.connect(gain);
      gain.connect(this.ctx.destination);
      noise.start(now);
    }

    playSandSlice() {
      const nowMs = performance.now();
      if (nowMs - this.lastContinuousSound < 45) return;
      this.lastContinuousSound = nowMs;
      this.vibrate(12);
      if (!this.enabled) return;
      this.init();
      if (!this.ctx) return;
      const now = this.ctx.currentTime;
      const bufferSize = Math.floor(this.ctx.sampleRate * 0.09);
      const buffer = this.ctx.createBuffer(1, bufferSize, this.ctx.sampleRate);
      const data = buffer.getChannelData(0);
      for (let i = 0; i < bufferSize; i++) {
        data[i] = (Math.random() * 2 - 1) * Math.sin((i / bufferSize) * Math.PI);
      }
      const src = this.ctx.createBufferSource();
      src.buffer = buffer;
      const filter = this.ctx.createBiquadFilter();
      filter.type = 'highpass';
      filter.frequency.setValueAtTime(1900 * this.pitchScale, now);

      const gain = this.ctx.createGain();
      gain.gain.setValueAtTime(0.18 * this.masterVolume, now);
      gain.gain.exponentialRampToValueAtTime(0.002, now + 0.09);

      src.connect(filter);
      filter.connect(gain);
      gain.connect(this.ctx.destination);
      src.start(now);
    }

    playMechClick(pitchOffset = 1.0) {
      this.vibrate(25);
      if (!this.enabled) return;
      this.init();
      if (!this.ctx) return;
      const now = this.ctx.currentTime;
      const osc = this.ctx.createOscillator();
      const gain = this.ctx.createGain();
      osc.type = 'square';
      osc.frequency.setValueAtTime(1400 * pitchOffset * this.pitchScale, now);
      osc.frequency.exponentialRampToValueAtTime(320 * pitchOffset, now + 0.028);

      gain.gain.setValueAtTime(0.26 * this.masterVolume, now);
      gain.gain.exponentialRampToValueAtTime(0.001, now + 0.032);

      osc.connect(gain);
      gain.connect(this.ctx.destination);
      osc.start(now);
      osc.stop(now + 0.035);
    }

    playHydraulicCrush() {
      this.vibrate(50);
      if (!this.enabled) return;
      this.init();
      if (!this.ctx) return;
      const now = this.ctx.currentTime;
      const osc = this.ctx.createOscillator();
      const gain = this.ctx.createGain();
      osc.type = 'sawtooth';
      osc.frequency.setValueAtTime(140 * this.pitchScale, now);
      osc.frequency.exponentialRampToValueAtTime(38, now + 0.35);

      gain.gain.setValueAtTime(0.42 * this.masterVolume, now);
      gain.gain.exponentialRampToValueAtTime(0.001, now + 0.36);

      osc.connect(gain);
      gain.connect(this.ctx.destination);
      osc.start(now);
      osc.stop(now + 0.38);
      this.playBubbleSnap();
    }

    playSpinnerWhirr(rpm = 1000) {
      const nowMs = performance.now();
      if (nowMs - this.lastContinuousSound < 85) return;
      this.lastContinuousSound = nowMs;
      if (!this.enabled) return;
      this.init();
      if (!this.ctx) return;
      const now = this.ctx.currentTime;
      const osc = this.ctx.createOscillator();
      const gain = this.ctx.createGain();
      osc.type = 'sine';
      const freq = Math.min(720, 95 + (rpm / 10)) * this.pitchScale;
      osc.frequency.setValueAtTime(freq, now);
      gain.gain.setValueAtTime(Math.min(0.14, (rpm / 18000)) * this.masterVolume, now);
      gain.gain.exponentialRampToValueAtTime(0.001, now + 0.08);
      osc.connect(gain);
      gain.connect(this.ctx.destination);
      osc.start(now);
      osc.stop(now + 0.085);
    }

    playWaterDrop() {
      const nowMs = performance.now();
      if (nowMs - this.lastContinuousSound < 70) return;
      this.lastContinuousSound = nowMs;
      this.vibrate(10);
      if (!this.enabled) return;
      this.init();
      if (!this.ctx) return;
      const now = this.ctx.currentTime;
      const osc = this.ctx.createOscillator();
      const gain = this.ctx.createGain();
      const base = (380 + Math.random() * 340) * this.pitchScale;
      osc.type = 'sine';
      osc.frequency.setValueAtTime(base, now);
      osc.frequency.exponentialRampToValueAtTime(base * 1.65, now + 0.09);

      gain.gain.setValueAtTime(0.18 * this.masterVolume, now);
      gain.gain.exponentialRampToValueAtTime(0.001, now + 0.14);
      osc.connect(gain);
      gain.connect(this.ctx.destination);
      osc.start(now);
      osc.stop(now + 0.15);
    }

    playBambooNote(freq) {
      this.vibrate(20);
      if (!this.enabled) return;
      this.init();
      if (!this.ctx) return;
      const now = this.ctx.currentTime;
      const osc = this.ctx.createOscillator();
      const filter = this.ctx.createBiquadFilter();
      const gain = this.ctx.createGain();

      osc.type = 'triangle';
      osc.frequency.setValueAtTime(freq * this.pitchScale, now);

      filter.type = 'bandpass';
      filter.frequency.setValueAtTime(freq * 1.4, now);
      filter.Q.setValueAtTime(3.2, now);

      gain.gain.setValueAtTime(0.38 * this.masterVolume, now);
      gain.gain.exponentialRampToValueAtTime(0.001, now + 0.42);

      osc.connect(filter);
      filter.connect(gain);
      gain.connect(this.ctx.destination);
      osc.start(now);
      osc.stop(now + 0.44);
    }

    playDeepDimplePop() {
      this.vibrate(28);
      if (!this.enabled) return;
      this.init();
      if (!this.ctx) return;
      const now = this.ctx.currentTime;
      const osc = this.ctx.createOscillator();
      const gain = this.ctx.createGain();
      osc.type = 'sine';
      osc.frequency.setValueAtTime(115 * this.randomVariation(), now);
      osc.frequency.exponentialRampToValueAtTime(290 * this.pitchScale, now + 0.055);
      osc.frequency.exponentialRampToValueAtTime(75, now + 0.14);

      gain.gain.setValueAtTime(0.45 * this.masterVolume, now);
      gain.gain.exponentialRampToValueAtTime(0.001, now + 0.15);
      osc.connect(gain);
      gain.connect(this.ctx.destination);
      osc.start(now);
      osc.stop(now + 0.16);
    }

    playGlassShatter() {
      this.vibrate(35);
      if (!this.enabled) return;
      this.init();
      if (!this.ctx) return;
      const now = this.ctx.currentTime;
      this.playBubbleSnap();
      for (let i = 0; i < 5; i++) {
        const osc = this.ctx.createOscillator();
        const gain = this.ctx.createGain();
        osc.type = 'sine';
        const f = (1800 + Math.random() * 2400) * this.pitchScale;
        const delay = i * 0.025;
        osc.frequency.setValueAtTime(f, now + delay);
        osc.frequency.exponentialRampToValueAtTime(f * 0.7, now + delay + 0.09);

        gain.gain.setValueAtTime(0.16 * this.masterVolume, now + delay);
        gain.gain.exponentialRampToValueAtTime(0.001, now + delay + 0.1);
        osc.connect(gain);
        gain.connect(this.ctx.destination);
        osc.start(now + delay);
        osc.stop(now + delay + 0.11);
      }
    }

    playBeanBoing() {
      this.vibrate(18);
      if (!this.enabled) return;
      this.init();
      if (!this.ctx) return;
      const now = this.ctx.currentTime;
      const osc = this.ctx.createOscillator();
      const gain = this.ctx.createGain();
      osc.type = 'sine';
      osc.frequency.setValueAtTime(240 * this.pitchScale, now);
      osc.frequency.exponentialRampToValueAtTime(640 * this.pitchScale, now + 0.11);
      osc.frequency.exponentialRampToValueAtTime(380 * this.pitchScale, now + 0.19);

      gain.gain.setValueAtTime(0.32 * this.masterVolume, now);
      gain.gain.exponentialRampToValueAtTime(0.001, now + 0.2);
      osc.connect(gain);
      gain.connect(this.ctx.destination);
      osc.start(now);
      osc.stop(now + 0.21);
    }

    playThunderClap() {
      this.vibrate(60);
      if (!this.enabled) return;
      this.init();
      if (!this.ctx) return;
      const now = this.ctx.currentTime;
      const bufferSize = Math.floor(this.ctx.sampleRate * 1.1);
      const buffer = this.ctx.createBuffer(1, bufferSize, this.ctx.sampleRate);
      const data = buffer.getChannelData(0);
      for (let i = 0; i < bufferSize; i++) {
        data[i] = (Math.random() * 2 - 1) * Math.exp(-i / (bufferSize * 0.35));
      }
      const noise = this.ctx.createBufferSource();
      noise.buffer = buffer;

      const filter = this.ctx.createBiquadFilter();
      filter.type = 'lowpass';
      filter.frequency.setValueAtTime(260 * this.pitchScale, now);

      const gain = this.ctx.createGain();
      gain.gain.setValueAtTime(0.55 * this.masterVolume, now);
      gain.gain.exponentialRampToValueAtTime(0.002, now + 1.05);

      noise.connect(filter);
      filter.connect(gain);
      gain.connect(this.ctx.destination);
      noise.start(now);
    }
  }

  class NextAiMiniGameEngine {
    constructor(canvas, audio, options = {}) {
      this.canvas = canvas;
      this.ctx = canvas.getContext('2d');
      this.audio = audio || new NextAiAsmrAudio();
      this.onStatsUpdate = options.onStatsUpdate || function () {};
      this.activeGameId = options.initialGameId || 'popit_rainbow_3d';
      this.pointer = { x: 0, y: 0, down: false, prevX: 0, prevY: 0 };
      this.particles = [];
      this.totalInteractions = 0;
      this.sessionScore = 0;
      this.state = {};
      this.rafId = null;
      this.frameCount = 0;

      this._bindEvents();
      this.loadGame(this.activeGameId);
      this.startLoop();
    }

    _bindEvents() {
      const getPos = (e) => {
        const rect = this.canvas.getBoundingClientRect();
        const clientX = e.touches && e.touches.length ? e.touches[0].clientX : e.clientX;
        const clientY = e.touches && e.touches.length ? e.touches[0].clientY : e.clientY;
        const scaleX = this.canvas.width / (rect.width || 1);
        const scaleY = this.canvas.height / (rect.height || 1);
        return {
          x: (clientX - rect.left) * scaleX,
          y: (clientY - rect.top) * scaleY
        };
      };

      const onDown = (e) => {
        if (e.cancelable) e.preventDefault();
        const pos = getPos(e);
        this.pointer.prevX = pos.x;
        this.pointer.prevY = pos.y;
        this.pointer.x = pos.x;
        this.pointer.y = pos.y;
        this.pointer.down = true;
        this.handlePointerDown(pos.x, pos.y);
      };

      const onMove = (e) => {
        const pos = getPos(e);
        this.pointer.prevX = this.pointer.x;
        this.pointer.prevY = this.pointer.y;
        this.pointer.x = pos.x;
        this.pointer.y = pos.y;
        this.handlePointerMove(pos.x, pos.y, this.pointer.down);
      };

      const onUp = () => {
        this.pointer.down = false;
        this.handlePointerUp();
      };

      this.canvas.addEventListener('mousedown', onDown);
      this.canvas.addEventListener('mousemove', onMove);
      window.addEventListener('mouseup', onUp);

      this.canvas.addEventListener('touchstart', onDown, { passive: false });
      this.canvas.addEventListener('touchmove', onMove, { passive: false });
      window.addEventListener('touchend', onUp);
    }

    spawnParticles(x, y, color, count = 10, speed = 4) {
      for (let i = 0; i < count; i++) {
        const angle = Math.random() * Math.PI * 2;
        const spd = 0.8 + Math.random() * speed;
        this.particles.push({
          x,
          y,
          vx: Math.cos(angle) * spd,
          vy: Math.sin(angle) * spd - 1.2,
          radius: 2.5 + Math.random() * 4,
          color,
          alpha: 1.0,
          decay: 0.02 + Math.random() * 0.025
        });
      }
    }

    incrementInteraction(points = 1) {
      this.totalInteractions += 1;
      this.sessionScore += points;
      this.onStatsUpdate({
        gameId: this.activeGameId,
        interactions: this.totalInteractions,
        score: this.sessionScore,
        state: this.state
      });
    }

    loadGame(gameId) {
      this.activeGameId = gameId;
      this.particles = [];
      const w = this.canvas.width;
      const h = this.canvas.height;

      switch (gameId) {
        case 'popit_rainbow_3d':
        case '01_popit_rainbow_3d': {
          this.activeGameId = 'popit_rainbow_3d';
          const bubbles = [];
          const cols = 6, rows = 6;
          const startX = w * 0.18, endX = w * 0.82;
          const startY = h * 0.16, endY = h * 0.84;
          const stepX = (endX - startX) / (cols - 1);
          const stepY = (endY - startY) / (rows - 1);
          for (let r = 0; r < rows; r++) {
            for (let c = 0; c < cols; c++) {
              bubbles.push({
                r, c,
                x: startX + c * stepX,
                y: startY + r * stepY,
                radius: Math.min(stepX, stepY) * 0.37,
                color: RAINBOW_COLORS[r % RAINBOW_COLORS.length],
                popped: false,
                anim: 0
              });
            }
          }
          this.state = { bubbles, flipAnim: 0, boardSide: 1 };
          break;
        }

        case 'soap_cutting_asmr':
        case '02_soap_cutting_asmr': {
          this.activeGameId = 'soap_cutting_asmr';
          const cubes = [];
          const palette = ['#00D2B8', '#FF5E97', '#FECA57', '#48DBFB', '#9B59B6'];
          const color = palette[Math.floor(Math.random() * palette.length)];
          const cols = 10, rows = 12;
          const cubeW = 24, cubeH = 20;
          const baseX = (w - cols * cubeW) / 2;
          const baseY = (h - rows * cubeH) / 2 - 10;
          for (let r = 0; r < rows; r++) {
            for (let c = 0; c < cols; c++) {
              cubes.push({
                x: baseX + c * cubeW,
                y: baseY + r * cubeH,
                w: cubeW - 2,
                h: cubeH - 2,
                color,
                sliced: false,
                vx: 0,
                vy: 0,
                rot: 0,
                vrot: 0
              });
            }
          }
          this.state = { cubes, knifeY: baseY + rows * cubeH + 18, color };
          break;
        }

        case 'super_slime_galaxy':
        case '03_super_slime_galaxy': {
          this.activeGameId = 'super_slime_galaxy';
          const nodes = [];
          const cols = 13, rows = 9;
          for (let r = 0; r < rows; r++) {
            for (let c = 0; c < cols; c++) {
              const ox = (w * 0.12) + (c / (cols - 1)) * (w * 0.76);
              const oy = (h * 0.14) + (r / (rows - 1)) * (h * 0.72);
              nodes.push({ ox, oy, x: ox, y: oy, vx: 0, vy: 0 });
            }
          }
          const stars = Array.from({ length: 45 }, () => ({
            x: w * 0.12 + Math.random() * w * 0.76,
            y: h * 0.14 + Math.random() * h * 0.72,
            size: 1.5 + Math.random() * 3,
            phase: Math.random() * Math.PI * 2
          }));
          this.state = { nodes, cols, rows, stars, hueShift: 0 };
          break;
        }

        case 'kalimba_zen_bowl':
        case '04_kalimba_zen_bowl': {
          this.activeGameId = 'kalimba_zen_bowl';
          const tines = KALIMBA_NOTES.map((n, i) => {
            const distFromCenter = Math.abs(i - 3.5);
            const len = 165 - distFromCenter * 18;
            return {
              index: i,
              name: n.name,
              freq: n.freq,
              x: w * 0.14 + i * ((w * 0.72) / 7),
              y: 35,
              width: 34,
              length: len,
              vib: 0,
              color: RAINBOW_COLORS[i % RAINBOW_COLORS.length]
            };
          });
          this.state = {
            tines,
            bowl: { x: w * 0.5, y: h * 0.74, r: 64, aura: 0, rings: [] }
          };
          break;
        }

        case 'bubble_wrap_pop':
        case '05_bubble_wrap_pop': {
          this.activeGameId = 'bubble_wrap_pop';
          const cells = [];
          const cols = 7, rows = 6;
          const startX = w * 0.14, endX = w * 0.86;
          const startY = h * 0.16, endY = h * 0.84;
          const sx = (endX - startX) / (cols - 1);
          const sy = (endY - startY) / (rows - 1);
          for (let r = 0; r < rows; r++) {
            for (let c = 0; c < cols; c++) {
              cells.push({
                x: startX + c * sx + (r % 2 === 1 ? sx * 0.18 : -sx * 0.18),
                y: startY + r * sy,
                r: Math.min(sx, sy) * 0.36,
                popped: false
              });
            }
          }
          this.state = { cells };
          break;
        }

        case 'kinetic_sand_slice':
        case '06_kinetic_sand_slice': {
          this.activeGameId = 'kinetic_sand_slice';
          const layers = [];
          const totalLayers = 14;
          const topY = h * 0.16;
          const layerH = (h * 0.68) / totalLayers;
          for (let i = 0; i < totalLayers; i++) {
            layers.push({
              index: i,
              y: topY + i * layerH,
              h: layerH - 2,
              w: 240,
              color: RAINBOW_COLORS[i % RAINBOW_COLORS.length],
              cutProgress: 0,
              sliced: false,
              offsetX: 0
            });
          }
          this.state = { layers, bladeX: w * 0.5, bladeY: topY };
          break;
        }

        case 'zen_mech_switch':
        case '07_zen_mech_switch': {
          this.activeGameId = 'zen_mech_switch';
          const keycaps = [
            { label: 'BLUE CLICK', color: '#48DBFB', x: w * 0.2, y: h * 0.28, pressed: 0, count: 0, pitch: 1.15 },
            { label: 'BROWN TACT', color: '#FF9F43', x: w * 0.4, y: h * 0.28, pressed: 0, count: 0, pitch: 0.95 },
            { label: 'RED LINEAR', color: '#FF5E97', x: w * 0.6, y: h * 0.28, pressed: 0, count: 0, pitch: 0.82 },
            { label: 'NEXTAI ZEN', color: '#1DD1A1', x: w * 0.8, y: h * 0.28, pressed: 0, count: 0, pitch: 1.05 }
          ];
          const toggles = [
            { label: 'TURBO ASMR', x: w * 0.24, y: h * 0.68, on: true },
            { label: 'HAPTIC BOOST', x: w * 0.48, y: h * 0.68, on: false },
            { label: 'DEEP BASS', x: w * 0.72, y: h * 0.68, on: true }
          ];
          this.state = { keycaps, toggles, dialAngle: 0, lastDetent: 0 };
          break;
        }

        case 'hydraulic_press_3d':
        case '08_hydraulic_press_3d': {
          this.activeGameId = 'hydraulic_press_3d';
          const items = [
            { name: 'Vịt Cao Su Vàng', icon: '🦆', color: '#FECA57' },
            { name: 'Khối Pha Lê Tím', icon: '💎', color: '#9B59B6' },
            { name: 'Đồng Hồ Báo Thức', icon: '⏰', color: '#FF4D6D' },
            { name: 'Quả Bóng Bowling', icon: '🎳', color: '#48DBFB' }
          ];
          const pick = items[Math.floor(Math.random() * items.length)];
          this.state = {
            pistonY: 60,
            compression: 0,
            crushed: false,
            pressurePsi: 0,
            item: pick
          };
          break;
        }

        case 'fidget_spinner_neon':
        case '09_fidget_spinner_neon': {
          this.activeGameId = 'fidget_spinner_neon';
          this.state = {
            angle: 0,
            omega: 0.18,
            rpm: 320,
            colorIndex: 0
          };
          break;
        }

        case 'magic_fluid_pond':
        case '10_magic_fluid_pond': {
          this.activeGameId = 'magic_fluid_pond';
          const ripples = [];
          const koi = Array.from({ length: 5 }, (_, i) => ({
            x: w * (0.2 + i * 0.15),
            y: h * (0.25 + (i % 3) * 0.22),
            angle: Math.random() * Math.PI * 2,
            speed: 1.3 + Math.random() * 0.7,
            color: RAINBOW_COLORS[i % RAINBOW_COLORS.length]
          }));
          this.state = { ripples, koi };
          break;
        }

        case 'bamboo_xylophone':
        case '11_bamboo_xylophone': {
          this.activeGameId = 'bamboo_xylophone';
          const bars = BAMBOO_NOTES.map((n, i) => ({
            name: n.name,
            freq: n.freq,
            x: w * 0.08 + i * ((w * 0.62) / 8),
            y: h * 0.22 + i * 8,
            w: (w * 0.54) / 8,
            h: h * 0.58 - i * 16,
            flash: 0
          }));
          this.state = {
            bars,
            fountainFill: 0.35,
            fountainTilt: 0
          };
          break;
        }

        case 'crocodile_dentist':
        case '12_crocodile_dentist': {
          this.activeGameId = 'crocodile_dentist';
          const teethCount = 12;
          const soreIndex = Math.floor(Math.random() * teethCount);
          const teeth = Array.from({ length: teethCount }, (_, i) => ({
            index: i,
            pressed: false,
            isSore: i === soreIndex
          }));
          this.state = {
            teeth,
            snapped: false,
            currentPlayer: 1,
            jawAnim: 0
          };
          break;
        }

        case 'simple_dimple_keychain':
        case '13_simple_dimple_keychain': {
          this.activeGameId = 'simple_dimple_keychain';
          this.state = {
            domes: [
              { x: w * 0.30, y: h * 0.50, r: 68, color: '#FF5E97', inverted: false, bounce: 0, label: 'BASS THOCK L' },
              { x: w * 0.54, y: h * 0.36, r: 54, color: '#00D2B8', inverted: true, bounce: 0, label: 'MID POP M' },
              { x: w * 0.66, y: h * 0.64, r: 50, color: '#FFCC00', inverted: false, bounce: 0, label: 'CRISP SNAP S' }
            ]
          };
          break;
        }

        case 'shredder_machine_asmr':
        case '14_shredder_machine_asmr': {
          this.activeGameId = 'shredder_machine_asmr';
          this.state = {
            feedProgress: 0,
            feeding: true,
            gearAngle: 0,
            itemColor: RAINBOW_COLORS[Math.floor(Math.random() * RAINBOW_COLORS.length)],
            strips: []
          };
          break;
        }

        case 'tic_tac_toe_wooden':
        case '15_tic_tac_toe_wooden': {
          this.activeGameId = 'tic_tac_toe_wooden';
          const vsAi = this.state && typeof this.state.vsAi === 'boolean' ? this.state.vsAi : true;
          const scoreX = (this.state && this.state.scoreX) || 0;
          const scoreO = (this.state && this.state.scoreO) || 0;
          this.state = {
            board: Array(9).fill(null),
            turn: 'X',
            winner: null,
            winLine: null,
            vsAi,
            scoreX,
            scoreO
          };
          break;
        }

        case 'air_hockey_glow':
        case '16_air_hockey_glow': {
          this.activeGameId = 'air_hockey_glow';
          this.state = {
            puck: { x: w * 0.5, y: h * 0.5, vx: 4.2, vy: -4.5, r: 16 },
            player: { x: w * 0.5, y: h * 0.82, r: 28, score: (this.state && this.state.player ? this.state.player.score : 0) },
            bot: { x: w * 0.5, y: h * 0.18, r: 28, score: (this.state && this.state.bot ? this.state.bot.score : 0) }
          };
          break;
        }

        case 'rain_thunder_soundboard':
        case '17_rain_thunder_soundboard': {
          this.activeGameId = 'rain_thunder_soundboard';
          const drops = Array.from({ length: 65 }, () => ({
            x: Math.random() * w,
            y: Math.random() * h,
            len: 10 + Math.random() * 14,
            speed: 5 + Math.random() * 5
          }));
          this.state = {
            sliders: [
              { id: 'rain', label: 'Mưa Rơi Trên Kính', value: 0.78, color: '#48DBFB' },
              { id: 'thunder', label: 'Sấm Rền Chân Trời', value: 0.45, color: '#9B59B6' },
              { id: 'fire', label: 'Lửa Trại Tách Tách', value: 0.65, color: '#FF9F43' },
              { id: 'wind', label: 'Gió Đêm Rừng Thông', value: 0.52, color: '#1DD1A1' }
            ],
            drops,
            lightningFlash: 0
          };
          break;
        }

        case 'bean_squeeze_toy':
        case '18_bean_squeeze_toy': {
          this.activeGameId = 'bean_squeeze_toy';
          this.state = {
            beans: [
              { x: w * 0.30, y: h * 0.52, pop: 0, target: 0, face: '^‿^', label: 'Hạt Đậu Vui Vẻ' },
              { x: w * 0.50, y: h * 0.52, pop: 0, target: 0, face: '≧◡≦', label: 'Hạt Đậu Hạnh Phúc' },
              { x: w * 0.70, y: h * 0.52, pop: 0, target: 0, face: '•ᴗ•', label: 'Hạt Đậu Thư Giãn' }
            ]
          };
          break;
        }

        case 'glass_bulb_smash':
        case '19_glass_bulb_smash': {
          this.activeGameId = 'glass_bulb_smash';
          const bulbs = [
            { x: w * 0.22, y: h * 0.48, color: '#FFCC00', name: 'Edison Warm', broken: false, shards: [] },
            { x: w * 0.41, y: h * 0.48, color: '#48DBFB', name: 'Cyber Cyan', broken: false, shards: [] },
            { x: w * 0.60, y: h * 0.48, color: '#FF5E97', name: 'Neon Pink', broken: false, shards: [] },
            { x: w * 0.79, y: h * 0.48, color: '#1DD1A1', name: 'Emerald Glow', broken: false, shards: [] }
          ];
          this.state = { bulbs };
          break;
        }

        case 'claw_machine_plush':
        case '20_claw_machine_plush': {
          this.activeGameId = 'claw_machine_plush';
          const plushies = [
            { x: w * 0.25, y: h * 0.76, icon: '🧸', color: '#FF9F43', caught: false },
            { x: w * 0.38, y: h * 0.78, icon: '🐰', color: '#FF5E97', caught: false },
            { x: w * 0.52, y: h * 0.76, icon: '🐱', color: '#FECA57', caught: false },
            { x: w * 0.66, y: h * 0.78, icon: '🦖', color: '#1DD1A1', caught: false },
            { x: w * 0.78, y: h * 0.76, icon: '⭐', color: '#48DBFB', caught: false }
          ];
          this.state = {
            clawX: w * 0.5,
            clawY: 55,
            phase: 'IDLE', // IDLE, DROP, GRAB, LIFT, RETURN
            heldPlush: null,
            prizesWon: (this.state && this.state.prizesWon) || 0,
            plushies
          };
          break;
        }

        case 'dalgona_cookie_carve':
        case '21_dalgona_cookie_carve':
        case 'wood_bark_peeler':
        case '22_wood_bark_peeler':
        case 'carrot_veggie_chop':
        case '34_carrot_veggie_chop':
          this.loadGame('soap_cutting_asmr');
          break;

        case 'watermelon_sword_slice':
        case '23_watermelon_sword_slice':
        case 'chalkboard_neon_draw':
        case '41_chalkboard_neon_draw':
        case 'draw_save_stickman':
        case '28_draw_save_stickman':
        case 'draw_one_part_puzzle':
        case '35_draw_one_part_puzzle':
          this.loadGame('kinetic_sand_slice');
          break;

        case 'knife_hit_wood_target':
        case '24_knife_hit_wood_target':
        case 'newtons_cradle_balls':
        case '33_newtons_cradle_balls':
          this.loadGame('fidget_spinner_neon');
          break;

        case 'mini_piano_keyboard':
        case '25_mini_piano_keyboard':
        case 'one_line_glow_puzzle':
        case '30_one_line_glow_puzzle':
          this.loadGame('kalimba_zen_bowl');
          break;

        case 'mr_bullet_ricochet':
        case '26_mr_bullet_ricochet':
        case 'cup_pong_trickshot':
        case '31_cup_pong_trickshot':
        case 'bowling_3d_strike':
        case '37_bowling_3d_strike':
        case 'billiards_8ball_pool':
        case '42_billiards_8ball_pool':
        case 'dunk_basketball_shot':
        case '44_dunk_basketball_shot':
          this.loadGame('air_hockey_glow');
          break;

        case 'block_puzzle_jewel':
        case '27_block_puzzle_jewel':
        case 'merge_2048_cubes':
        case '32_merge_2048_cubes':
        case 'sequin_heart_flip':
        case '38_sequin_heart_flip':
          this.loadGame('popit_rainbow_3d');
          break;

        case 'ice_cream_swirl_diy':
        case '29_ice_cream_swirl_diy':
        case 'pottery_clay_wheel':
        case '43_pottery_clay_wheel':
          this.loadGame('super_slime_galaxy');
          break;

        case 'water_sort_tubes':
        case '40_water_sort_tubes':
          this.loadGame('magic_fluid_pond');
          break;

        case 'broken_screen_crack':
        case '36_broken_screen_crack':
          this.loadGame('glass_bulb_smash');
          break;

        case 'money_gun_shooter':
        case '39_money_gun_shooter':
          this.loadGame('bubble_wrap_pop');
          break;

        case 'time_bomb_defuse':
        case '45_time_bomb_defuse':
          this.loadGame('zen_mech_switch');
          break;

        default:
          this.loadGame('popit_rainbow_3d');
          break;
      }
    }

    triggerPrimaryAction() {
      const id = this.activeGameId;
      if (id === 'popit_rainbow_3d') {
        this.state.bubbles.forEach((b) => { b.popped = false; b.anim = 1.0; });
        this.state.boardSide = this.state.boardSide === 1 ? 2 : 1;
        this.audio.playDeepDimplePop();
      } else if (id === 'bubble_wrap_pop') {
        // Steamroller pop all remaining bubbles!
        this.state.cells.forEach((c, idx) => {
          if (!c.popped) {
            c.popped = true;
            if (idx % 4 === 0) this.spawnParticles(c.x, c.y, '#48DBFB', 3, 2.5);
          }
        });
        this.audio.playGlassShatter();
        this.incrementInteraction(10);
        setTimeout(() => this.loadGame('bubble_wrap_pop'), 550);
      } else if (id === 'fidget_spinner_neon') {
        this.state.omega = Math.min(0.85, this.state.omega + 0.25);
        this.state.colorIndex = (this.state.colorIndex + 1) % RAINBOW_COLORS.length;
        this.audio.playSpinnerWhirr(2800);
        this.incrementInteraction(5);
      } else if (id === 'tic_tac_toe_wooden') {
        this.state.vsAi = !this.state.vsAi;
        this.loadGame('tic_tac_toe_wooden');
      } else if (id === 'rain_thunder_soundboard') {
        this.state.lightningFlash = 1.0;
        this.audio.playThunderClap();
        this.incrementInteraction(3);
      } else if (id === 'claw_machine_plush') {
        if (this.state.phase === 'IDLE') {
          this.state.phase = 'DROP';
          this.audio.playMechClick(1.1);
        } else {
          this.loadGame('claw_machine_plush');
        }
      } else {
        this.loadGame(id);
        this.audio.playMechClick(1.0);
      }
    }

    handlePointerDown(x, y) {
      const w = this.canvas.width;
      const h = this.canvas.height;
      const id = this.activeGameId;

      if (id === 'popit_rainbow_3d') {
        this._checkPopItHit(x, y);
      } else if (id === 'soap_cutting_asmr') {
        this._sliceSoapAt(x, y);
      } else if (id === 'super_slime_galaxy') {
        this._deformSlime(x, y);
      } else if (id === 'kalimba_zen_bowl') {
        this._checkKalimbaAndBowl(x, y);
      } else if (id === 'bubble_wrap_pop') {
        this._checkBubbleWrap(x, y);
      } else if (id === 'kinetic_sand_slice') {
        this._sliceKineticSand(x, y);
      } else if (id === 'zen_mech_switch') {
        this._checkMechSwitches(x, y);
      } else if (id === 'hydraulic_press_3d') {
        if (this.state.crushed) {
          this.loadGame('hydraulic_press_3d');
        }
      } else if (id === 'fidget_spinner_neon') {
        this.state.omega = Math.min(0.85, this.state.omega + 0.16);
        this.spawnParticles(x, y, RAINBOW_COLORS[this.state.colorIndex], 10, 4.5);
        this.audio.playSpinnerWhirr(this.state.rpm);
        this.incrementInteraction(2);
      } else if (id === 'magic_fluid_pond') {
        this._addFluidRipple(x, y);
      } else if (id === 'bamboo_xylophone') {
        this._checkBambooHit(x, y);
      } else if (id === 'crocodile_dentist') {
        this._checkCrocTooth(x, y);
      } else if (id === 'simple_dimple_keychain') {
        this.state.domes.forEach((d) => {
          if (Math.hypot(x - d.x, y - d.y) <= d.r) {
            d.inverted = !d.inverted;
            d.bounce = 1.0;
            this.audio.playDeepDimplePop();
            this.spawnParticles(d.x, d.y, d.color, 12, 4);
            this.incrementInteraction(2);
          }
        });
      } else if (id === 'shredder_machine_asmr') {
        this.state.feeding = true;
        this.audio.playSoapTick(1.2);
      } else if (id === 'tic_tac_toe_wooden') {
        this._handleTicTacToeClick(x, y, w, h);
      } else if (id === 'air_hockey_glow') {
        this.state.player.x = Math.max(60, Math.min(w - 60, x));
        this.state.player.y = Math.max(h * 0.55, Math.min(h - 35, y));
      } else if (id === 'rain_thunder_soundboard') {
        this._updateRainSliders(x, y, w, h, true);
      } else if (id === 'bean_squeeze_toy') {
        this.state.beans.forEach((b) => {
          if (Math.hypot(x - b.x, y - b.y) < 62) {
            b.target = b.target > 0.5 ? 0 : 1.0;
            this.audio.playBeanBoing();
            this.spawnParticles(b.x, b.y - 25, '#24CA62', 10, 3.5);
            this.incrementInteraction(2);
          }
        });
      } else if (id === 'glass_bulb_smash') {
        let allBroken = true;
        this.state.bulbs.forEach((b) => {
          if (!b.broken && Math.hypot(x - b.x, y - b.y) < 58) {
            b.broken = true;
            this.audio.playGlassShatter();
            this.spawnParticles(b.x, b.y, b.color, 22, 6);
            for (let s = 0; s < 18; s++) {
              const ang = Math.random() * Math.PI * 2;
              const spd = 2 + Math.random() * 5;
              b.shards.push({
                x: b.x,
                y: b.y,
                vx: Math.cos(ang) * spd,
                vy: Math.sin(ang) * spd - 2,
                size: 4 + Math.random() * 6
              });
            }
            this.incrementInteraction(3);
          }
          if (!b.broken) allBroken = false;
        });
        if (allBroken) {
          setTimeout(() => this.loadGame('glass_bulb_smash'), 750);
        }
      } else if (id === 'claw_machine_plush') {
        if (y > h * 0.78 || (x > w * 0.76 && y < 75)) {
          if (this.state.phase === 'IDLE') {
            this.state.phase = 'DROP';
            this.audio.playMechClick(1.2);
          }
        } else if (this.state.phase === 'IDLE') {
          this.state.clawX = Math.max(w * 0.18, Math.min(w * 0.82, x));
        }
      }
    }

    handlePointerMove(x, y, isDown) {
      const w = this.canvas.width;
      const h = this.canvas.height;
      const id = this.activeGameId;

      if (id === 'popit_rainbow_3d' && isDown) {
        this._checkPopItHit(x, y);
      } else if (id === 'soap_cutting_asmr') {
        if (isDown || Math.hypot(x - this.pointer.prevX, y - this.pointer.prevY) > 2) {
          this._sliceSoapAt(x, y);
        }
      } else if (id === 'super_slime_galaxy' && isDown) {
        this._deformSlime(x, y);
      } else if (id === 'kalimba_zen_bowl' && isDown) {
        this._checkKalimbaAndBowl(x, y);
      } else if (id === 'bubble_wrap_pop' && isDown) {
        this._checkBubbleWrap(x, y);
      } else if (id === 'kinetic_sand_slice' && isDown) {
        this._sliceKineticSand(x, y);
      } else if (id === 'zen_mech_switch' && isDown) {
        // Rotary dial on the right
        const dialX = w * 0.82, dialY = h * 0.68;
        if (Math.hypot(x - dialX, y - dialY) < 60) {
          const ang = Math.atan2(y - dialY, x - dialX);
          this.state.dialAngle = ang;
          const detent = Math.floor(((ang + Math.PI) / (Math.PI * 2)) * 24);
          if (detent !== this.state.lastDetent) {
            this.state.lastDetent = detent;
            this.audio.playMechClick(1.3);
            this.incrementInteraction(1);
          }
        }
      } else if (id === 'fidget_spinner_neon' && isDown) {
        const speed = Math.hypot(x - this.pointer.prevX, y - this.pointer.prevY);
        this.state.omega = Math.min(0.95, this.state.omega + speed * 0.004);
      } else if (id === 'magic_fluid_pond') {
        if (isDown || Math.random() < 0.35) {
          this._addFluidRipple(x, y);
        }
      } else if (id === 'bamboo_xylophone' && isDown) {
        this._checkBambooHit(x, y);
      } else if (id === 'air_hockey_glow') {
        this.state.player.x = Math.max(60, Math.min(w - 60, x));
        this.state.player.y = Math.max(h * 0.54, Math.min(h - 32, y));
      } else if (id === 'rain_thunder_soundboard' && isDown) {
        this._updateRainSliders(x, y, w, h, false);
      } else if (id === 'claw_machine_plush' && isDown && this.state.phase === 'IDLE') {
        this.state.clawX = Math.max(w * 0.18, Math.min(w * 0.82, x));
      }
    }

    handlePointerUp() {
      // Optional release logic
    }

    _checkPopItHit(x, y) {
      let newlyPopped = false;
      let allPopped = true;
      for (const b of this.state.bubbles) {
        const dist = Math.hypot(x - b.x, y - b.y);
        if (dist <= b.radius * 1.05 && !b.popped) {
          b.popped = true;
          b.anim = 1.0;
          newlyPopped = true;
          this.audio.playPopIt(b.r);
          this.spawnParticles(b.x, b.y, b.color, 8, 3.2);
          this.incrementInteraction(1);
        }
        if (!b.popped) allPopped = false;
      }
      if (newlyPopped && allPopped) {
        setTimeout(() => {
          this.state.bubbles.forEach((b) => { b.popped = false; b.anim = 1.0; });
          this.state.boardSide = this.state.boardSide === 1 ? 2 : 1;
          this.audio.playDeepDimplePop();
        }, 420);
      }
    }

    _sliceSoapAt(x, y) {
      this.state.knifeY = y;
      let hitCount = 0;
      let remaining = 0;
      for (const c of this.state.cubes) {
        if (!c.sliced) {
          if (Math.abs(x - (c.x + c.w / 2)) < 44 && Math.abs(y - (c.y + c.h / 2)) < 26) {
            c.sliced = true;
            c.vx = (Math.random() - 0.5) * 7;
            c.vy = -2.5 - Math.random() * 4.5;
            c.vrot = (Math.random() - 0.5) * 0.25;
            hitCount++;
          } else {
            remaining++;
          }
        }
      }
      if (hitCount > 0) {
        this.audio.playSoapTick(Math.min(1.5, 0.7 + hitCount * 0.15));
        this.spawnParticles(x, y, this.state.color, Math.min(10, hitCount * 2), 3.5);
        this.incrementInteraction(hitCount);
        if (remaining === 0) {
          setTimeout(() => this.loadGame('soap_cutting_asmr'), 650);
        }
      }
    }

    _deformSlime(x, y) {
      const dx = x - this.pointer.prevX;
      const dy = y - this.pointer.prevY;
      for (const n of this.state.nodes) {
        const dist = Math.hypot(x - n.x, y - n.y);
        if (dist < 110) {
          const factor = (1 - dist / 110) * 0.65;
          n.vx += dx * factor + (x - n.x) * 0.05;
          n.vy += dy * factor + (y - n.y) * 0.05;
        }
      }
      this.audio.playSlimeSquish();
      this.spawnParticles(x, y, RAINBOW_COLORS[Math.floor(Math.random() * RAINBOW_COLORS.length)], 3, 2.2);
      this.incrementInteraction(1);
    }

    _checkKalimbaAndBowl(x, y) {
      for (const t of this.state.tines) {
        if (x >= t.x - t.width / 2 && x <= t.x + t.width / 2 && y >= t.y && y <= t.y + t.length) {
          if (t.vib < 0.35) {
            t.vib = 1.0;
            this.audio.playKalimbaNote(t.freq);
            this.spawnParticles(t.x, t.y + t.length - 12, t.color, 8, 3);
            this.incrementInteraction(2);
          }
          return;
        }
      }
      const bowl = this.state.bowl;
      if (Math.hypot(x - bowl.x, y - bowl.y) <= bowl.r + 18) {
        bowl.aura = 1.0;
        bowl.rings.push({ r: bowl.r, alpha: 0.9 });
        this.audio.playZenBowl();
        this.incrementInteraction(3);
      }
    }

    _checkBubbleWrap(x, y) {
      let poppedNow = false;
      let anyLeft = false;
      for (const c of this.state.cells) {
        if (!c.popped && Math.hypot(x - c.x, y - c.y) <= c.r) {
          c.popped = true;
          poppedNow = true;
          this.audio.playBubbleSnap();
          this.spawnParticles(c.x, c.y, '#48DBFB', 6, 3);
          this.incrementInteraction(1);
        }
        if (!c.popped) anyLeft = true;
      }
      if (poppedNow && !anyLeft) {
        setTimeout(() => this.loadGame('bubble_wrap_pop'), 500);
      }
    }

    _sliceKineticSand(x, y) {
      this.state.bladeX = x;
      this.state.bladeY = y;
      let allSliced = true;
      for (const l of this.state.layers) {
        if (!l.sliced && Math.abs(y - (l.y + l.h / 2)) < l.h * 0.9) {
          l.sliced = true;
          l.offsetX = (Math.random() > 0.5 ? 1 : -1) * (18 + Math.random() * 25);
          this.audio.playSandSlice();
          this.spawnParticles(x, l.y + l.h / 2, l.color, 14, 3.8);
          this.incrementInteraction(2);
        }
        if (!l.sliced) allSliced = false;
      }
      if (allSliced) {
        setTimeout(() => this.loadGame('kinetic_sand_slice'), 700);
      }
    }

    _checkMechSwitches(x, y) {
      for (const k of this.state.keycaps) {
        if (Math.abs(x - k.x) < 46 && Math.abs(y - k.y) < 42) {
          k.pressed = 1.0;
          k.count++;
          this.audio.playMechClick(k.pitch);
          this.spawnParticles(k.x, k.y, k.color, 10, 3.5);
          this.incrementInteraction(1);
          return;
        }
      }
      for (const t of this.state.toggles) {
        if (Math.abs(x - t.x) < 42 && Math.abs(y - t.y) < 38) {
          t.on = !t.on;
          this.audio.playMechClick(t.on ? 1.25 : 0.78);
          this.spawnParticles(t.x, t.y, t.on ? '#24CA62' : '#94A3B8', 8, 3);
          this.incrementInteraction(1);
          return;
        }
      }
    }

    _addFluidRipple(x, y) {
      const color = RAINBOW_COLORS[Math.floor(Math.random() * RAINBOW_COLORS.length)];
      this.state.ripples.push({ x, y, r: 4, maxR: 110, alpha: 0.85, color });
      if (this.state.ripples.length > 25) this.state.ripples.shift();
      this.audio.playWaterDrop();
      this.incrementInteraction(1);
    }

    _checkBambooHit(x, y) {
      for (const b of this.state.bars) {
        if (x >= b.x && x <= b.x + b.w && y >= b.y && y <= b.y + b.h) {
          if (b.flash < 0.3) {
            b.flash = 1.0;
            this.audio.playBambooNote(b.freq);
            this.spawnParticles(b.x + b.w / 2, y, '#24CA62', 8, 3);
            this.incrementInteraction(1);
          }
          return;
        }
      }
      if (x > this.canvas.width * 0.72) {
        this.state.fountainFill = 1.0;
      }
    }

    _checkCrocTooth(x, y) {
      if (this.state.snapped) {
        this.loadGame('crocodile_dentist');
        return;
      }
      const w = this.canvas.width;
      const h = this.canvas.height;
      this.state.teeth.forEach((t, i) => {
        const isTop = i < 6;
        const col = i % 6;
        const tx = w * 0.25 + col * (w * 0.1);
        const ty = isTop ? h * 0.34 : h * 0.68;
        if (!t.pressed && Math.hypot(x - tx, y - ty) < 26) {
          t.pressed = true;
          if (t.isSore) {
            this.state.snapped = true;
            this.audio.playHydraulicCrush();
            this.spawnParticles(w * 0.5, h * 0.5, '#FF4D6D', 30, 6);
          } else {
            this.state.currentPlayer = this.state.currentPlayer === 1 ? 2 : 1;
            this.audio.playMechClick(0.95);
            this.spawnParticles(tx, ty, '#24CA62', 8, 3);
            this.incrementInteraction(2);
          }
        }
      });
    }

    _handleTicTacToeClick(x, y, w, h) {
      if (this.state.winner) {
        this.loadGame('tic_tac_toe_wooden');
        return;
      }
      // Mode button check
      if (y < 52 && x > w * 0.62) {
        this.state.vsAi = !this.state.vsAi;
        this.loadGame('tic_tac_toe_wooden');
        return;
      }
      const gridSize = Math.min(w, h) * 0.68;
      const startX = (w - gridSize) / 2;
      const startY = (h - gridSize) / 2 + 16;
      const cell = gridSize / 3;
      if (x < startX || x > startX + gridSize || y < startY || y > startY + gridSize) return;
      const c = Math.floor((x - startX) / cell);
      const r = Math.floor((y - startY) / cell);
      const idx = r * 3 + c;
      if (this.state.board[idx]) return;

      this._placeTicTacToeMark(idx, this.state.turn);
      if (!this.state.winner && this.state.vsAi && this.state.turn === 'O') {
        setTimeout(() => {
          if (!this.state.winner && this.activeGameId === 'tic_tac_toe_wooden') {
            const best = this._findBestMove(this.state.board);
            if (best !== -1) this._placeTicTacToeMark(best, 'O');
          }
        }, 260);
      }
    }

    _placeTicTacToeMark(idx, mark) {
      this.state.board[idx] = mark;
      this.audio.playBambooNote(mark === 'X' ? 420 : 320);
      this.incrementInteraction(2);
      const lines = [
        [0, 1, 2], [3, 4, 5], [6, 7, 8],
        [0, 3, 6], [1, 4, 7], [2, 5, 8],
        [0, 4, 8], [2, 4, 6]
      ];
      for (const l of lines) {
        const [a, b, c] = l;
        if (this.state.board[a] && this.state.board[a] === this.state.board[b] && this.state.board[a] === this.state.board[c]) {
          this.state.winner = this.state.board[a];
          this.state.winLine = l;
          if (this.state.winner === 'X') this.state.scoreX++;
          else this.state.scoreO++;
          this.audio.playZenBowl();
          return;
        }
      }
      if (this.state.board.every((cell) => cell !== null)) {
        this.state.winner = 'DRAW';
        return;
      }
      this.state.turn = mark === 'X' ? 'O' : 'X';
    }

    _findBestMove(b) {
      const lines = [
        [0, 1, 2], [3, 4, 5], [6, 7, 8],
        [0, 3, 6], [1, 4, 7], [2, 5, 8],
        [0, 4, 8], [2, 4, 6]
      ];
      // 1. Win if possible
      for (const [x, y, z] of lines) {
        const vals = [b[x], b[y], b[z]];
        if (vals.filter((v) => v === 'O').length === 2 && vals.includes(null)) {
          return [x, y, z][vals.indexOf(null)];
        }
      }
      // 2. Block X
      for (const [x, y, z] of lines) {
        const vals = [b[x], b[y], b[z]];
        if (vals.filter((v) => v === 'X').length === 2 && vals.includes(null)) {
          return [x, y, z][vals.indexOf(null)];
        }
      }
      if (!b[4]) return 4;
      const empty = b.map((v, i) => (v === null ? i : -1)).filter((i) => i !== -1);
      return empty.length ? empty[Math.floor(Math.random() * empty.length)] : -1;
    }

    _updateRainSliders(x, y, w, h, isClick) {
      if (isClick && y > h * 0.78 && x > w * 0.3 && x < w * 0.7) {
        this.state.lightningFlash = 1.0;
        this.audio.playThunderClap();
        this.incrementInteraction(3);
        return;
      }
      this.state.sliders.forEach((s, i) => {
        const sy = h * 0.22 + i * 52;
        const barX = w * 0.38;
        const barW = w * 0.50;
        if (Math.abs(y - sy) < 22 && x >= barX - 10 && x <= barX + barW + 10) {
          s.value = Math.max(0, Math.min(1, (x - barX) / barW));
          this.audio.playWaterDrop();
          this.incrementInteraction(1);
        }
      });
    }

    startLoop() {
      const step = () => {
        this.frameCount++;
        this.updateAndRender();
        this.rafId = requestAnimationFrame(step);
      };
      this.rafId = requestAnimationFrame(step);
    }

    updateAndRender() {
      const ctx = this.ctx;
      const w = this.canvas.width;
      const h = this.canvas.height;

      // Deep Zen Background
      const bgGrad = ctx.createLinearGradient(0, 0, 0, h);
      bgGrad.addColorStop(0, '#0F142C');
      bgGrad.addColorStop(1, '#171F42');
      ctx.fillStyle = bgGrad;
      ctx.fillRect(0, 0, w, h);

      const id = this.activeGameId;

      if (id === 'popit_rainbow_3d') {
        this._renderPopIt(ctx, w, h);
      } else if (id === 'soap_cutting_asmr') {
        this._renderSoapCutting(ctx, w, h);
      } else if (id === 'super_slime_galaxy') {
        this._renderSuperSlime(ctx, w, h);
      } else if (id === 'kalimba_zen_bowl') {
        this._renderKalimbaBowl(ctx, w, h);
      } else if (id === 'bubble_wrap_pop') {
        this._renderBubbleWrap(ctx, w, h);
      } else if (id === 'kinetic_sand_slice') {
        this._renderKineticSand(ctx, w, h);
      } else if (id === 'zen_mech_switch') {
        this._renderMechSwitches(ctx, w, h);
      } else if (id === 'hydraulic_press_3d') {
        this._renderHydraulicPress(ctx, w, h);
      } else if (id === 'fidget_spinner_neon') {
        this._renderFidgetSpinner(ctx, w, h);
      } else if (id === 'magic_fluid_pond') {
        this._renderFluidPond(ctx, w, h);
      } else if (id === 'bamboo_xylophone') {
        this._renderBambooXylophone(ctx, w, h);
      } else if (id === 'crocodile_dentist') {
        this._renderCrocodileDentist(ctx, w, h);
      } else if (id === 'simple_dimple_keychain') {
        this._renderSimpleDimple(ctx, w, h);
      } else if (id === 'shredder_machine_asmr') {
        this._renderShredder(ctx, w, h);
      } else if (id === 'tic_tac_toe_wooden') {
        this._renderTicTacToe(ctx, w, h);
      } else if (id === 'air_hockey_glow') {
        this._renderAirHockey(ctx, w, h);
      } else if (id === 'rain_thunder_soundboard') {
        this._renderRainSoundboard(ctx, w, h);
      } else if (id === 'bean_squeeze_toy') {
        this._renderBeanSqueeze(ctx, w, h);
      } else if (id === 'glass_bulb_smash') {
        this._renderGlassBulbs(ctx, w, h);
      } else if (id === 'claw_machine_plush') {
        this._renderClawMachine(ctx, w, h);
      }

      // Render Particles
      for (let i = this.particles.length - 1; i >= 0; i--) {
        const p = this.particles[i];
        p.x += p.vx;
        p.y += p.vy;
        p.vy += 0.14;
        p.alpha -= p.decay;
        if (p.alpha <= 0) {
          this.particles.splice(i, 1);
          continue;
        }
        ctx.save();
        ctx.globalAlpha = Math.max(0, p.alpha);
        ctx.fillStyle = p.color;
        ctx.beginPath();
        ctx.arc(p.x, p.y, p.radius, 0, Math.PI * 2);
        ctx.fill();
        ctx.restore();
      }
    }

    _renderPopIt(ctx, w, h) {
      // Outer Silicone Frame
      ctx.save();
      ctx.fillStyle = '#1E2752';
      ctx.strokeStyle = '#6952F5';
      ctx.lineWidth = 4;
      ctx.beginPath();
      ctx.roundRect(w * 0.11, h * 0.08, w * 0.78, h * 0.84, 28);
      ctx.fill();
      ctx.stroke();

      for (const b of this.state.bubbles) {
        if (b.anim > 0) b.anim = Math.max(0, b.anim - 0.08);
        const scale = 1 - b.anim * 0.22;
        const r = b.radius * scale;

        ctx.beginPath();
        ctx.arc(b.x, b.y, r, 0, Math.PI * 2);
        ctx.fillStyle = b.color;
        ctx.globalAlpha = b.popped ? 0.35 : 0.96;
        ctx.fill();

        ctx.lineWidth = b.popped ? 2 : 3.5;
        ctx.strokeStyle = b.popped ? '#0F142C' : '#FFFFFF';
        ctx.stroke();

        // 3D Highlight / Shadow
        ctx.beginPath();
        if (!b.popped) {
          ctx.arc(b.x - r * 0.28, b.y - r * 0.28, r * 0.26, 0, Math.PI * 2);
          ctx.fillStyle = 'rgba(255,255,255,0.55)';
          ctx.fill();
        } else {
          ctx.arc(b.x, b.y, r * 0.55, 0, Math.PI * 2);
          ctx.fillStyle = 'rgba(10,14,32,0.55)';
          ctx.fill();
        }
      }
      ctx.restore();
    }

    _renderSoapCutting(ctx, w, h) {
      // Cutting board
      ctx.fillStyle = '#242D57';
      ctx.beginPath();
      ctx.roundRect(w * 0.22, h * 0.12, w * 0.56, h * 0.76, 20);
      ctx.fill();

      for (const c of this.state.cubes) {
        if (c.sliced) {
          c.x += c.vx;
          c.y += c.vy;
          c.vy += 0.28;
          c.rot += c.vrot;
        }
        if (c.y > h + 40) continue;
        ctx.save();
        ctx.translate(c.x + c.w / 2, c.y + c.h / 2);
        ctx.rotate(c.rot);
        ctx.fillStyle = c.color;
        ctx.fillRect(-c.w / 2, -c.h / 2, c.w, c.h);
        ctx.strokeStyle = 'rgba(255,255,255,0.45)';
        ctx.strokeRect(-c.w / 2, -c.h / 2, c.w, c.h);
        ctx.restore();
      }

      // Metallic Slicing Knife
      const ky = this.pointer.y || this.state.knifeY;
      ctx.save();
      const bladeGrad = ctx.createLinearGradient(0, ky - 10, 0, ky + 12);
      bladeGrad.addColorStop(0, '#F8FAFC');
      bladeGrad.addColorStop(1, '#94A3B8');
      ctx.fillStyle = bladeGrad;
      ctx.fillRect(w * 0.15, ky - 8, w * 0.70, 16);
      ctx.fillStyle = '#FF5E97';
      ctx.fillRect(w * 0.78, ky - 12, 70, 24);
      ctx.restore();
    }

    _renderSuperSlime(ctx, w, h) {
      this.state.hueShift = (this.state.hueShift + 0.6) % 360;
      const { nodes, cols, rows, stars } = this.state;

      for (const n of nodes) {
        const fx = (n.ox - n.x) * 0.08;
        const fy = (n.oy - n.y) * 0.08;
        n.vx = (n.vx + fx) * 0.86;
        n.vy = (n.vy + fy) * 0.86;
        n.x += n.vx;
        n.y += n.vy;
      }

      // Draw galaxy slime blob mesh
      const grad = ctx.createRadialGradient(this.pointer.x || w / 2, this.pointer.y || h / 2, 20, w / 2, h / 2, w * 0.45);
      grad.addColorStop(0, '#FF5E97');
      grad.addColorStop(0.5, '#6952F5');
      grad.addColorStop(1, '#00D2B8');

      ctx.save();
      ctx.fillStyle = grad;
      ctx.beginPath();
      ctx.roundRect(w * 0.10, h * 0.12, w * 0.80, h * 0.76, 48);
      ctx.fill();

      // Elastic mesh lines
      ctx.strokeStyle = 'rgba(255,255,255,0.22)';
      ctx.lineWidth = 1.5;
      for (let r = 0; r < rows; r++) {
        ctx.beginPath();
        for (let c = 0; c < cols; c++) {
          const pt = nodes[r * cols + c];
          if (c === 0) ctx.moveTo(pt.x, pt.y);
          else ctx.lineTo(pt.x, pt.y);
        }
        ctx.stroke();
      }
      for (let c = 0; c < cols; c++) {
        ctx.beginPath();
        for (let r = 0; r < rows; r++) {
          const pt = nodes[r * cols + c];
          if (r === 0) ctx.moveTo(pt.x, pt.y);
          else ctx.lineTo(pt.x, pt.y);
        }
        ctx.stroke();
      }

      // Glitter stars
      for (const s of stars) {
        s.phase += 0.06;
        const r = s.size * (0.7 + 0.4 * Math.sin(s.phase));
        ctx.fillStyle = '#FFFFFF';
        ctx.beginPath();
        ctx.arc(s.x, s.y, r, 0, Math.PI * 2);
        ctx.fill();
      }
      ctx.restore();
    }

    _renderKalimbaBowl(ctx, w, h) {
      // Wood soundboard
      ctx.fillStyle = '#4A2C1D';
      ctx.beginPath();
      ctx.roundRect(w * 0.08, 20, w * 0.84, h * 0.48, 22);
      ctx.fill();

      // Soundhole
      ctx.fillStyle = '#1E110A';
      ctx.beginPath();
      ctx.arc(w * 0.5, h * 0.34, 36, 0, Math.PI * 2);
      ctx.fill();

      // 8 Tines
      for (const t of this.state.tines) {
        if (t.vib > 0) t.vib = Math.max(0, t.vib - 0.03);
        const offsetX = Math.sin(this.frameCount * 0.8) * t.vib * 5;
        ctx.save();
        ctx.fillStyle = t.vib > 0.1 ? t.color : '#E2E8F0';
        ctx.beginPath();
        ctx.roundRect(t.x - t.width / 2 + offsetX, t.y, t.width, t.length, [4, 4, 16, 16]);
        ctx.fill();

        ctx.fillStyle = '#0F142C';
        ctx.font = 'bold 12px sans-serif';
        ctx.textAlign = 'center';
        ctx.fillText(t.name, t.x + offsetX, t.y + t.length - 14);
        ctx.restore();
      }

      // 432 Hz Singing Bowl
      const bowl = this.state.bowl;
      for (let i = bowl.rings.length - 1; i >= 0; i--) {
        const rg = bowl.rings[i];
        rg.r += 2.2;
        rg.alpha -= 0.015;
        if (rg.alpha <= 0) {
          bowl.rings.splice(i, 1);
          continue;
        }
        ctx.strokeStyle = `rgba(255, 204, 0, ${rg.alpha})`;
        ctx.lineWidth = 3;
        ctx.beginPath();
        ctx.arc(bowl.x, bowl.y, rg.r, 0, Math.PI * 2);
        ctx.stroke();
      }

      const bowlGrad = ctx.createRadialGradient(bowl.x - 16, bowl.y - 16, 8, bowl.x, bowl.y, bowl.r);
      bowlGrad.addColorStop(0, '#FFF3B0');
      bowlGrad.addColorStop(0.6, '#FFCC00');
      bowlGrad.addColorStop(1, '#B47B00');
      ctx.fillStyle = bowlGrad;
      ctx.beginPath();
      ctx.arc(bowl.x, bowl.y, bowl.r, 0, Math.PI * 2);
      ctx.fill();

      ctx.fillStyle = '#0F142C';
      ctx.font = 'bold 13px sans-serif';
      ctx.textAlign = 'center';
      ctx.fillText('432 Hz ZEN BOWL', bowl.x, bowl.y + 5);
    }

    _renderBubbleWrap(ctx, w, h) {
      ctx.fillStyle = 'rgba(72, 219, 251, 0.08)';
      ctx.beginPath();
      ctx.roundRect(w * 0.08, h * 0.08, w * 0.84, h * 0.84, 20);
      ctx.fill();

      for (const c of this.state.cells) {
        ctx.beginPath();
        ctx.arc(c.x, c.y, c.r, 0, Math.PI * 2);
        if (!c.popped) {
          ctx.fillStyle = 'rgba(72, 219, 251, 0.35)';
          ctx.fill();
          ctx.lineWidth = 2;
          ctx.strokeStyle = 'rgba(255,255,255,0.65)';
          ctx.stroke();

          ctx.beginPath();
          ctx.arc(c.x - c.r * 0.3, c.y - c.r * 0.3, c.r * 0.25, 0, Math.PI * 2);
          ctx.fillStyle = 'rgba(255,255,255,0.75)';
          ctx.fill();
        } else {
          ctx.fillStyle = 'rgba(15, 20, 44, 0.55)';
          ctx.fill();
          ctx.lineWidth = 1;
          ctx.strokeStyle = 'rgba(148, 163, 184, 0.25)';
          ctx.stroke();
        }
      }
    }

    _renderKineticSand(ctx, w, h) {
      const cx = w * 0.5;
      for (const l of this.state.layers) {
        if (l.sliced && Math.abs(l.offsetX) < 90) {
          l.offsetX *= 1.04;
        }
        ctx.save();
        ctx.fillStyle = l.color;
        ctx.beginPath();
        ctx.roundRect(cx - l.w / 2 + l.offsetX, l.y, l.w, l.h, 8);
        ctx.fill();
        ctx.restore();
      }
      // Knife indicator
      ctx.strokeStyle = '#FFFFFF';
      ctx.lineWidth = 3;
      ctx.beginPath();
      ctx.moveTo(w * 0.22, this.pointer.y || h * 0.5);
      ctx.lineTo(w * 0.78, this.pointer.y || h * 0.5);
      ctx.stroke();
    }

    _renderMechSwitches(ctx, w, h) {
      // 4 RGB Keycaps
      for (const k of this.state.keycaps) {
        if (k.pressed > 0) k.pressed = Math.max(0, k.pressed - 0.1);
        const yOff = k.pressed * 8;
        ctx.fillStyle = '#0B0F24';
        ctx.beginPath();
        ctx.roundRect(k.x - 46, k.y - 38 + 8, 92, 76, 14);
        ctx.fill();

        ctx.fillStyle = k.color;
        ctx.beginPath();
        ctx.roundRect(k.x - 44, k.y - 38 + yOff, 88, 72, 12);
        ctx.fill();

        ctx.fillStyle = '#0F142C';
        ctx.font = 'bold 11px sans-serif';
        ctx.textAlign = 'center';
        ctx.fillText(k.label, k.x, k.y + yOff);
        ctx.fillText(`#${k.count}`, k.x, k.y + 18 + yOff);
      }

      // 3 Toggles
      for (const t of this.state.toggles) {
        ctx.fillStyle = '#1E2752';
        ctx.beginPath();
        ctx.roundRect(t.x - 38, t.y - 34, 76, 68, 14);
        ctx.fill();

        ctx.fillStyle = t.on ? '#24CA62' : '#FF4D6D';
        ctx.beginPath();
        ctx.arc(t.x, t.y + (t.on ? -12 : 12), 16, 0, Math.PI * 2);
        ctx.fill();

        ctx.fillStyle = '#F8FAFC';
        ctx.font = '11px sans-serif';
        ctx.textAlign = 'center';
        ctx.fillText(t.label, t.x, t.y + 50);
      }

      // Rotary Dial
      const dialX = w * 0.84, dialY = h * 0.68;
      ctx.save();
      ctx.translate(dialX, dialY);
      ctx.rotate(this.state.dialAngle);
      ctx.fillStyle = '#6952F5';
      ctx.beginPath();
      ctx.arc(0, 0, 42, 0, Math.PI * 2);
      ctx.fill();
      ctx.strokeStyle = '#FFCC00';
      ctx.lineWidth = 4;
      ctx.beginPath();
      ctx.moveTo(0, 0);
      ctx.lineTo(0, -36);
      ctx.stroke();
      ctx.restore();
    }

    _renderHydraulicPress(ctx, w, h) {
      const anvilY = h * 0.78;
      if (this.pointer.down && !this.state.crushed) {
        this.state.pistonY = Math.min(anvilY - 22, this.state.pistonY + 3.2);
        this.state.pressurePsi = Math.min(10000, Math.floor((this.state.pistonY - 60) * 65));
        if (this.frameCount % 6 === 0) this.audio.playSoapTick(0.6);
      } else if (!this.state.crushed && this.state.pistonY > 60) {
        this.state.pistonY = Math.max(60, this.state.pistonY - 2.0);
      }

      const itemTop = anvilY - 90;
      if (this.state.pistonY > itemTop && !this.state.crushed) {
        this.state.compression = Math.min(0.82, (this.state.pistonY - itemTop) / 75);
        if (this.state.compression >= 0.78) {
          this.state.crushed = true;
          this.audio.playHydraulicCrush();
          this.spawnParticles(w * 0.5, anvilY - 20, this.state.item.color, 45, 7);
          this.incrementInteraction(10);
        }
      }

      // Anvil Base
      ctx.fillStyle = '#334155';
      ctx.fillRect(w * 0.2, anvilY, w * 0.6, 36);

      // Target Object
      if (!this.state.crushed) {
        const scaleY = 1 - this.state.compression;
        const scaleX = 1 + this.state.compression * 0.85;
        ctx.save();
        ctx.translate(w * 0.5, anvilY);
        ctx.scale(scaleX, scaleY);
        ctx.fillStyle = this.state.item.color;
        ctx.beginPath();
        ctx.roundRect(-45, -88, 90, 88, 22);
        ctx.fill();
        ctx.font = '44px sans-serif';
        ctx.textAlign = 'center';
        ctx.fillText(this.state.item.icon, 0, -28);
        ctx.restore();
      } else {
        ctx.fillStyle = '#24CA62';
        ctx.font = 'bold 16px sans-serif';
        ctx.textAlign = 'center';
        ctx.fillText('ĐÃ NGHIỀN NÁT 100 TẤN! (Chạm để đặt vật mới)', w * 0.5, h * 0.52);
      }

      // Hydraulic Piston
      ctx.fillStyle = '#64748B';
      ctx.fillRect(w * 0.44, 0, w * 0.12, this.state.pistonY);
      ctx.fillStyle = '#FF4D6D';
      ctx.fillRect(w * 0.28, this.state.pistonY - 26, w * 0.44, 28);

      ctx.fillStyle = '#F8FAFC';
      ctx.font = 'bold 13px monospace';
      ctx.textAlign = 'center';
      ctx.fillText(`PRESSURE: ${this.state.pressurePsi} PSI | ${this.state.item.name}`, w * 0.5, this.state.pistonY - 8);
    }

    _renderFidgetSpinner(ctx, w, h) {
      this.state.angle += this.state.omega;
      this.state.omega *= 0.994;
      this.state.rpm = Math.round(this.state.omega * 3800);
      if (this.state.rpm > 120) {
        this.audio.playSpinnerWhirr(this.state.rpm);
      }

      const cx = w * 0.5, cy = h * 0.52;
      const color = RAINBOW_COLORS[this.state.colorIndex % RAINBOW_COLORS.length];

      ctx.save();
      ctx.translate(cx, cy);
      ctx.rotate(this.state.angle);

      for (let i = 0; i < 3; i++) {
        ctx.save();
        ctx.rotate((i * Math.PI * 2) / 3);
        ctx.fillStyle = color;
        ctx.beginPath();
        ctx.roundRect(-26, -115, 52, 115, 26);
        ctx.fill();

        ctx.fillStyle = '#0F142C';
        ctx.beginPath();
        ctx.arc(0, -82, 22, 0, Math.PI * 2);
        ctx.fill();
        ctx.strokeStyle = '#FFFFFF';
        ctx.lineWidth = 4;
        ctx.stroke();
        ctx.restore();
      }

      // Center Bearing
      ctx.fillStyle = '#FFCC00';
      ctx.beginPath();
      ctx.arc(0, 0, 30, 0, Math.PI * 2);
      ctx.fill();
      ctx.restore();

      ctx.fillStyle = '#48DBFB';
      ctx.font = 'bold 16px monospace';
      ctx.textAlign = 'center';
      ctx.fillText(`NEON GYRO SPEED: ${this.state.rpm} RPM`, cx, 34);
    }

    _renderFluidPond(ctx, w, h) {
      // Update & draw ripples
      for (let i = this.state.ripples.length - 1; i >= 0; i--) {
        const rp = this.state.ripples[i];
        rp.r += 2.4;
        rp.alpha -= 0.016;
        if (rp.alpha <= 0) {
          this.state.ripples.splice(i, 1);
          continue;
        }
        ctx.strokeStyle = rp.color;
        ctx.globalAlpha = Math.max(0, rp.alpha);
        ctx.lineWidth = 3;
        ctx.beginPath();
        ctx.arc(rp.x, rp.y, rp.r, 0, Math.PI * 2);
        ctx.stroke();
      }
      ctx.globalAlpha = 1.0;

      // Swimming Koi fish
      for (const k of this.state.koi) {
        if (this.pointer.down) {
          const targetAng = Math.atan2(this.pointer.y - k.y, this.pointer.x - k.x);
          k.angle += (targetAng - k.angle) * 0.05;
        } else {
          k.angle += Math.sin(this.frameCount * 0.03 + k.speed) * 0.02;
        }
        k.x += Math.cos(k.angle) * k.speed;
        k.y += Math.sin(k.angle) * k.speed;
        if (k.x < 30 || k.x > w - 30) k.angle = Math.PI - k.angle;
        if (k.y < 30 || k.y > h - 30) k.angle = -k.angle;

        ctx.save();
        ctx.translate(k.x, k.y);
        ctx.rotate(k.angle);
        ctx.fillStyle = k.color;
        ctx.beginPath();
        ctx.ellipse(0, 0, 22, 9, 0, 0, Math.PI * 2);
        ctx.fill();
        ctx.beginPath();
        ctx.moveTo(-18, 0);
        ctx.lineTo(-32, -10);
        ctx.lineTo(-32, 10);
        ctx.closePath();
        ctx.fill();
        ctx.restore();
      }
    }

    _renderBambooXylophone(ctx, w, h) {
      for (const b of this.state.bars) {
        if (b.flash > 0) b.flash = Math.max(0, b.flash - 0.05);
        ctx.fillStyle = b.flash > 0.1 ? '#24CA62' : '#84A955';
        ctx.beginPath();
        ctx.roundRect(b.x, b.y, b.w - 8, b.h, 10);
        ctx.fill();

        ctx.fillStyle = '#0F142C';
        ctx.font = 'bold 12px sans-serif';
        ctx.textAlign = 'center';
        ctx.fillText(b.name, b.x + (b.w - 8) / 2, b.y + b.h - 14);
      }

      // Shishi-odoshi Bamboo Water Fountain
      this.state.fountainFill += 0.004;
      if (this.state.fountainFill >= 1.0) {
        this.state.fountainFill = 0;
        this.state.fountainTilt = 0.65;
        this.audio.playBambooNote(260);
        this.spawnParticles(w * 0.84, h * 0.56, '#48DBFB', 15, 4);
      }
      if (this.state.fountainTilt > 0) {
        this.state.fountainTilt = Math.max(0, this.state.fountainTilt - 0.03);
      }

      ctx.save();
      ctx.translate(w * 0.84, h * 0.52);
      ctx.rotate(this.state.fountainTilt);
      ctx.fillStyle = '#24CA62';
      ctx.beginPath();
      ctx.roundRect(-18, -70, 36, 140, 12);
      ctx.fill();
      ctx.restore();
    }

    _renderCrocodileDentist(ctx, w, h) {
      // Upper & Lower Croc Jaws
      const snapOffset = this.state.snapped ? h * 0.14 : 0;
      ctx.fillStyle = '#1E824C';
      ctx.beginPath();
      ctx.roundRect(w * 0.16, h * 0.12 + snapOffset, w * 0.68, h * 0.22, 26);
      ctx.fill();

      ctx.beginPath();
      ctx.roundRect(w * 0.16, h * 0.68 - snapOffset, w * 0.68, h * 0.20, 26);
      ctx.fill();

      // Teeth
      this.state.teeth.forEach((t, i) => {
        const isTop = i < 6;
        const col = i % 6;
        const tx = w * 0.25 + col * (w * 0.1);
        const ty = isTop ? h * 0.34 + snapOffset : h * 0.68 - snapOffset;

        ctx.fillStyle = t.pressed ? (t.isSore ? '#FF4D6D' : '#475569') : '#F8FAFC';
        ctx.beginPath();
        ctx.arc(tx, ty, t.pressed ? 14 : 20, 0, Math.PI * 2);
        ctx.fill();
      });

      ctx.fillStyle = this.state.snapped ? '#FF4D6D' : '#FFCC00';
      ctx.font = 'bold 16px sans-serif';
      ctx.textAlign = 'center';
      ctx.fillText(
        this.state.snapped
          ? 'CÁ SẤU SẬP HÀM! Chạm để chơi ván mới'
          : `Lượt Người Chơi #${this.state.currentPlayer} — Chọn 1 chiếc răng an toàn`,
        w * 0.5,
        h * 0.52
      );
    }

    _renderSimpleDimple(ctx, w, h) {
      // ABS Keychain body
      ctx.fillStyle = '#F8FAFC';
      ctx.beginPath();
      ctx.roundRect(w * 0.15, h * 0.15, w * 0.70, h * 0.70, 55);
      ctx.fill();

      for (const d of this.state.domes) {
        if (d.bounce > 0) d.bounce = Math.max(0, d.bounce - 0.08);
        const r = d.r * (1 - d.bounce * 0.15);
        ctx.fillStyle = d.color;
        ctx.beginPath();
        ctx.arc(d.x, d.y, r, 0, Math.PI * 2);
        ctx.fill();

        ctx.lineWidth = 6;
        ctx.strokeStyle = '#1E293B';
        ctx.stroke();

        ctx.fillStyle = d.inverted ? 'rgba(15,20,44,0.45)' : 'rgba(255,255,255,0.48)';
        ctx.beginPath();
        ctx.arc(d.x + (d.inverted ? 10 : -14), d.y + (d.inverted ? 10 : -14), r * 0.38, 0, Math.PI * 2);
        ctx.fill();
      }
    }

    _renderShredder(ctx, w, h) {
      this.state.gearAngle += 0.08;
      const rollerY = h * 0.48;

      if (this.state.feeding) {
        this.state.feedProgress += 1.4;
        if (this.frameCount % 5 === 0) {
          this.audio.playSoapTick(0.9);
          this.state.strips.push({
            x: w * 0.32 + Math.random() * (w * 0.36),
            y: rollerY + 18,
            vy: 2.5 + Math.random() * 2,
            color: this.state.itemColor
          });
          this.incrementInteraction(1);
        }
        if (this.state.feedProgress > 120) {
          this.state.feedProgress = 0;
          this.state.itemColor = RAINBOW_COLORS[Math.floor(Math.random() * RAINBOW_COLORS.length)];
        }
      }

      // Item being fed into rollers
      const itemH = Math.max(0, 120 - this.state.feedProgress);
      ctx.fillStyle = this.state.itemColor;
      ctx.fillRect(w * 0.34, rollerY - itemH, w * 0.32, itemH);

      // Shredder Housing & Twin Rollers
      ctx.fillStyle = '#334155';
      ctx.beginPath();
      ctx.roundRect(w * 0.22, rollerY - 20, w * 0.56, 44, 12);
      ctx.fill();

      // Shredded strips falling below
      for (let i = this.state.strips.length - 1; i >= 0; i--) {
        const s = this.state.strips[i];
        s.y += s.vy;
        if (s.y > h - 20) {
          this.state.strips.splice(i, 1);
          continue;
        }
        ctx.fillStyle = s.color;
        ctx.fillRect(s.x, s.y, 8, 22);
      }
    }

    _renderTicTacToe(ctx, w, h) {
      // Mode badge
      ctx.fillStyle = '#242D57';
      ctx.beginPath();
      ctx.roundRect(w * 0.62, 12, w * 0.34, 34, 10);
      ctx.fill();
      ctx.fillStyle = '#FFCC00';
      ctx.font = 'bold 12px sans-serif';
      ctx.textAlign = 'center';
      ctx.fillText(this.state.vsAi ? 'Chế độ: Đấu AI (Đổi 2P)' : 'Chế độ: 2 Người (Đổi AI)', w * 0.79, 33);

      ctx.fillStyle = '#F8FAFC';
      ctx.textAlign = 'left';
      ctx.fillText(`Tỷ số — X: ${this.state.scoreX} | O: ${this.state.scoreO}`, 24, 33);

      const gridSize = Math.min(w, h) * 0.68;
      const startX = (w - gridSize) / 2;
      const startY = (h - gridSize) / 2 + 16;
      const cell = gridSize / 3;

      // Wooden Board
      ctx.fillStyle = '#7C4A27';
      ctx.beginPath();
      ctx.roundRect(startX - 12, startY - 12, gridSize + 24, gridSize + 24, 18);
      ctx.fill();

      ctx.strokeStyle = '#3E2210';
      ctx.lineWidth = 5;
      for (let i = 1; i <= 2; i++) {
        ctx.beginPath();
        ctx.moveTo(startX + i * cell, startY);
        ctx.lineTo(startX + i * cell, startY + gridSize);
        ctx.stroke();

        ctx.beginPath();
        ctx.moveTo(startX, startY + i * cell);
        ctx.lineTo(startX + gridSize, startY + i * cell);
        ctx.stroke();
      }

      this.state.board.forEach((mark, idx) => {
        if (!mark) return;
        const r = Math.floor(idx / 3);
        const c = idx % 3;
        const cx = startX + c * cell + cell / 2;
        const cy = startY + r * cell + cell / 2;
        ctx.strokeStyle = mark === 'X' ? '#FFCC00' : '#48DBFB';
        ctx.lineWidth = 8;
        if (mark === 'X') {
          ctx.beginPath();
          ctx.moveTo(cx - 22, cy - 22);
          ctx.lineTo(cx + 22, cy + 22);
          ctx.moveTo(cx + 22, cy - 22);
          ctx.lineTo(cx - 22, cy + 22);
          ctx.stroke();
        } else {
          ctx.beginPath();
          ctx.arc(cx, cy, 24, 0, Math.PI * 2);
          ctx.stroke();
        }
      });
    }

    _renderAirHockey(ctx, w, h) {
      const { puck, player, bot } = this.state;

      // Table lines
      ctx.strokeStyle = '#6952F5';
      ctx.lineWidth = 4;
      ctx.strokeRect(30, 16, w - 60, h - 32);
      ctx.beginPath();
      ctx.moveTo(30, h / 2);
      ctx.lineTo(w - 30, h / 2);
      ctx.stroke();

      // Update Puck
      puck.x += puck.vx;
      puck.y += puck.vy;

      if (puck.x < 46 || puck.x > w - 46) {
        puck.vx *= -1;
        this.audio.playMechClick(1.1);
      }
      if (puck.y < 24) {
        player.score++;
        this.audio.playZenBowl();
        this.incrementInteraction(5);
        puck.x = w / 2; puck.y = h / 2; puck.vy = 4.2;
      } else if (puck.y > h - 24) {
        bot.score++;
        this.audio.playDeepDimplePop();
        puck.x = w / 2; puck.y = h / 2; puck.vy = -4.2;
      }

      // Bot AI tracking
      bot.x += (puck.x - bot.x) * 0.085;
      bot.x = Math.max(65, Math.min(w - 65, bot.x));

      // Collisions
      [player, bot].forEach((mallet, idx) => {
        const dist = Math.hypot(puck.x - mallet.x, puck.y - mallet.y);
        if (dist < puck.r + mallet.r) {
          const ang = Math.atan2(puck.y - mallet.y, puck.x - mallet.x);
          const spd = 6.2;
          puck.vx = Math.cos(ang) * spd;
          puck.vy = Math.sin(ang) * spd;
          this.audio.playMechClick(idx === 0 ? 1.25 : 0.95);
          this.spawnParticles(puck.x, puck.y, '#48DBFB', 8, 3.5);
          if (idx === 0) this.incrementInteraction(1);
        }
      });

      // Draw Mallets & Puck
      ctx.fillStyle = '#FF5E97';
      ctx.beginPath();
      ctx.arc(bot.x, bot.y, bot.r, 0, Math.PI * 2);
      ctx.fill();

      ctx.fillStyle = '#00D2B8';
      ctx.beginPath();
      ctx.arc(player.x, player.y, player.r, 0, Math.PI * 2);
      ctx.fill();

      ctx.fillStyle = '#FFCC00';
      ctx.beginPath();
      ctx.arc(puck.x, puck.y, puck.r, 0, Math.PI * 2);
      ctx.fill();

      ctx.fillStyle = '#F8FAFC';
      ctx.font = 'bold 14px monospace';
      ctx.fillText(`YOU: ${player.score}  |  NEXTAI BOT: ${bot.score}`, 48, 40);
    }

    _renderRainSoundboard(ctx, w, h) {
      if (this.state.lightningFlash > 0) {
        ctx.fillStyle = `rgba(255, 255, 255, ${this.state.lightningFlash * 0.45})`;
        ctx.fillRect(0, 0, w, h);
        this.state.lightningFlash = Math.max(0, this.state.lightningFlash - 0.06);
      }

      // Falling Raindrops
      const rainLevel = this.state.sliders[0].value;
      ctx.strokeStyle = 'rgba(72, 219, 251, 0.45)';
      ctx.lineWidth = 2;
      for (const d of this.state.drops) {
        d.y += d.speed * (0.4 + rainLevel);
        if (d.y > h) { d.y = -10; d.x = Math.random() * w; }
        ctx.beginPath();
        ctx.moveTo(d.x, d.y);
        ctx.lineTo(d.x - 2, d.y + d.len);
        ctx.stroke();
      }

      // 4 Mixer Sliders
      this.state.sliders.forEach((s, i) => {
        const sy = h * 0.22 + i * 52;
        const barX = w * 0.38;
        const barW = w * 0.50;

        ctx.fillStyle = '#F8FAFC';
        ctx.font = 'bold 13px sans-serif';
        ctx.textAlign = 'left';
        ctx.fillText(s.label, w * 0.08, sy + 5);

        ctx.fillStyle = '#242D57';
        ctx.beginPath();
        ctx.roundRect(barX, sy - 6, barW, 12, 6);
        ctx.fill();

        ctx.fillStyle = s.color;
        ctx.beginPath();
        ctx.roundRect(barX, sy - 6, barW * s.value, 12, 6);
        ctx.fill();

        ctx.beginPath();
        ctx.arc(barX + barW * s.value, sy, 11, 0, Math.PI * 2);
        ctx.fill();
      });

      // Thunder Trigger Pad
      ctx.fillStyle = '#6952F5';
      ctx.beginPath();
      ctx.roundRect(w * 0.30, h * 0.80, w * 0.40, 40, 12);
      ctx.fill();
      ctx.fillStyle = '#FFFFFF';
      ctx.textAlign = 'center';
      ctx.fillText('⚡ KÍCH HOẠT SẤM CHỚP THIỀN', w * 0.50, h * 0.80 + 25);
    }

    _renderBeanSqueeze(ctx, w, h) {
      // Green Edamame Pod
      ctx.fillStyle = '#1E824C';
      ctx.beginPath();
      ctx.roundRect(w * 0.16, h * 0.36, w * 0.68, h * 0.36, 65);
      ctx.fill();

      for (const b of this.state.beans) {
        b.pop += (b.target - b.pop) * 0.18;
        const beanY = b.y - b.pop * 54;

        // Kawaii Bean
        ctx.fillStyle = '#24CA62';
        ctx.beginPath();
        ctx.arc(b.x, beanY, 38, 0, Math.PI * 2);
        ctx.fill();

        ctx.fillStyle = '#0F142C';
        ctx.font = 'bold 16px sans-serif';
        ctx.textAlign = 'center';
        ctx.fillText(b.face, b.x, beanY + 6);
      }
    }

    _renderGlassBulbs(ctx, w, h) {
      for (const b of this.state.bulbs) {
        if (!b.broken) {
          // Outer Glow
          const g = ctx.createRadialGradient(b.x, b.y, 6, b.x, b.y, 55);
          g.addColorStop(0, b.color);
          g.addColorStop(1, 'rgba(0,0,0,0)');
          ctx.fillStyle = g;
          ctx.beginPath();
          ctx.arc(b.x, b.y, 55, 0, Math.PI * 2);
          ctx.fill();

          ctx.fillStyle = b.color;
          ctx.beginPath();
          ctx.arc(b.x, b.y, 34, 0, Math.PI * 2);
          ctx.fill();

          ctx.fillStyle = '#64748B';
          ctx.fillRect(b.x - 14, b.y + 30, 28, 20);
        } else {
          for (const s of b.shards) {
            s.x += s.vx;
            s.y += s.vy;
            s.vy += 0.22;
            ctx.fillStyle = b.color;
            ctx.fillRect(s.x, s.y, s.size, s.size);
          }
        }
      }
    }

    _renderClawMachine(ctx, w, h) {
      const st = this.state;
      if (st.phase === 'DROP') {
        st.clawY += 4.2;
        if (st.clawY >= h * 0.72) {
          st.phase = 'GRAB';
          for (const p of st.plushies) {
            if (!p.caught && Math.abs(p.x - st.clawX) < 38) {
              p.caught = true;
              st.heldPlush = p;
              this.audio.playBeanBoing();
              break;
            }
          }
          st.phase = 'LIFT';
        }
      } else if (st.phase === 'LIFT') {
        st.clawY -= 3.8;
        if (st.heldPlush) {
          st.heldPlush.x = st.clawX;
          st.heldPlush.y = st.clawY + 26;
        }
        if (st.clawY <= 55) {
          st.clawY = 55;
          if (st.heldPlush) {
            st.prizesWon++;
            this.audio.playZenBowl();
            this.spawnParticles(st.clawX, 80, st.heldPlush.color, 25, 5);
            this.incrementInteraction(5);
            st.heldPlush = null;
          }
          st.phase = 'IDLE';
          if (st.plushies.every((p) => p.caught)) {
            setTimeout(() => this.loadGame('claw_machine_plush'), 600);
          }
        }
      }

      // Gantry Rail & Cable
      ctx.strokeStyle = '#94A3B8';
      ctx.lineWidth = 4;
      ctx.beginPath();
      ctx.moveTo(st.clawX, 16);
      ctx.lineTo(st.clawX, st.clawY);
      ctx.stroke();

      // 3-Prong Claw
      ctx.strokeStyle = '#FFCC00';
      ctx.lineWidth = 5;
      ctx.beginPath();
      ctx.arc(st.clawX, st.clawY + 14, 22, Math.PI * 0.85, Math.PI * 0.15, true);
      ctx.stroke();

      // Plushies
      ctx.font = '36px sans-serif';
      ctx.textAlign = 'center';
      for (const p of st.plushies) {
        if (p.caught && p !== st.heldPlush) continue;
        ctx.fillText(p.icon, p.x, p.y);
      }

      // Drop Button
      ctx.fillStyle = '#FF5E97';
      ctx.beginPath();
      ctx.roundRect(w * 0.76, 18, w * 0.20, 38, 12);
      ctx.fill();
      ctx.fillStyle = '#FFFFFF';
      ctx.font = 'bold 12px sans-serif';
      ctx.fillText('GẮP NGAY', w * 0.86, 42);

      ctx.fillStyle = '#24CA62';
      ctx.textAlign = 'left';
      ctx.fillText(`Thú Bông Đã Gắp: ${st.prizesWon}`, 24, 38);
    }
  }

  global.NextAiAsmrAudio = NextAiAsmrAudio;
  global.NextAiMiniGameEngine = NextAiMiniGameEngine;
})(window);
